const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '..');
const topLevelFile = path.join(root, 'docs/kmp-migration/js-export-inventory.txt');
const objectMethodsFile = path.join(root, 'docs/kmp-migration/js-object-method-inventory.txt');

const readNames = (file) =>
    fs.readFileSync(file, 'utf8')
        .split(/\r?\n/)
        .map((line) => line.trim())
        .filter((line) => line && !line.startsWith('#'));

const packageExports = require(path.join(root, 'dist'));
const missingTopLevel = readNames(topLevelFile).filter((name) => !(name in packageExports));

const missingObjectMethods = [];
for (const line of readNames(objectMethodsFile)) {
    const [objectName, methodList] = line.split(':');
    const objectValue = packageExports[objectName];
    if (!objectValue) {
        missingObjectMethods.push(`${objectName}:<object>`);
        continue;
    }
    for (const methodName of methodList.split(',')) {
        if (typeof objectValue[methodName] !== 'function') {
            missingObjectMethods.push(`${objectName}:${methodName}`);
        }
    }
}

const codeTypes = require(path.join(root, 'dist/misc/code-types.js'));
for (const name of ['PROVINCIAL_CODES', 'FEDERAL_CODE']) {
    if (!(name in codeTypes)) {
        missingTopLevel.push(`dist/misc/code-types:${name}`);
    }
}

const missing = [...missingTopLevel, ...missingObjectMethods];
if (missing.length) {
    throw new Error(`Missing JS exports or methods:\n${missing.join('\n')}`);
}
