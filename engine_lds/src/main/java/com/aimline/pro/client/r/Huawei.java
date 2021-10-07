package com.aimline.pro.client.r;

import android.os.Build;

import mirror.android.app.ActivityThread;
import mirror.android.common.HwFrameworkFactory;
import mirror.android.common.IHwApiCacheManagerEx;
import mirror.android.os.storage.StorageManager;

// 4.0.2
public class Huawei {
    public static void disableApiCache() {
        try {
            if (Build.VERSION.SDK_INT < 26) {
                return;
            }

            if (HwFrameworkFactory.sClass() == null) {
                return;
            }

            Object v0 = HwFrameworkFactory.getHwApiCacheManagerEx();
            if (v0 != null) {
                if (IHwApiCacheManagerEx.sClass() == null) {
                    return;
                }

                if (!IHwApiCacheManagerEx.sClass().isInstance(v0)) {
                    return;
                }

                IHwApiCacheManagerEx.disableCache(v0);
                ActivityThread.USE_CACHE(false);
                StorageManager.sStorageManager(null);
            }
        } catch (Exception unused_ex) {
        }
    }
}
