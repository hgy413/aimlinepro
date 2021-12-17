package com.aimline.pro.client.stub;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.aimline.pro.BuildConfig;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.compat.IntentCompat;
import com.aimline.pro.helper.utils.ComponentUtils;
import com.aimline.pro.remote.IntentSenderData;
import com.aimline.pro.remote.IntentSenderExtData;

/**
 *
 */

public class ShadowPendingReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Intent selector = intent.getSelector();
        if (selector == null) {
            if (BuildConfig.DEBUG) {
                throw new RuntimeException("selector = null");
            }
            return;
        }
        selector.setExtrasClassLoader(IntentSenderExtData.class.getClassLoader());
        Intent finalIntent = selector.getParcelableExtra("_VA_|_intent_");
        int userId = selector.getIntExtra("_VA_|_userId_", -1);
        if (finalIntent == null || userId == -1) {
            if (BuildConfig.DEBUG) {
                throw new RuntimeException("targetIntent = null");
            }
            return;
        }
        IntentSenderExtData ext = intent.getParcelableExtra("_VA_|_ext_");
        if (ext != null && ext.sender != null) {
            IntentSenderData data = VActivityManager.get().getIntentSender(ext.sender);
            Intent fillIn = ext.fillIn;
            if (fillIn != null) {
                if (data == null) { // 4.0.2
                    finalIntent.fillIn(fillIn, 0);
                } else {
                    finalIntent.fillIn(fillIn, data.flags);
                }
            }
            int flagsMask = ext.flagsMask;
            int flagsValues = ext.flagsValues;
            flagsMask &= ~IntentCompat.IMMUTABLE_FLAGS;
            flagsValues &= flagsMask;
            finalIntent.setFlags((finalIntent.getFlags() & ~flagsMask) | flagsValues);
        }
        Intent redirectIntent = ComponentUtils.redirectBroadcastIntent(finalIntent, userId);
        context.sendBroadcast(redirectIntent);
    }
}
