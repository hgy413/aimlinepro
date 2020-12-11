package com.hj.aimassist.data;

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
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.bill.AARBillHelper;
import com.hj.aimassist.ext.RpHelper;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMD5Utils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAMMKVUtils;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;


public class AADataBase {
    private static volatile AADataBase instance;
    private static final String TAG = "AADataBase";
    private static final String RPData = "RPData1";
    private static final String NRData = "NRData";
    private static final String NRData32 = "NRData32";
    private boolean mIsInit = false;
    public boolean mIsInitData = false;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    public AARPData mRPData;
    public String mVipToken;
    public String mstrTimeOut;
    public boolean mIsNeedSave = true;
    public String mAndroidId;
    public String mRpPkgName;
    public TransactionDetails mDetails;
    public String mEBallVersionName;
    public String mEBallNoRecordJson = "";

    public static AADataBase getInstance() {
        if (instance == null) {
            synchronized (AADataBase.class) {
                if (instance == null) {
                    instance = new AADataBase();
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
                AAMLog.e(TAG, "remotePkgName:" + remotePkgName);
                if (TextUtils.equals(remotePkgName, AAMainApp.getApp().getPackageName())) {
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
        mEBallVersionName = AACustomUtils.getEBallVersionName(AAMainApp.getApp());
        if (!TextUtils.isEmpty(mEBallVersionName)) {
            Log.e(TAG, "mEBallVersionName:" + mEBallVersionName);
            AAMMKVUtils.putString(AAContant.eball_curversion, mEBallVersionName); // 保存当前版本号，再根据版本号取json
            mEBallNoRecordJson = AAMMKVUtils.getString(mEBallVersionName, ""); // 尝试从MMKV取
        }
        mAndroidId = AACustomUtils.getAndroidId(AAMainApp.getApp());
        if (TextUtils.isEmpty(mAndroidId)) {
            AAMLog.e(TAG, "getAndroidId is NULL");
            return;
        }

        mAuth = FirebaseAuth.getInstance();
        mAuth.signInAnonymously().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                AAMLog.e(TAG, "signInAnonymously:success");
                if (AAMainApp.getApp().isMainApp()) {
                    mDetails = getVipInfo();
                    if (mDetails != null) {
                        if (!TextUtils.isEmpty(mDetails.purchaseToken)) {
                            mVipToken = AAMD5Utils.getMD5String(mDetails.purchaseToken);
                            mDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                            initRPData();
                        }
                    }
                } else {
                    Bundle bundle = AACustomUtils.getMetaData();
                    if (bundle != null && bundle.containsKey("test2")) {
                        mVipToken = bundle.getString("test2");
                        AAMLog.e(TAG, "vipToken:" + mVipToken);
                        mDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                        initRPData();
                    } else {
                        AAMLog.e(TAG, "rp package is error");
                        mIsInitData = true;
                    }
                }
                tryFetchNRData(); // 主包和随机包都拉取
            } else {
                AAMLog.e(TAG, "signInAnonymously:failure", task.getException());
            }
        });
    }

    public void initRPData() { // vip token的md5值
        try {
            if (mDatabase != null) {
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        mRPData = snapshot.getValue(AARPData.class);
                        if (AAMainApp.getApp().isMainApp()) {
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
            AAMLog.e(TAG, "[rp_fetchRPData] mRPData-" + mRPData + "(" + mRpPkgName + ")");
        }
    }

    private void fetchMainRPData() {
        if (mRPData == null) { // 如果数据库没有，就构建一个新的
            mRPData = new AARPData();
            mRpPkgName = RpHelper.getNewPackageName();
            mRPData.mMap.put(mAndroidId, mRpPkgName);
            AAMLog.e(TAG, "[fetchMainRPData] [new]mRPData-" + mRPData + "(" + mRpPkgName + ")");
        } else {
            if (mRPData.mMap.isEmpty()) { // 如果数据库中随机包为空，就构建一个新的
                mRpPkgName = RpHelper.getNewPackageName();
                mRPData.mMap.put(mAndroidId, mRpPkgName);
                AAMLog.e(TAG, "[fetchMainRPData] [server]mRPData-" + mRPData);
            } else {
                if (!mRPData.mMap.containsKey(mAndroidId)) {
                    if (mRPData.mMap.size()
                            < AARemoteConfig.getInstance().getLong(AAContant.rp_maxcount)) {// 如果数据库中没有随机包,并且随机包数目没有超限，就构建一个新的
                        mRpPkgName = RpHelper.getNewPackageName();
                        mRPData.mMap.put(mAndroidId, mRpPkgName);
                        AAMLog.e(TAG, "[fetchMainRPData] [server]mRPData-new:" + mRPData + "(" + mRpPkgName + ")");
                    } else {
                        mRPData = null;// 自动置空
                        mIsNeedSave = false;
                        AAMLog.e(TAG, "[fetchMainRPData] [server]mRPData-null");
                    }
                } else {
                    mIsNeedSave = false;
                    mRpPkgName = mRPData.mMap.get(mAndroidId);
                    AAMLog.e(TAG, "[fetchMainRPData] [server]mRPData-exist:" + mRPData + "(" + mRpPkgName + ")");
                }
            }
        }
        if (AAMainApp.getApp().mMainActivity != null) {
            AAMainApp.getApp().mMainActivity.reflashGiftBox();
        }
    }

    // 主包在获取到token时，保存到mmkv，如果下次取得的token不一致，说明token已改变，强制删除数据库原token，通过主包自己来清除部分远程数据库的无效token
    public void tryUpdateLocalVipToken(String vipToken) {
        try {
            String localVipToken = AAMMKVUtils.getString(AAContant.rp_local_viptoken, "");
            AAMMKVUtils.putString(AAContant.rp_local_viptoken, vipToken);
            if (!TextUtils.isEmpty(localVipToken) && !TextUtils.equals(localVipToken,vipToken)) {
                mDatabase.getParent().child(localVipToken).removeValue().addOnSuccessListener(aVoid -> AAMLog.e(TAG, "update success"));
            }
        } catch (Exception e) {
            AAMLog.e(TAG, e.toString());
        }
    }

    public AtomicBoolean mIsSaveSuccessed = new AtomicBoolean(false);
    public boolean trySaveRPDataBeforeRepack() {
        try {
            mIsSaveSuccessed.set(false);
            if (isValid() && AARemoteConfig.getInstance().mInitNetTime != 0) {
                tryUpdateLocalVipToken(mVipToken);

                long periodTime = AARemoteConfig.getInstance().getLong(AAContant.rp_expired_period) * 60 * 1000;
                long expiredTime = AARemoteConfig.getInstance().mInitNetTime + periodTime;
                mstrTimeOut = AACustomUtils.BJTimeConvert(expiredTime);
                AAMLog.e(TAG, "[tryUpdateRPData]-strTimeOut:" + mstrTimeOut);

                mRPData.mTimeOut = mstrTimeOut;
                mRPData.mOrderId = mDetails.orderId;
                mDatabase.setValue(mRPData).addOnSuccessListener(aVoid -> {
                    AAMLog.e(TAG, "setRPData success");
                    mIsSaveSuccessed.set(true);
                });
                return true;
            }
        } catch (Throwable e) {
            AAMLog.e(TAG, e.toString());
        }
        return false;
    }

    private static TransactionDetails getVipInfo() {
        BillingProcessor bp = AARBillHelper.getBill().getBP();
        try {
            if (bp != null) {
                bp.loadOwnedPurchasesFromGoogle();
                String premium_onetime_id = AARemoteConfig.getInstance().getString(AAContant.premium_onetime_id);
                if (bp.isPurchased(premium_onetime_id)) {
                    return bp.getPurchaseTransactionDetails(premium_onetime_id);
                }
                List<String> checkSubsList = AARemoteConfig.getInstance().getCheckSubsList();
                for (String subName : checkSubsList) {
                    if (bp.isSubscribed(subName)) {
                        return bp.getSubscriptionTransactionDetails(subName);
                    }
                }
            }
        } catch (Exception e) {
            AAMLog.e(TAG, e.toString());
        }
        return null;
    }

    public void tryFetchNRData() {
        if (!AACustomUtils.isSupportVAFullMode()) {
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
                            AAMMKVUtils.putString(mEBallVersionName, mEBallNoRecordJson);
                            // AANoRecordDataEmpty data = JSON.parseObject(strJson, AANoRecordDataEmpty.class); // 此处可打开自测数据是否正确
                            AAMLog.e(TAG, "[tryFetchNRData] success");
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                        }
                    };
                    nrDataMgr.addListenerForSingleValueEvent(postListener);
                }
            } catch (Exception e) {
                AAMLog.e(TAG, e.toString());
            }
        }
    }
}
