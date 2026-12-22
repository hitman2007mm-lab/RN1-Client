const fs = require('fs');
const path = require('path');
const https = require('https');

const FPS_PROFILES = {
    boxpvp: ['fabric-api', 'sodium', 'lithium', 'ferrite-core', 'entityculling', 'immediatelyfast', 'modernfix', 'krypton'],
    crystal: ['fabric-api', 'sodium', 'lithium', 'ferrite-core', 'entityculling', 'immediatelyfast', 'modernfix', 'krypton', 'moreculling', 'cloth-config'],
    ultra_fps: ['fabric-api', 'sodium', 'lithium', 'ferrite-core', 'entityculling', 'immediatelyfast', 'modernfix', 'krypton', 'moreculling', 'cloth-config', 'enhanced-block-entities'],
    shaders: ['fabric-api', 'sodium', 'iris', 'lithium', 'ferrite-core', 'entityculling', 'immediatelyfast']
};

function fetchJson(url, timeoutMs = 15000) {
    return new Promise((resolve, reject) => {
        const req = https.get(url, { headers: { 'User-Agent': 'Rn1Client/10.0' }, timeout: timeoutMs }, (res) => {
            if (res.statusCode >= 300 && res.statusCode < 400 && res.headers.location) {
                return resolve(fetchJson(res.headers.location, timeoutMs));
            }
            if (res.statusCode !== 200) {
                res.resume();
                return reject(new Error(`HTTP ${res.statusCode}`));
            }
            let data = '';
            res.on('data', chunk => data += chunk);
            res.on('end', () => {
                try { resolve(JSON.parse(data)); }
                catch (e) { reject(e); }
            });
        });
        req.on('timeout', () => { req.destroy(); reject(new Error('Request timeout')); });
        req.on('error', reject);
    });
}

function downloadFile(url, dest, timeoutMs = 30000) {
    return new Promise((resolve, reject) => {
        const req = https.get(url, { headers: { 'User-Agent': 'Rn1Client/10.0' }, timeout: timeoutMs }, (res) => {
            if (res.statusCode >= 300 && res.statusCode < 400 && res.headers.location) {
                res.resume();
                return downloadFile(res.headers.location, dest, timeoutMs).then(resolve).catch(reject);
            }
            if (res.statusCode !== 200) {
                res.resume();
                return reject(new Error(`HTTP ${res.statusCode}`));
            }
            const file = fs.createWriteStream(dest);
            res.pipe(file);
            file.on('finish', () => file.close(() => resolve(dest)));
            file.on('error', (err) => { fs.unlink(dest, () => {}); reject(err); });
        });
        req.on('timeout', () => { req.destroy(); reject(new Error('Download timeout')); });
        req.on('error', (err) => { if (fs.existsSync(dest)) fs.unlink(dest, () => {}); reject(err); });
    });
}

async function ensureFabricLoader(gameDir, mcVersion, onStatus) {
    try {
        onStatus && onStatus(`⚙️ فحص Fabric Loader للإصدار ${mcVersion}...`);
        const loaders = await fetchJson(`https://meta.fabricmc.net/v2/versions/loader/${encodeURIComponent(mcVersion)}`);
        if (!Array.isArray(loaders) || loaders.length === 0) return null;
        const stable = loaders.find(l => l.loader && l.loader.stable) || loaders[0];
        const loaderVer = stable.loader.version;
        const versionId = `fabric-loader-${loaderVer}-${mcVersion}`;
        const versionDir = path.join(gameDir, 'versions', versionId);
        const jsonPath = path.join(versionDir, `${versionId}.json`);
        if (!fs.existsSync(jsonPath)) {
            if (!fs.existsSync(versionDir)) fs.mkdirSync(versionDir, { recursive: true });
            onStatus && onStatus(`⬇️ تثبيت Fabric Loader ${loaderVer}...`);
            const profile = await fetchJson(`https://meta.fabricmc.net/v2/versions/loader/${encodeURIComponent(mcVersion)}/${encodeURIComponent(loaderVer)}/profile/json`);
            fs.writeFileSync(jsonPath, JSON.stringify(profile, null, 2), 'utf-8');
        }
        onStatus && onStatus(`✅ Fabric Loader ${loaderVer} جاهز!`);
        return versionId;
    } catch (err) {
        onStatus && onStatus(`⚠️ تعذر تثبيت Fabric Loader: ${err.message}`);
        return null;
    }
}

async function installFpsMods(gameDir, mcVersion, profileName, onStatus) {
    const modsDir = path.join(gameDir, 'mods');
    if (!fs.existsSync(modsDir)) fs.mkdirSync(modsDir, { recursive: true });
    const modList = FPS_PROFILES[profileName] || FPS_PROFILES.boxpvp;
    for (const slug of modList) {
        onStatus && onStatus(`🔍 فحص المود: ${slug} (${profileName})...`);
        await installSingleMod(gameDir, slug, mcVersion, onStatus);
    }
    onStatus && onStatus(`✅ جميع مودات بروفايل ${profileName.toUpperCase()} جاهزة!`);
}

async function searchModrinthMods(query, mcVersion) {
    const facets = encodeURIComponent(JSON.stringify([
        ["project_type:mod"],
        ["categories:fabric"],
        [`versions:${mcVersion}`]
    ]));
    const q = encodeURIComponent(query || '');
    const url = `https://api.modrinth.com/v2/search?query=${q}&facets=${facets}&limit=18&index=downloads`;
    const data = await fetchJson(url);
    return (data.hits || []).map(h => ({
        slug: h.slug, title: h.title, description: h.description,
        icon_url: h.icon_url, downloads: h.downloads, author: h.author
    }));
}

async function installSingleMod(gameDir, slug, mcVersion, onStatus) {
    const modsDir = path.join(gameDir, 'mods');
    if (!fs.existsSync(modsDir)) fs.mkdirSync(modsDir, { recursive: true });
    const url = `https://api.modrinth.com/v2/project/${encodeURIComponent(slug)}/version?loaders=["fabric"]&game_versions=["${mcVersion}"]`;
    try {
        const versions = await fetchJson(url);
        if (!versions || versions.length === 0) return { success: false, error: `No Fabric version for ${mcVersion}` };
        const latestFile = versions[0].files.find(f => f.primary) || versions[0].files[0];
        if (!latestFile) return { success: false, error: 'No primary file found' };
        const destPath = path.join(modsDir, latestFile.filename);
        const disabledPath = destPath + '.disabled';
        if (fs.existsSync(destPath) || fs.existsSync(disabledPath)) {
            return { success: true, alreadyInstalled: true, filename: latestFile.filename };
        }
        onStatus && onStatus(`⬇️ تحميل: ${latestFile.filename}`);
        await downloadFile(latestFile.url, destPath);
        return { success: true, filename: latestFile.filename };
    } catch (err) {
        return { success: false, error: err.message };
    }
}

module.exports = { installFpsMods, ensureFabricLoader, searchModrinthMods, installSingleMod, FPS_PROFILES };
