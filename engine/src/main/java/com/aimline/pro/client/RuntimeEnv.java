package com.aimline.pro.client;

import android.app.Activity;
import android.content.Intent;

import com.aimline.pro.remote.StubActivityRecord;

import java.util.WeakHashMap;

import mirror.android.app.ActivityThread;

public class RuntimeEnv { // 4.1.2

    public static final class RecordItem {
        public Object token;
        public Intent intent;
        public Activity activity;
        private Object activityClientRecord;

        public synchronized Object getActivityClientRecord() {
            if (activityClientRecord == null) {
                activityClientRecord = ActivityThread.mActivities.get(ActivityThread.currentActivityThread()).get(this.token);
            }
            return activityClientRecord;
        }

        /*
        * ActivityRecord{token=android.os.BinderProxy@5e6acba,
        * intent=Intent { act=android.intent.action.MAIN cat=[android.intent.category.LAUNCHER] flg=0x10000000 pkg=com.facebook.katana cmp=com.facebook.katana/.LoginActivity },
        * activity=com.facebook.katana.activity.FbMainTabActivity@b50302e, activityClientRecord=null}*/
        @Override
        public String toString() {
            return "ActivityRecord{" +
                    "token=" + token +
                    ", intent=" + intent +
                    ", activity=" + activity +
                    ", activityClientRecord=" + activityClientRecord +
                    '}';
        }
    }

    private static WeakHashMap<Object, RecordItem> mWeakMap = new WeakHashMap<>();

    public static RecordItem getRecord(Object token) {
        synchronized(mWeakMap) {
            return mWeakMap.get(token);
        }
    }

    public static RecordItem removeRecord(Object token) {
        synchronized(mWeakMap) {
            return mWeakMap.remove(token);
        }
    }

    public static void putRecord(Object token, StubActivityRecord stubActivityRecord, Object activityClientRecord) {
        RecordItem item = new RecordItem();
        item.token = token;
        item.activityClientRecord = activityClientRecord;
        item.intent = stubActivityRecord.intent;
        synchronized (mWeakMap) {
            mWeakMap.put(token, item);
        }
    }

}
