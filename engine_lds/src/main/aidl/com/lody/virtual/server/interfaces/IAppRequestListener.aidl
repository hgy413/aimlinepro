package com.lody.virtual.server.interfaces;

interface IAppRequestListener {
        void onRequestInstall(String path);
        void onRequestUninstall(String pkg);
}
