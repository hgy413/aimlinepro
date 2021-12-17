package com.aimline.pro.client.sta;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;

import com.aimline.pro.client.PClient;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.helper.utils.ComponentUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.remote.BroadcastIntentData;
import com.aimline.pro.remote.ReceiverInfo;

import java.util.HashMap;
import java.util.Map;

public class StaticReceiverSystem { // 4.0.2'
    private static final String TAG = "StaticReceiverSystem";
    private static final StaticReceiverSystem instance = new StaticReceiverSystem();
    private Context mContext;
    private ApplicationInfo mInfo;
    private Map<IBinder, Data> mMap = new HashMap();
    private myHandler mHandler;
    private removeHandler mRemoveHandler;
    private int mUserId;

    public static StaticReceiverSystem get() {
        return instance;
    }

    public void registerReceiver(String processName, Context context, ApplicationInfo appInfo, int userId) {
        if (this.mInfo == null) {
            this.mContext = context;
            this.mInfo = appInfo;
            this.mUserId = userId;
            HandlerThread broadcastThread = new HandlerThread("BroadcastThread");
            HandlerThread broadcastAnrThread = new HandlerThread("BroadcastAnrThread");
            broadcastThread.start();
            broadcastAnrThread.start();
            this.mHandler = new myHandler(broadcastThread.getLooper());
            this.mRemoveHandler = new removeHandler(broadcastAnrThread.getLooper());
            for (ReceiverInfo rif : VPackageManager.get().getReceiverInfos(appInfo.packageName, processName, userId)) {
                IntentFilter filter = new IntentFilter(ComponentUtils.getComponentAction(rif.info));
                filter.addCategory("__VA__|_static_receiver_");
                myBroadcastReceiver receiver = new myBroadcastReceiver(rif.info);
                VLog.e(TAG, "register static receiver " + filter.getAction(0));
                mContext.registerReceiver(receiver, filter, null, this.mHandler);
                for (IntentFilter f : rif.filters) {
                    SpecialComponentList.protectIntentFilter(f);
                    f.addCategory("__VA__|_static_receiver_");
                    mContext.registerReceiver(receiver, f, null, this.mHandler);
                }
            }
        }
    }

    public boolean removeFromMap(IBinder iBinder) {
        Data remove;
        try {
            synchronized (this.mMap) {
                remove = this.mMap.remove(iBinder);
            }
            if (remove == null) {
                return false;
            }
            this.mRemoveHandler.removeMessages(0, iBinder);
            remove.pendingResult.finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    private boolean handle(BroadcastIntentData intentData, ActivityInfo info, BroadcastReceiver.PendingResult result) {
        if (intentData.targetPackage != null && !intentData.targetPackage.equals(info.packageName)) {
            return false;
        }

        if (intentData.userId != -1 && intentData.userId != this.mUserId) {
            return false;
        }

        ComponentName name = ComponentUtils.toComponentName(info);
        Data data = new Data(info, result);
        IBinder binder = mirror.android.content.BroadcastReceiver.PendingResult.mToken.get(result);
        synchronized (mMap) {
            this.mMap.put(binder, data);
        }

        Message msg = new Message();
        msg.obj = binder;
        this.mRemoveHandler.sendMessageDelayed(msg, 8500L);
        PClient.get().scheduleReceiver(info.processName, name, intentData.intent, result);
        return true;
    }

    public class myBroadcastReceiver extends BroadcastReceiver {
        private ActivityInfo mInfo;

        public myBroadcastReceiver(ActivityInfo info) {
            this.mInfo = info;
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            BroadcastIntentData intentData;
            if ((intent.getFlags() & 0x40000000) == 0 && !this.isInitialStickyBroadcast()) {
                intent.setExtrasClassLoader(BroadcastIntentData.class.getClassLoader());
                try {
                    intentData = intent.getParcelableExtra("_MA_|_data_");
                }
                catch(Throwable unused_ex) {
                    intentData = null;
                }

                if (intentData == null) {
                    intent.setPackage(null);
                    intentData = new BroadcastIntentData(-1, intent, null);
                }
                PendingResult result = this.goAsync();

                try {
                    if (!handle(intentData, this.mInfo, result)) {
                        result.finish();
                    }
                } catch (Throwable e) {
                    VLog.e(TAG, e.toString());
                }
            }
        }
    }


    public final class removeHandler extends Handler {
        removeHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            Data data = mMap.remove(msg.obj);
            if (data != null) {
                VLog.e(TAG, "Broadcast timeout, cancel to dispatch it.");
                try {
                    data.pendingResult.finish();
                    return;
                } catch (IllegalStateException v4_1) {
                    //
                }
            }
        }
    }

    public static final class myHandler extends Handler {
        myHandler(Looper looper) {
            super(looper);
        }
    }

    public static final class Data {
        ActivityInfo info;
        BroadcastReceiver.PendingResult pendingResult;

        Data(ActivityInfo activityInfo, BroadcastReceiver.PendingResult pendingResult) {
            this.info = activityInfo;
            this.pendingResult = pendingResult;
        }
    }
}
