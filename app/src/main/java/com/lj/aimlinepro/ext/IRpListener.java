package com.lj.aimlinepro.ext;

public interface IRpListener {
    void onProgress(int iProcess);
    void onSucessed(String outputApkPath, String outputPkgName);
    void onFailed(String err, Throwable exception);
}
