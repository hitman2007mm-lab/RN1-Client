const { app, BrowserWindow, ipcMain, dialog, shell } = require('electron');
const path = require('path');
const fs = require('fs');
const os = require('os');
const { Client, Authenticator } = require('minecraft-launcher-core');
const { Auth } = require('msmc');
const { installFpsMods, ensureFabricLoader, searchModrinthMods, installSingleMod } = require('./mod-installer');

const launcher = new Client();
let mainWindow = null;
let currentAccount = null;
let isLaunching = false;
let lastErrorLines = [];

function getGameRoot() {
    const root = path.join(app.getPath('appData'), '.rn1client');
    if (!fs.existsSync(root)) fs.mkdirSync(root, { recursive: true });
    return root;
}

function getModsDir() {
    const dir = path.join(getGameRoot(), 'mods');
    if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true });
    return dir;
}

function getCosmeticsDir() {
    const dir = path.join(getGameRoot(), 'rn1-cosmetics');
    if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true });
    return dir;
}

function getSessionPath() {
    return path.join(app.getPath('userData'), 'rn1-session.json');
}

function sendToUI(channel, payload) {
    if (mainWindow && !mainWindow.isDestroyed()) mainWindow.webContents.send(channel, payload);
}

launcher.on('progress', (e) => sendToUI('launch-progress', e));
launcher.on('debug', (e) => {
    const msg = String(e || '');
    if (msg.toLowerCase().includes('error') || msg.toLowerCase().includes('fail')) {
        lastErrorLines.push(msg.slice(0, 180));
        if (lastErrorLines.length > 6) lastErrorLines.shift();
        sendToUI('launch-status', `⚠️ ${msg.slice(0, 120)}`);
    }
});
launcher.on('data', (e) => {
    const line = String(e || '').trim();
    if (line.includes('Exception') || line.includes('CRASH') || line.includes('Error:')) {
        lastErrorLines.push(line.slice(0, 180));
        if (lastErrorLines.length > 6) lastErrorLines.shift();
    }
    if (line.includes('Setting user:') || line.includes('LWJGL') || line.includes('Backend library')) {
        sendToUI('launch-status', `🎮 ${line.slice(0, 100)}`);
    }
});
launcher.on('close', (code) => {
    isLaunching = false;
    sendToUI('launch-state', { launching: false });
    if (code !== 0 && code !== null) {
        sendToUI('crash-report', {
            code,
            reason: lastErrorLines[lastErrorLines.length - 1] || 'تعارض محتمل في أحد مودات Fabric 1.21.11.'
        });
    }
    sendToUI('launch-status', `تم إغلاق اللعبة (كود الخروج: ${code}).`);
});

function createWindow() {
    mainWindow = new BrowserWindow({
        width: 1280,
        height: 790,
        minWidth: 1060,
        minHeight: 680,
        frame: false,
        backgroundColor: '#07050c',
        webPreferences: { nodeIntegration: true, contextIsolation: false }
    });
    mainWindow.loadFile(path.join(__dirname, 'index.html'));
}

app.whenReady().then(() => {
    try {
        if (fs.existsSync(getSessionPath())) {
            const saved = JSON.parse(fs.readFileSync(getSessionPath(), 'utf-8'));
            if (saved && saved.type === 'offline' && saved.username) {
                currentAccount = { offline: true, name: saved.username };
            }
        }
    } catch {}
    createWindow();
});

app.on('window-all-closed', () => { if (process.platform !== 'darwin') app.quit(); });

ipcMain.on('win-close', () => app.quit());
ipcMain.on('win-minimize', () => mainWindow && mainWindow.minimize());
ipcMain.on('win-maximize', () => {
    if (!mainWindow) return;
    if (mainWindow.isMaximized()) mainWindow.unmaximize();
    else mainWindow.maximize();
});

ipcMain.handle('get-saved-session', () => {
    try { if (fs.existsSync(getSessionPath())) return JSON.parse(fs.readFileSync(getSessionPath(), 'utf-8')); } catch {}
    return null;
});

ipcMain.handle('open-game-folder', async () => { await shell.openPath(getGameRoot()); return { success: true }; });
ipcMain.handle('open-mods-folder', async () => { await shell.openPath(getModsDir()); return { success: true }; });
ipcMain.handle('open-external', async (_, url) => { await shell.openExternal(url); return { success: true }; });

// MOD MANAGER
ipcMain.handle('list-installed-mods', () => {
    const dir = getModsDir();
    const files = fs.readdirSync(dir).filter(f => f.endsWith('.jar') || f.endsWith('.jar.disabled'));
    return files.map(f => {
        const enabled = f.endsWith('.jar');
        let sizeKB = 0;
        try { sizeKB = Math.round(fs.statSync(path.join(dir, f)).size / 1024); } catch {}
        return { filename: f, displayName: f.replace(/\.jar(\.disabled)?$/, ''), enabled, sizeKB };
    }).sort((a, b) => a.displayName.localeCompare(b.displayName));
});

ipcMain.handle('toggle-mod', (_, filename) => {
    const dir = getModsDir();
    const oldPath = path.join(dir, filename);
    if (!fs.existsSync(oldPath)) return { success: false };
    const newName = filename.endsWith('.jar.disabled') ? filename.replace(/\.disabled$/, '') : filename + '.disabled';
    fs.renameSync(oldPath, path.join(dir, newName));
    return { success: true, newName, enabled: newName.endsWith('.jar') };
});

ipcMain.handle('delete-mod', (_, filename) => {
    const full = path.join(getModsDir(), filename);
    if (fs.existsSync(full)) fs.unlinkSync(full);
    return { success: true };
});

ipcMain.handle('search-mods', async (_, { query, version }) => {
    try { return { success: true, mods: await searchModrinthMods(query, version || '1.21.11') }; }
    catch (err) { return { success: false, error: err.message, mods: [] }; }
});

ipcMain.handle('install-mod', async (_, { slug, version }) => {
    return await installSingleMod(getGameRoot(), slug, version || '1.21.11', (msg) => sendToUI('launch-status', msg));
});

// CONFIG SHARE CODE (EXPORT / IMPORT)
ipcMain.handle('export-share-code', (_, payload) => {
    const data = { v: 10, ...payload };
    const encoded = Buffer.from(JSON.stringify(data), 'utf-8').toString('base64');
    return { success: true, code: `RN1-${encoded}` };
});

ipcMain.handle('import-share-code', (_, code) => {
    try {
        const clean = String(code || '').trim().replace(/^RN1-/, '');
        const parsed = JSON.parse(Buffer.from(clean, 'base64').toString('utf-8'));
        return { success: true, config: parsed };
    } catch (e) {
        return { success: false, error: 'كود غير صالح!' };
    }
});

// SYSTEM & AUTH
ipcMain.handle('get-system-specs', () => {
    const totalRamGB = Math.round(os.totalmem() / (1024 ** 3));
    const cpus = os.cpus().length;
    const recommendedRam = Math.min(Math.max(Math.floor(totalRamGB * 0.5), 2), 8);
    return { totalRamGB, cpus, recommendedRam };
});

ipcMain.handle('login-microsoft', async () => {
    try {
        const authManager = new Auth('select_account');
        const xboxManager = await authManager.launch('electron', { parent: mainWindow, width: 520, height: 640 });
        const token = await xboxManager.getMinecraft();
        currentAccount = token;
        fs.writeFileSync(getSessionPath(), JSON.stringify({ type: 'microsoft', username: token.profile.name, uuid: token.profile.id }, null, 2));
        return { success: true, username: token.profile.name, uuid: token.profile.id };
    } catch (err) {
        return { success: false, error: err && err.message ? err.message : String(err) };
    }
});

ipcMain.handle('login-offline', async (_, username) => {
    const clean = (username || '').trim().replace(/[^a-zA-Z0-9_]/g, '');
    if (clean.length < 3 || clean.length > 16) return { success: false, error: 'اسم المستخدم يجب أن يكون بين 3 و 16 حرفاً.' };
    currentAccount = { offline: true, name: clean };
    fs.writeFileSync(getSessionPath(), JSON.stringify({ type: 'offline', username: clean }, null, 2));
    return { success: true, username: clean, offline: true };
});

ipcMain.handle('load-cosmetics', () => {
    const cfgPath = path.join(getCosmeticsDir(), 'cosmetics.json');
    if (fs.existsSync(cfgPath)) {
        try { return JSON.parse(fs.readFileSync(cfgPath, 'utf-8')); } catch {}
    }
    return {
        capeEnabled: true, capeStyle: 'rn1_dark',
        wingsEnabled: true, wingsStyle: 'dragon_purple',
        scarfEnabled: true, scarfColor: '#a855f7',
        haloEnabled: false, haloColor: '#a855f7',
        showFps: true, showKeystrokes: true, showSprint: true,
        showPing: true, showArmor: true, showTotem: true,
        fullbright: false, lowFire: true, zoomEnabled: true,
        streamerMode: false, customCapePath: ''
    };
});

ipcMain.handle('save-cosmetics', (_, config) => {
    fs.writeFileSync(path.join(getCosmeticsDir(), 'cosmetics.json'), JSON.stringify(config, null, 2), 'utf-8');
    return { success: true };
});

ipcMain.handle('pick-custom-cape', async () => {
    const res = await dialog.showOpenDialog(mainWindow, {
        title: 'اختر صورة الكيب (PNG)',
        filters: [{ name: 'PNG Image', extensions: ['png'] }],
        properties: ['openFile']
    });
    if (res.canceled || res.filePaths.length === 0) return { success: false };
    const src = res.filePaths[0];
    const dest = path.join(getCosmeticsDir(), 'custom_cape.png');
    fs.copyFileSync(src, dest);
    return { success: true, path: dest, filename: path.basename(src) };
});

ipcMain.on('launch-game', async (event, { ram, version, profile, autoConnectServer } = {}) => {
    if (isLaunching) return;
    if (!currentAccount) { event.reply('require-login'); return; }
    isLaunching = true;
    lastErrorLines = [];
    event.reply('launch-state', { launching: true });
    const mcVersion = version || '1.21.11';
    const gameRoot = getGameRoot();

    try {
        const fabricVersionId = await ensureFabricLoader(gameRoot, mcVersion, (msg) => event.reply('launch-status', msg));
        try {
            await installFpsMods(gameRoot, mcVersion, profile || 'boxpvp', (msg) => event.reply('launch-status', msg));
        } catch {}

        const maxRam = Math.max(2, Number(ram) || 4);
        const jvmFlags = [
            '-XX:+UseG1GC', '-XX:+ParallelRefProcEnabled', '-XX:MaxGCPauseMillis=200',
            '-XX:+UnlockExperimentalVMOptions', '-XX:+DisableExplicitGC', '-XX:+AlwaysPreTouch',
            '-XX:G1NewSizePercent=30', '-XX:G1MaxNewSizePercent=40', '-XX:G1HeapRegionSize=8M',
            '-XX:G1ReservePercent=20', '-XX:G1HeapWastePercent=5', '-XX:G1MixedGCCountTarget=4',
            '-XX:InitiatingHeapOccupancyPercent=15', '-XX:G1MixedGCLiveThresholdPercent=90',
            '-XX:G1RSetUpdatingPauseTimePercent=5', '-XX:SurvivorRatio=32',
            '-XX:+PerfDisableSharedMem', '-XX:MaxTenuringThreshold=1'
        ];
        const authorization = currentAccount.offline ? Authenticator.getAuth(currentAccount.name) : currentAccount.mclc();
        const versionOpts = { number: mcVersion, type: 'release' };
        if (fabricVersionId) versionOpts.custom = fabricVersionId;
        const opts = {
            authorization, root: gameRoot, version: versionOpts,
            memory: { max: `${maxRam}G`, min: `${Math.min(2, maxRam)}G` },
            javaArgs: jvmFlags
        };
        if (autoConnectServer && autoConnectServer.trim() !== '') {
            opts.quickPlay = { type: 'multiplayer', identifier: autoConnectServer.trim() };
        }
        event.reply('launch-status', `🚀 جاري تشغيل RN1 Client (${fabricVersionId ? 'Fabric' : 'Vanilla'} ${mcVersion})...`);
        await launcher.launch(opts);
    } catch (err) {
        isLaunching = false;
        event.reply('launch-state', { launching: false });
        event.reply('launch-status', `❌ فشل التشغيل: ${err.message}`);
    }
});
