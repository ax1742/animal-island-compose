// Usage: node tools/extract_contract_api.cjs [path-to-typescript-module]
// The TypeScript parser is required only when refreshing the API snapshot.
"use strict";

const fs = require("node:fs");
const path = require("node:path");
const ts = require(process.argv[2] ? path.resolve(process.argv[2]) : "typescript");

const root = path.resolve(__dirname, "..");
const upstream = require(path.join(root, "upstream-map.json")).upstream;
const sourceRoot = path.join(root, upstream.snapshot);
const componentRoot = path.join(sourceRoot, "src/components");

function parse(file) {
    return ts.createSourceFile(file, fs.readFileSync(file, "utf8"), ts.ScriptTarget.Latest, true);
}

function reference(node) {
    const source = node.getSourceFile();
    const { line } = source.getLineAndCharacterOfPosition(node.getStart(source));
    return { path: path.relative(sourceRoot, source.fileName).split(path.sep).join("/"), line: line + 1 };
}

function isExported(node) {
    return node.modifiers?.some((modifier) => modifier.kind === ts.SyntaxKind.ExportKeyword);
}

function bindingDefaults(node, target) {
    if (ts.isParameter(node) && ts.isObjectBindingPattern(node.name)) {
        for (const property of node.name.elements) {
            if (property.initializer && !property.dotDotDotToken) {
                target[property.propertyName?.getText() ?? property.name.getText()] = property.initializer.getText();
            }
        }
        return;
    }
    ts.forEachChild(node, (child) => bindingDefaults(child, target));
}

const components = {};
const index = parse(path.join(sourceRoot, "src/index.ts"));
for (const declaration of index.statements.filter(ts.isExportDeclaration)) {
    const modulePath = declaration.moduleSpecifier?.text;
    if (!modulePath?.startsWith("./components/") || !declaration.exportClause) continue;
    const name = path.basename(modulePath);
    const exports = components[name] ??= { exports: [], declarations: {}, defaults: {} };
    for (const element of declaration.exportClause.elements) {
        exports.exports.push({
            name: element.name.text,
            typeOnly: declaration.isTypeOnly || element.isTypeOnly,
        });
    }
}

for (const [name, component] of Object.entries(components)) {
    const directory = path.join(componentRoot, name);
    for (const filename of fs.readdirSync(directory).sort()) {
        if (!/\.(tsx?|mts)$/.test(filename) || /\.(test|spec)\./.test(filename)) continue;
        for (const node of parse(path.join(directory, filename)).statements) {
            if (!isExported(node)) continue;
            if (ts.isInterfaceDeclaration(node) || ts.isTypeAliasDeclaration(node)) {
                component.declarations[node.name.text] = { ...reference(node), declaration: node.getText() };
            }
            if (!ts.isVariableStatement(node) && !ts.isFunctionDeclaration(node)) continue;
            const declarations = ts.isVariableStatement(node) ? node.declarationList.declarations : [node];
            for (const declaration of declarations) {
                const symbol = declaration.name?.getText();
                if (!component.exports.some(({ name: publicName }) => publicName === symbol)) continue;
                const defaults = {};
                bindingDefaults(declaration, defaults);
                if (Object.keys(defaults).length) component.defaults[symbol] = defaults;
            }
        }
    }
}

const output = { upstream: { version: upstream.version, commit: upstream.commit }, components };
process.stdout.write(JSON.stringify(output, null, 2) + "\n");
