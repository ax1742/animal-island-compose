// Usage: node tools/extract_component_dependencies.cjs [path-to-typescript-module]
"use strict";

const fs = require("node:fs");
const path = require("node:path");
const ts = require(process.argv[2] ? path.resolve(process.argv[2]) : "typescript");

const root = path.resolve(__dirname, "..");
const upstream = require(path.join(root, "upstream-map.json")).upstream;
const sourceRoot = path.join(root, upstream.snapshot);
const componentRoot = path.join(sourceRoot, "src/components");
const api = require(path.join(root, "contracts/upstream-api.json"));
const families = new Set(Object.keys(api.components));
const links = [];

function reportImport(node, family, file) {
    const module = node.moduleSpecifier?.text;
    if (!module?.startsWith(".")) return;
    const relativeTarget = path.relative(sourceRoot, path.resolve(path.dirname(file), module));
    const [source, section, target] = relativeTarget.split(path.sep);
    if (source !== "src") return;
    const isComponent = section === "components" && target !== family && families.has(target);
    const isShared = section === "internal" || section === "assets";
    if (!isComponent && !isShared) return;

    const clause = ts.isImportDeclaration(node) ? node.importClause : undefined;
    const namedImports = clause?.namedBindings;
    const typeOnly = Boolean(
        clause?.isTypeOnly ||
        (namedImports && ts.isNamedImports(namedImports) && !clause.name && namedImports.elements.length > 0 &&
            namedImports.elements.every((element) => element.isTypeOnly)) ||
        (ts.isExportDeclaration(node) && node.isTypeOnly)
    );
    const fileSource = node.getSourceFile();
    const line = fileSource.getLineAndCharacterOfPosition(node.getStart(fileSource)).line + 1;
    links.push({
        from: family,
        to: isComponent ? target : relativeTarget.split(path.sep).join("/"),
        scope: isComponent ? "component" : "shared-source",
        kind: typeOnly ? "type-only" : "runtime",
        path: path.relative(sourceRoot, file).split(path.sep).join("/"),
        line,
        specifier: module,
    });
}

function scan(directory, family) {
    for (const entry of fs.readdirSync(directory, { withFileTypes: true }).sort((a, b) => (a.name < b.name ? -1 : a.name > b.name ? 1 : 0))) {
        const absolute = path.join(directory, entry.name);
        if (entry.isDirectory()) {
            scan(absolute, family);
        } else if (entry.isFile() && /\.[cm]?tsx?$/.test(entry.name) && !/\.(?:test|spec|d)\./.test(entry.name)) {
            const source = ts.createSourceFile(absolute, fs.readFileSync(absolute, "utf8"), ts.ScriptTarget.Latest, true);
            for (const declaration of source.statements) {
                if (ts.isImportDeclaration(declaration) || ts.isExportDeclaration(declaration)) {
                    reportImport(declaration, family, absolute);
                }
            }
        }
    }
}

for (const family of [...families].sort()) scan(path.join(componentRoot, family), family);
process.stdout.write(JSON.stringify({
    upstream: { version: upstream.version, commit: upstream.commit },
    scan: "Cross-family and shared-source static imports/re-exports in library TypeScript. Excludes tests and demo code.",
    links,
}, null, 2) + "\n");
