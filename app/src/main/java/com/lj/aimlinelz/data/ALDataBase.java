package com.lj.aimlinelz.data;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.aimline.pro.client.env.VirtualRuntime;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.bill.RBillHelper;
import com.lj.aimlinelz.ext.RpHelper;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MD5Utils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;

import java.util.concurrent.atomic.AtomicBoolean;


public class ALDataBase {
    private static volatile ALDataBase instance;
    private static final String TAG = "APDataBase";
    private static final String RPData = "RPData1";
    private static final String NRData = "NRData";
    private static final String NRData32 = "NRData32";
    private boolean mIsInit = false;
    public boolean mIsInitData = false;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    public ALRPData mRPData;
    public String mVipToken;
    public String mstrTimeOut;
    public boolean mIsNeedSave = true;
    public boolean mIsAutoShowGiftCode = false;
    public String mAndroidId;
    public String mRpPkgName;
    public TransactionDetails mDetails;
    public String mEBallVersionName;
    public String mEBallNoRecordJson = "";

    public static ALDataBase getInstance() {
        if (instance == null) {
            synchronized (ALDataBase.class) {
                if (instance == null) {
                    instance = new ALDataBase();
                }
            }
        }
        return instance;
    }

    public boolean isValid() {
        return mDatabase != null && mRPData != null && mDetails != null && mRpPkgName != null; // 仅在匿名登陆成功时才初始化
    }

    public boolean rp_checkValid() {
        if (mDatabase != null && mRPData != null) {
            if (!mRPData.mMap.isEmpty() && mRPData.mMap.containsKey(mAndroidId)) {
                String remotePkgName = mRPData.mMap.get(mAndroidId);
                MLog.e(TAG, "remotePkgName:" + remotePkgName);
                if (TextUtils.equals(remotePkgName, MainApp.getApp().getPackageName())) {
                    mIsAutoShowGiftCode = true; // 设置这个，允许随机包用户直接启动virtual start
                    return true;
                }
            }
        }
        return false;
    }

    public void init() {
        if (mIsInit) {
            return;
        }
        mIsInit = true;
        tryInitEBallVersionName();
        mAndroidId = CustomUtils.getAndroidId(MainApp.getApp());
        if (TextUtils.isEmpty(mAndroidId)) {
            MLog.e(TAG, "getAndroidId is NULL");
            return;
        }

        mAuth = FirebaseAuth.getInstance();
        mAuth.signInAnonymously().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                MLog.e(TAG, "signInAnonymously:success");
                if (MainApp.getApp().isMainApp()) {
                    mDetails = RBillHelper.getBill().getTransactionDetails();
                    if (mDetails == null) { // 从代理中取
                        mDetails = RBillHelper.getBill2().getTransactionDetails();
                    }
                    if (mDetails != null) {
                        CustomUtils.checkBadAntiOrderEnv(null, mDetails.orderId); // 临时这里加一下判断
                        if (!TextUtils.isEmpty(mDetails.purchaseToken)) {
                            mVipToken = MD5Utils.getMD5String(mDetails.purchaseToken);
                            mDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                            initRPData();
                        }
                    }
                } else {
                    Bundle bundle = CustomUtils.getMetaData();
                    if (bundle != null && bundle.containsKey("test2")) {
                        mVipToken = bundle.getString("test2");
                        MLog.e(TAG, "vipToken:" + mVipToken);
                        mDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                        initRPData();
                    } else {
                        MLog.e(TAG, "rp package is error");
                        mIsInitData = true;
                    }
                }
                tryFetchNRData(); // 主包和随机包都拉取
            } else {
                MLog.e(TAG, "signInAnonymously:failure", task.getException());
            }
        });
    }

    public void initRPData() { // vip token的md5值
        try {
            if (mDatabase != null) {
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        mRPData = snapshot.getValue(ALRPData.class);
                        if (MainApp.getApp().isMainApp()) {
                            fetchMainRPData();
                        } else {
                            rp_fetchRPData();
                        }
                        mIsInitData = true;
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                };
                mDatabase.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
        }
    }

    private void rp_fetchRPData() {
        if (mRPData != null) {
            MLog.e(TAG, "[rp_fetchRPData] mRPData-" + mRPData + "(" + mRpPkgName + ")");
        }
    }

    private void fetchMainRPData() {
        if (mRPData == null) { // 如果数据库没有，就构建一个新的
            mRPData = new ALRPData();
            mRpPkgName = RpHelper.getNewPackageName();
            mRPData.mMap.put(mAndroidId, mRpPkgName);
            MLog.e(TAG, "[fetchMainRPData] [new]mRPData-" + mRPData + "(" + mRpPkgName + ")");
        } else {
            if (mRPData.mMap.isEmpty()) { // 如果数据库中随机包为空，就构建一个新的
                mRpPkgName = RpHelper.getNewPackageName();
                mRPData.mMap.put(mAndroidId, mRpPkgName);
                MLog.e(TAG, "[fetchMainRPData] [server]mRPData-" + mRPData);
            } else {
                if (!mRPData.mMap.containsKey(mAndroidId)) {
                    if (mRPData.mMap.size()
                            < RemoteConfig.getInstance().getLong(Contants.rp_maxcount)) {// 如果数据库中没有随机包,并且随机包数目没有超限，就构建一个新的
                        mRpPkgName = RpHelper.getNewPackageName();
                        mRPData.mMap.put(mAndroidId, mRpPkgName);
                        MLog.e(TAG, "[fetchMainRPData] [server]mRPData-new:" + mRPData + "(" + mRpPkgName + ")");
                    } else {
                        mRPData = null;// 自动置空
                        mIsNeedSave = false;
                        MLog.e(TAG, "[fetchMainRPData] [server]mRPData-null");
                    }
                } else {
                    mIsNeedSave = false;
                    mIsAutoShowGiftCode = true; // 后台已存在，说明原来申请过了
                    mRpPkgName = mRPData.mMap.get(mAndroidId);
                    MLog.e(TAG, "[fetchMainRPData] [server]mRPData-exist:" + mRPData + "(" + mRpPkgName + ")");
                }
            }
        }
        if (MainApp.getApp().mMainActivity != null) {
            MainApp.getApp().mMainActivity.reflashGiftBox();
        }
    }

    // 主包在获取到token时，保存到mmkv，如果下次取得的token不一致，说明token已改变，强制删除数据库原token，通过主包自己来清除部分远程数据库的无效token
    public void tryUpdateLocalVipToken(String vipToken) {
        try {
            String localVipToken = MMKVUtils.getString(Contants.rp_local_viptoken, "");
            MMKVUtils.putString(Contants.rp_local_viptoken, vipToken);
            if (!TextUtils.isEmpty(localVipToken) && !TextUtils.equals(localVipToken,vipToken)) {
                mDatabase.getParent().child(localVipToken).removeValue().addOnSuccessListener(aVoid -> MLog.e(TAG, "update success"));
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        }
    }

    public AtomicBoolean mIsSaveSuccessed = new AtomicBoolean(false);
    public boolean trySaveRPDataBeforeRepack() {
        try {
            mIsSaveSuccessed.set(false);
            if (isValid() && RemoteConfig.getInstance().mInitNetTime != 0) {
                tryUpdateLocalVipToken(mVipToken);

                long periodTime = RemoteConfig.getInstance().getLong(Contants.rp_expired_period) * 60 * 1000;
                long expiredTime = RemoteConfig.getInstance().mInitNetTime + periodTime;
                mstrTimeOut = CustomUtils.BJTimeConvert(expiredTime);
                MLog.e(TAG, "[tryUpdateRPData]-strTimeOut:" + mstrTimeOut);

                mRPData.mTimeOut = mstrTimeOut;
                mRPData.mOrderId = mDetails.orderId;
                mDatabase.setValue(mRPData).addOnSuccessListener(aVoid -> {
                    MLog.e(TAG, "setRPData success");
                    mIsSaveSuccessed.set(true);
                });
                return true;
            }
        } catch (Throwable e) {
            MLog.e(TAG, e.toString());
        }
        return false;
    }

    public void tryFetchNRData() {
        if (!CustomUtils.isSupportVAFullMode()) {
            return;
        }
        tryInitEBallVersionName();
        if (!TextUtils.isEmpty(mEBallVersionName)
            && TextUtils.isEmpty(mEBallNoRecordJson)) {
            try {
                DatabaseReference nrDataMgr = null;
                if (VirtualRuntime.is64bit()) {
                    nrDataMgr = FirebaseDatabase.getInstance().getReference().child(NRData).child(mEBallVersionName);
                } else {
                    nrDataMgr = FirebaseDatabase.getInstance().getReference().child(NRData32).child(mEBallVersionName);
                }
                if (nrDataMgr != null) {
                    ValueEventListener postListener = new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            mEBallNoRecordJson = snapshot.getValue(String.class);
                            MMKVUtils.putString(mEBallVersionName, mEBallNoRecordJson);
                            // APNoRecordDataEmpty data = JSON.parseObject(strJson, APNoRecordDataEmpty.class); // 此处可打开自测数据是否正确
                            MLog.e(TAG, "[tryFetchNRData] success");
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                        }
                    };
                    nrDataMgr.addListenerForSingleValueEvent(postListener);
                }
            } catch (Exception e) {
                MLog.e(TAG, e.toString());
            }
        }
    }

    public void tryInitEBallVersionName() {
        if (TextUtils.isEmpty(mEBallVersionName)) {
            mEBallVersionName = CustomUtils.getEBallVersionName(MainApp.getApp());
            if (!TextUtils.isEmpty(mEBallVersionName)) {
                Log.e(TAG, "mEBallVersionName:" + mEBallVersionName);
                MMKVUtils.putString(Contants.eball_curversion, mEBallVersionName); // 保存当前版本号，再根据版本号取json
                mEBallNoRecordJson = MMKVUtils.getString(mEBallVersionName, ""); // 尝试从MMKV取
            }
        }
    }
}
