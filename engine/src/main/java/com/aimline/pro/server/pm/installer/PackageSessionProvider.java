package com.aimline.pro.server.pm.installer;

public interface PackageSessionProvider { // 4.0.2
    PackageInstallerSession getSession(int session);
}
