const { contextBridge } = require('electron');

contextBridge.exposeInMainWorld('momsKitchenDesktop', {
  platform: process.platform,
  isElectron: true
});
