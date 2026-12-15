"""Offline synthetic snapshot regressions; never writes repository upstream/."""
import hashlib
import io
import json
from pathlib import Path
import tarfile
import tempfile
import unittest
from unittest.mock import patch

import capture_upstream as capture
import diff_upstream as diff


class SyncTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        (self.root / 'contracts').mkdir()
        tasks = []
        for id_, family, deps in [('a', 'A', []), ('b', 'B', ['a']), ('c', 'C', [])]:
            tasks.append(dict(id=id_, family=family, prerequisites=[{'task': d} for d in deps], sharedPrerequisites=[], sources={'styles': [], 'support': []}))
        (self.root / 'contracts/component-tasks.json').write_text(json.dumps({'tasks': tasks}))
        self.patch = patch.object(diff, 'ROOT', self.root)
        self.patch.start()
        self.addCleanup(self.patch.stop)
        self.base = {'package.json': '{"name":"example","version":"4.0.2"}', 'LICENSE': 'MIT', 'src/index.ts': "export { A } from './components/A';", 'src/components/A/A.tsx': "import { x } from '../../helpers/x';", 'src/helpers/x.ts': 'export const x = 1;', 'src/components/C/C.tsx': 'export const c = 1;'}

    def snap(self, name, files):
        root = self.root / name
        root.mkdir()
        for path, data in files.items():
            file = root / path
            file.parent.mkdir(parents=True, exist_ok=True)
            file.write_text(data)
        hashes = {p: hashlib.sha256((root / p).read_bytes()).hexdigest() for p in files}
        (self.root / (name + '.hashes.json')).write_text(json.dumps(hashes))
        (self.root / (name + '.metadata.json')).write_text(json.dumps(dict(snapshot=name, fileManifest=name + '.hashes.json', fileCount=len(hashes), package='example', repository='example', version=name, commit=name)))
        return root

    def compare(self, changes):
        files = dict(self.base)
        for path, value in changes.items():
            if value is None:
                files.pop(path)
            else:
                files[path] = value
        return diff.compare(self.snap('old', self.base), self.snap('new', files))

    def test_identical(self):
        result = self.compare({})
        self.assertEqual(result['affectedTasks'], [])
        self.assertFalse(any(result['changes'].values()))

    def test_tokens(self):
        self.assertEqual(self.compare({'src/styles/tokens.less': ':root { --duration: 1s; }'})['affectedTasks'], ['a', 'b', 'c'])

    def test_direct_and_transitive_task_dependency(self):
        self.assertEqual(self.compare({'src/components/A/A.tsx': 'export const a = 2;'})['affectedTasks'], ['a', 'b'])

    def test_new_shared_import_and_removal_use_both_graphs(self):
        result = self.compare({'src/helpers/x.ts': None})
        self.assertEqual(result['affectedTasks'], ['a', 'b'])
        self.assertEqual(result['changes']['other'][0]['status'], 'removed')

    def test_barrel_import_chain(self):
        self.base['src/helpers/x.ts'] = "export { x } from './deep';"
        self.base['src/helpers/deep.ts'] = 'export const x = 1;'
        self.assertEqual(self.compare({'src/helpers/deep.ts': 'export const x = 2;'})['affectedTasks'], ['a', 'b'])

    def test_inline_motion_and_new_family(self):
        result = self.compare({'src/components/New/new.css': '.x { animation: spin 2s; }'})
        self.assertEqual(result['candidateComponentDirectories'], ['New'])
        self.assertEqual(result['changes']['motion'][0]['status'], 'added')

    def test_test_only_change(self):
        self.assertEqual(self.compare({'src/components/A/A.test.tsx': 'setTimeout(f, 20)'})['affectedTasks'], [])

    def test_export_removal_and_wildcards(self):
        self.base['src/index.ts'] = "export * from './components/A';"
        self.assertEqual(self.compare({'src/index.ts': None})['affectedTasks'], ['a', 'b'])

    def test_motion_removal(self):
        self.base['src/components/A/a.css'] = '.a { transition: opacity 1s; }'
        self.assertEqual(self.compare({'src/components/A/a.css': None})['changes']['motion'][0]['status'], 'removed')

    def test_tampering_rejected(self):
        old = self.snap('old', self.base)
        (old / 'LICENSE').write_text('changed')
        with self.assertRaisesRegex(ValueError, 'integrity'):
            diff.snapshot(old)

    def test_capture_validation_failure_cleans_temporary_directory(self):
        (self.root / 'upstream').mkdir()
        buffer = io.BytesIO()
        with tarfile.open(fileobj=buffer, mode='w') as archive:
            for name, data in {'package.json': '{"name":"example","version":"4.0.9","license":"MIT"}', 'LICENSE': 'MIT'}.items():
                item = tarfile.TarInfo(name)
                item.size = len(data.encode())
                archive.addfile(item, io.BytesIO(data.encode()))
        release = io.BytesIO(json.dumps({'version': '4.0.9', 'gitHead': 'commit', 'license': 'Apache-2.0', 'dist': {'integrity': 'sha512-synthetic'}}).encode())
        def output(command, **kwargs):
            return buffer.getvalue() if 'archive' in command else 'commit'
        with patch.object(capture, 'ROOT', self.root), patch.object(capture, 'PIN', {'package': 'example', 'repository': 'example'}), patch.object(capture, 'urlopen', return_value=release), patch.object(capture.subprocess, 'run'), patch.object(capture.subprocess, 'check_output', side_effect=output):
            with self.assertRaises((KeyError, ValueError)):
                capture.capture('4.0.9')
        self.assertEqual(list((self.root / 'upstream').iterdir()), [])


if __name__ == '__main__':
    unittest.main()
