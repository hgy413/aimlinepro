// IRequestPermissionsResult.aidl
package com.aimline.pro.server;

// Declare any non-default types here with import statements

interface IRequestPermissionsResult {
    boolean onResult(int requestCode,in String[] permissions,in int[] grantResults);
}
