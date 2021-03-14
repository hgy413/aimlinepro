package com.hj.assistpro.data;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.aimassist.pro.client.env.VirtualRuntime;
import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.hj.assistpro.APMainApp;
import com.hj.assistpro.APRemoteConfig;
import com.hj.assistpro.bill.APRBillHelper;
import com.hj.assistpro.ext.RpHelper;
import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APCustomUtils;
import com.hj.assistpro.utils.APMD5Utils;
import com.hj.assistpro.utils.APMLog;
import com.hj.assistpro.utils.APMMKVUtils;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;


public class APDataBase {
    private static volatile APDataBase instance;
    private static final String TAG = "APDataBase";
    private static final String RPData = "RPData1";
    private static final String NRData = "NRData";
    private static final String NRData32 = "NRData32";
    private boolean mIsInit = false;
    public boolean mIsInitData = false;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    public APRPData mRPData;
    public String mVipToken;
    public String mstrTimeOut;
    public boolean mIsNeedSave = true;
    public String mAndroidId;
    public String mRpPkgName;
    public TransactionDetails mDetails;
    public String mEBallVersionName;
    public String mEBallNoRecordJson = "";

    public static APDataBase getInstance() {
        if (instance == null) {
            synchronized (APDataBase.class) {
                if (instance == null) {
                    instance = new APDataBase();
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
                APMLog.e(TAG, "remotePkgName:" + remotePkgName);
                if (TextUtils.equals(remotePkgName, APMainApp.getApp().getPackageName())) {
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
        mEBallVersionName = APCustomUtils.getEBallVersionName(APMainApp.getApp());
        if (!TextUtils.isEmpty(mEBallVersionName)) {
            Log.e(TAG, "mEBallVersionName:" + mEBallVersionName);
            APMMKVUtils.putString(APContant.eball_curversion, mEBallVersionName); // 保存当前版本号，再根据版本号取json
            mEBallNoRecordJson = APMMKVUtils.getString(mEBallVersionName, ""); // 尝试从MMKV取
        }
        mAndroidId = APCustomUtils.getAndroidId(APMainApp.getApp());
        if (TextUtils.isEmpty(mAndroidId)) {
            APMLog.e(TAG, "getAndroidId is NULL");
            return;
        }

        mAuth = FirebaseAuth.getInstance();
        mAuth.signInAnonymously().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                APMLog.e(TAG, "signInAnonymously:success");
                if (APMainApp.getApp().isMainApp()) {
                    mDetails = getVipInfo();
                    if (mDetails != null) {
                        APCustomUtils.checkBadAntiOrderEnv(null, mDetails.orderId); // 临时这里加一下判断
                        if (!TextUtils.isEmpty(mDetails.purchaseToken)) {
                            mVipToken = APMD5Utils.getMD5String(mDetails.purchaseToken);
                            mDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                            initRPData();
                        }
                    }
                } else {
                    Bundle bundle = APCustomUtils.getMetaData();
                    if (bundle != null && bundle.containsKey("test2")) {
                        mVipToken = bundle.getString("test2");
                        APMLog.e(TAG, "vipToken:" + mVipToken);
                        mDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                        initRPData();
                    } else {
                        APMLog.e(TAG, "rp package is error");
                        mIsInitData = true;
                    }
                }
                tryFetchNRData(); // 主包和随机包都拉取
            } else {
                APMLog.e(TAG, "signInAnonymously:failure", task.getException());
            }
        });
    }

    public void initRPData() { // vip token的md5值
        try {
            if (mDatabase != null) {
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        mRPData = snapshot.getValue(APRPData.class);
                        if (APMainApp.getApp().isMainApp()) {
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
            APMLog.e(TAG, "[rp_fetchRPData] mRPData-" + mRPData + "(" + mRpPkgName + ")");
        }
    }

    private void fetchMainRPData() {
        if (mRPData == null) { // 如果数据库没有，就构建一个新的
            mRPData = new APRPData();
            mRpPkgName = RpHelper.getNewPackageName();
            mRPData.mMap.put(mAndroidId, mRpPkgName);
            APMLog.e(TAG, "[fetchMainRPData] [new]mRPData-" + mRPData + "(" + mRpPkgName + ")");
        } else {
            if (mRPData.mMap.isEmpty()) { // 如果数据库中随机包为空，就构建一个新的
                mRpPkgName = RpHelper.getNewPackageName();
                mRPData.mMap.put(mAndroidId, mRpPkgName);
                APMLog.e(TAG, "[fetchMainRPData] [server]mRPData-" + mRPData);
            } else {
                if (!mRPData.mMap.containsKey(mAndroidId)) {
                    if (mRPData.mMap.size()
                            < APRemoteConfig.getInstance().getLong(APContant.rp_maxcount)) {// 如果数据库中没有随机包,并且随机包数目没有超限，就构建一个新的
                        mRpPkgName = RpHelper.getNewPackageName();
                        mRPData.mMap.put(mAndroidId, mRpPkgName);
                        APMLog.e(TAG, "[fetchMainRPData] [server]mRPData-new:" + mRPData + "(" + mRpPkgName + ")");
                    } else {
                        mRPData = null;// 自动置空
                        mIsNeedSave = false;
                        APMLog.e(TAG, "[fetchMainRPData] [server]mRPData-null");
                    }
                } else {
                    mIsNeedSave = false;
                    mRpPkgName = mRPData.mMap.get(mAndroidId);
                    APMLog.e(TAG, "[fetchMainRPData] [server]mRPData-exist:" + mRPData + "(" + mRpPkgName + ")");
                }
            }
        }
        if (APMainApp.getApp().mMainActivity != null) {
            APMainApp.getApp().mMainActivity.reflashGiftBox();
        }
    }

    // 主包在获取到token时，保存到mmkv，如果下次取得的token不一致，说明token已改变，强制删除数据库原token，通过主包自己来清除部分远程数据库的无效token
    public void tryUpdateLocalVipToken(String vipToken) {
        try {
            String localVipToken = APMMKVUtils.getString(APContant.rp_local_viptoken, "");
            APMMKVUtils.putString(APContant.rp_local_viptoken, vipToken);
            if (!TextUtils.isEmpty(localVipToken) && !TextUtils.equals(localVipToken,vipToken)) {
                mDatabase.getParent().child(localVipToken).removeValue().addOnSuccessListener(aVoid -> APMLog.e(TAG, "update success"));
            }
        } catch (Exception e) {
            APMLog.e(TAG, e.toString());
        }
    }

    public AtomicBoolean mIsSaveSuccessed = new AtomicBoolean(false);
    public boolean trySaveRPDataBeforeRepack() {
        try {
            mIsSaveSuccessed.set(false);
            if (isValid() && APRemoteConfig.getInstance().mInitNetTime != 0) {
                tryUpdateLocalVipToken(mVipToken);

                long periodTime = APRemoteConfig.getInstance().getLong(APContant.rp_expired_period) * 60 * 1000;
                long expiredTime = APRemoteConfig.getInstance().mInitNetTime + periodTime;
                mstrTimeOut = APCustomUtils.BJTimeConvert(expiredTime);
                APMLog.e(TAG, "[tryUpdateRPData]-strTimeOut:" + mstrTimeOut);

                mRPData.mTimeOut = mstrTimeOut;
                mRPData.mOrderId = mDetails.orderId;
                mDatabase.setValue(mRPData).addOnSuccessListener(aVoid -> {
                    APMLog.e(TAG, "setRPData success");
                    mIsSaveSuccessed.set(true);
                });
                return true;
            }
        } catch (Throwable e) {
            APMLog.e(TAG, e.toString());
        }
        return false;
    }

    private static TransactionDetails getVipInfo() {
        BillingProcessor bp = APRBillHelper.getBill().getBP();
        try {
            if (bp != null) {
                bp.loadOwnedPurchasesFromGoogle();
                String premium_onetime_id = APRemoteConfig.getInstance().getString(APContant.premium_onetime_id);
                if (bp.isPurchased(premium_onetime_id)) {
                    return bp.getPurchaseTransactionDetails(premium_onetime_id);
                }
                List<String> checkSubsList = APRemoteConfig.getInstance().getCheckSubsList();
                for (String subName : checkSubsList) {
                    if (bp.isSubscribed(subName)) {
                        return bp.getSubscriptionTransactionDetails(subName);
                    }
                }
            }
        } catch (Exception e) {
            APMLog.e(TAG, e.toString());
        }
        return null;
    }

    public void tryFetchNRData() {
        if (!APCustomUtils.isSupportVAFullMode()) {
            return;
        }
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
                            APMMKVUtils.putString(mEBallVersionName, mEBallNoRecordJson);
                            // APNoRecordDataEmpty data = JSON.parseObject(strJson, APNoRecordDataEmpty.class); // 此处可打开自测数据是否正确
                            APMLog.e(TAG, "[tryFetchNRData] success");
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                        }
                    };
                    nrDataMgr.addListenerForSingleValueEvent(postListener);
                }
            } catch (Exception e) {
                APMLog.e(TAG, e.toString());
            }
        }
    }
}
