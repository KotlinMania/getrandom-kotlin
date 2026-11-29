const candidates = [
    './build/Release/getrandom_native.node',
    './build/Debug/getrandom_native.node',
];
let loaded = null;
let lastErr = null;
for (const candidate of candidates) {
    try {
        loaded = require(candidate);
        break;
    } catch (err) {
        lastErr = err;
    }
}
if (!loaded) {
    throw new Error('Could not load getrandom_native addon: ' + (lastErr ? lastErr.message : 'not found'));
}
module.exports = loaded;
