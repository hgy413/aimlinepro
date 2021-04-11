// IAdsResult.aidl
package com.lj.aimlinepro.cmd.proxy;

import android.content.Intent;

// Declare any non-default types here with import statements

interface IActivityResult {
    void onResult(int requestCode, int resultCode, out Intent data);
}
