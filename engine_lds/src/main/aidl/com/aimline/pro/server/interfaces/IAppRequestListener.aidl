package com.aimline.pro.server.interfaces;

interface IAppRequestListener {
        void onRequestInstall(String path);
        void onRequestUninstall(String pkg);
}
