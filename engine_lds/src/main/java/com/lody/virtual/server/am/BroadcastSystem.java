package com.lody.virtual.server.am;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Message;

import com.lody.virtual.client.core.VirtualCore;
import com.lody.virtual.client.env.SpecialComponentList;
import com.lody.virtual.helper.collection.ArrayMap;
import com.lody.virtual.helper.compat.BuildCompat;
import com.lody.virtual.helper.utils.ComponentUtils;
import com.lody.virtual.helper.utils.Reflect;
import com.lody.virtual.helper.utils.VLog;
import com.lody.virtual.remote.PendingResultData;
import com.lody.virtual.server.pm.PackageSetting;
import com.lody.virtual.server.pm.VAppManagerService;
import com.lody.virtual.server.pm.parser.VPackage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import mirror.RefObject;
import mirror.android.app.ContextImpl;
import mirror.android.app.LoadedApkHuaWei;
import mirror.android.rms.resource.ReceiverResourceLP;
import mirror.android.rms.resource.ReceiverResourceM;
import mirror.android.rms.resource.ReceiverResourceN;

// lds
public class BroadcastSystem {
    private static final String TAG = "BroadcastSystem";
    private static BroadcastSystem instance;
    private static final int mDelayMillis = 8500;

    private Context mContext;
    private VActivityManagerService mActivityManagerService;
    private VAppManagerService mAppManagerService;
    private Handler mBroadcastThreadHandler = null;
    private Handler mBroadcastAnrThreadHandler = null;

    private ArrayMap<String, List<BroadcastReceiver>> mReceiverArrayMap = new ArrayMap<>();
    private Map<IBinder, BroadcastData> broadcastDataMap = new HashMap();

    public static BroadcastSystem getInstance() {
        return BroadcastSystem.instance;
    }

    public static void initInstance(VActivityManagerService activityManagerService, VAppManagerService appManagerService) {
        if (BroadcastSystem.instance != null) {
            VLog.e(TAG, "exist a BroadcastSystem object", new Object[0]);
            return;
        }
        BroadcastSystem.instance = new BroadcastSystem(VirtualCore.get().getContext(), activityManagerService, appManagerService);
    }

    public void addMapAndSendAnrMsg(ActivityInfo info, PendingResultData pendingResultData) {
        BroadcastData v0 = new BroadcastData(info, pendingResultData);
        synchronized (broadcastDataMap) {
            broadcastDataMap.put(pendingResultData.mToken, v0);
        }

        Message msg = new Message();
        msg.obj = pendingResultData.mToken;
        this.mBroadcastAnrThreadHandler.sendMessageDelayed(msg, mDelayMillis);
    }

    public void addReceiverArrayMap(VPackage vPackage) {
        PackageSetting packageSetting = (PackageSetting) vPackage.mExtras;
        Iterator<VPackage.ActivityComponent> it = vPackage.receivers.iterator();
        while (it.hasNext()) {
            VPackage.ActivityComponent next = it.next();
            ActivityInfo activityInfo = next.info;
            List<BroadcastReceiver> list = this.mReceiverArrayMap.get(vPackage.packageName);
            if (list == null) {
                list = new ArrayList<>();
                this.mReceiverArrayMap.put(vPackage.packageName, list);
            }
            IntentFilter intentFilter = new IntentFilter(ComponentUtils.getComponentAction(activityInfo));
            MyBroadcastReceiver receiver = new MyBroadcastReceiver(packageSetting.appId, activityInfo, intentFilter);
            this.mContext.registerReceiver(receiver, intentFilter, null, this.mBroadcastThreadHandler);
            list.add(receiver);
            Iterator it2 = next.intents.iterator();
            while (it2.hasNext()) {
                IntentFilter filter = new IntentFilter(((VPackage.ActivityIntentInfo) it2.next()).filter);
                SpecialComponentList.protectIntentFilter(filter);
                MyBroadcastReceiver myBroadcastReceiver = new MyBroadcastReceiver(packageSetting.appId, activityInfo, filter);
                this.mContext.registerReceiver(myBroadcastReceiver, filter, null, this.mBroadcastThreadHandler);
                list.add(myBroadcastReceiver);
            }
        }
    }

    public void removeBroadcastDataAndUnregister(String pkgName) {
        synchronized (this.broadcastDataMap) {
            Iterator<Map.Entry<IBinder, BroadcastData>> it = this.broadcastDataMap.entrySet().iterator();
            while (it.hasNext()) {
                BroadcastData value = it.next().getValue();
                if (value.info.packageName.equals(pkgName)) {
                    value.pendingResultData.finish();
                    it.remove();
                }
            }
        }
        synchronized (this.mReceiverArrayMap) {
            List<BroadcastReceiver> list = this.mReceiverArrayMap.get(pkgName);
            if (list != null) {
                for (BroadcastReceiver broadcastReceiver : list) {
                    this.mContext.unregisterReceiver(broadcastReceiver);
                }
            }
            this.mReceiverArrayMap.remove(pkgName);
        }
    }

    public boolean removeBroadcastData(IBinder iBinder) {
        BroadcastData remove;
        synchronized (this.broadcastDataMap) {
            remove = this.broadcastDataMap.remove(iBinder);
        }
        if (remove == null) {
            return false;
        }
        this.mBroadcastAnrThreadHandler.removeMessages(0, iBinder);
        remove.pendingResultData.finish();
        return true;
    }

    private BroadcastSystem(Context context, VActivityManagerService activityManagerService, VAppManagerService appManagerService) {
        this.mContext = context;
        this.mAppManagerService = appManagerService;
        this.mActivityManagerService = activityManagerService;
        HandlerThread broadcastThread = new HandlerThread("BroadcastThread");
        HandlerThread broadcastAnrThread = new HandlerThread("BroadcastAnrThread");
        broadcastThread.start();
        broadcastAnrThread.start();
        mBroadcastThreadHandler = new Handler(broadcastThread.getLooper());
        mBroadcastAnrThreadHandler = new Handler(broadcastAnrThread.getLooper());
        init();
    }


    private void init() {
        if (LoadedApkHuaWei.mReceiverResource != null) {
            Object pkgInfo = ContextImpl.mPackageInfo.get(this.mContext);
            if (pkgInfo != null) {
                Object receiverResource = LoadedApkHuaWei.mReceiverResource.get(pkgInfo);
                if (receiverResource != null) {
                    if (BuildCompat.isOreo()) {
                        Map whiteListMap = (Map) Reflect.on(receiverResource).get("mWhiteListMap");

                        List list = (List) whiteListMap.get(0);
                        if (list == null) {
                            list = new ArrayList();
                            whiteListMap.put(0, list);
                        }
                        list.add(this.mContext.getPackageName());
                    } else if (Build.VERSION.SDK_INT >= 24) {
                        RefObject<List<String>> whiteList = ReceiverResourceN.mWhiteList;
                        if (whiteList != null) {
                            List<String> list2 = whiteList.get(receiverResource);
                            ArrayList arrayList = new ArrayList();
                            arrayList.add(this.mContext.getPackageName());
                            if (list2 != null) {
                                arrayList.addAll(list2);
                            }
                            ReceiverResourceN.mWhiteList.set(receiverResource, arrayList);
                        }
                    } else {
                        RefObject<String[]> whiteList = ReceiverResourceM.mWhiteList;
                        if (whiteList != null) {
                            LinkedList linkedList = new LinkedList();
                            Collections.addAll(linkedList, whiteList.get(receiverResource));
                            linkedList.add(this.mContext.getPackageName());
                            ReceiverResourceM.mWhiteList.set(receiverResource, (String[]) linkedList.toArray(new String[linkedList.size()]));
                            return;
                        }
                        RefObject<Object> resourceConfig = ReceiverResourceLP.mResourceConfig;
                        if (resourceConfig != null) {
                            resourceConfig.set(receiverResource, null);
                        }
                    }
                }
            }
        }
    }



    public static final class BroadcastData {
        ActivityInfo info;
        PendingResultData pendingResultData;

        BroadcastData(ActivityInfo activityInfo, PendingResultData pendingResultData) {
            this.info = activityInfo;
            this.pendingResultData = pendingResultData;
        }
    }

    private final class MyBroadcastReceiver extends BroadcastReceiver {
        private int int1;
        private ActivityInfo info;
        private IntentFilter intentFilter;

        public MyBroadcastReceiver(int int1, ActivityInfo info, IntentFilter intentFilter) {
            this.int1 = int1;
            this.info = info;
            this.intentFilter = intentFilter;
        }

        @Override
        public void onReceive(Context context, Intent intent) {

        }
    }
}
