package com.aimline.pro.remote;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.IBinder;

import com.aimline.pro.helper.compat.BundleCompat;

/**
 *
 */

public class StubActivityRecord {
    public Intent intent;
    public ActivityInfo info;
    public int userId;
    public IBinder virtualToken;
    public ComponentName caller;

    public StubActivityRecord(Intent intent, ActivityInfo info, int userId, IBinder virtualToken,
                              ComponentName caller) {
        this.intent = intent;
        this.info = info;
        this.userId = userId;
        this.virtualToken = virtualToken;
        this.caller = caller;
    }

    public StubActivityRecord(Intent stub) {
        this.intent = stub.getParcelableExtra("_VA_|_intent_");
        this.info = stub.getParcelableExtra("_VA_|_info_");
        this.userId = stub.getIntExtra("_VA_|_user_id_", 0);
        this.caller = stub.getParcelableExtra("_VA_|_caller_");
        this.virtualToken = BundleCompat.getBinder(stub, "_VA_|_token_");

    }

    public void saveToIntent(Intent stub) {
        stub.putExtra("_VA_|_intent_", intent);
        stub.putExtra("_VA_|_info_", info);
        stub.putExtra("_VA_|_user_id_", userId);
        stub.putExtra("_VA_|_caller_", caller);
        BundleCompat.putBinder(stub, "_VA_|_token_", virtualToken);
    }
}
