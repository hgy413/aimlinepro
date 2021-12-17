package com.lj.aimlinelz.data;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.aimline.pro.BuildConfig;
import com.aimline.pro.client.env.VirtualRuntime;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.bill.RBillHelper;
import com.lj.aimlinelz.bill.RBilling;
import com.lj.aimlinelz.ext.RpHelper;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.lj.aimlinelz.utils.VipUtil;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import np.annotation.NPVMP;

@NPVMP
public class ALDataBase {
    private static volatile ALDataBase instance;
    private static final String TAG = "APDataBase";
    private static final String MainData = BuildConfig.DEBUG ? "MainData_Test":"MainData";
    private static final String RPData = BuildConfig.DEBUG ? "RPData_Test":"RPData";
    private static final String NRData = "NRData";
    private static final String NRData32 = "NRData32";
    private boolean mIsInit = false;
    public boolean mIsInitMainData = false;
    public boolean mIsInitRPData = false;
    private FirebaseAuth mAuth;
    private DatabaseReference mMainDatabase;
    private DatabaseReference mRPDatabase;
    public ALMainData mMainData;
    public ALRPData mRPData;
    public String mVipToken;
    public String mVipOrderId;
    public boolean mIsCanAutoShowGiftCode = false;
    public String mAndroidId;
    public String mRpPkgName;
    public String mEBallVersionName;
    public String mEBallNoRecordJson = "";

    public boolean mIsMainExceedLimit = false;
    public boolean mIsRPExceedLimit = false;

    private static final String OldTag = "old";
    private static final String OldData = "RPData1";
    private DatabaseReference mOldDataAll;
    private DatabaseReference mRPDataAll;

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

    public boolean isValid() { // mIsInitMainData 来确保已检测过 mIsMainExceedLimit
        return mMainDatabase != null && mIsInitMainData && mRPDatabase != null && mRPData != null && mVipToken != null && mRpPkgName != null; // 仅在匿名登陆成功时才初始化
    }

    public boolean rp_checkValid() {
        if (mRPDatabase != null && mRPData != null && !TextUtils.isEmpty(mRPData.mRPGPI)) {
            if (!mRPData.mRPMap.isEmpty() && mRPData.mRPMap.containsKey(mAndroidId)) {
                String remotePkgName = mRPData.mRPMap.get(mAndroidId);
                MLog.e(TAG, "remotePkgName:" + remotePkgName);
                if (TextUtils.equals(remotePkgName, MainApp.getApp().getPackageName())) {
                    mIsCanAutoShowGiftCode = true; // 设置这个，允许随机包用户直接启动virtual start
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
                    CustomUtils.checkBadAntiOrderEnv(null, mVipOrderId); // 临时这里加一下判断
                    if (!TextUtils.isEmpty(mVipToken)) {
                        mRPDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                        mMainDatabase = FirebaseDatabase.getInstance().getReference().child(MainData).child(mVipToken);
                        initRPData();
                        initMainData();
                        //  fetchOldData();
                    }
                } else {
                    Bundle bundle = CustomUtils.getMetaData();
                    if (bundle != null && bundle.containsKey("test2")) {
                        mVipToken = bundle.getString("test2");
                        MLog.e(TAG, "vipToken:" + mVipToken);
                        mRPDatabase = FirebaseDatabase.getInstance().getReference().child(RPData).child(mVipToken);
                        initRPData();
                    } else {
                        MLog.e(TAG, "rp package is error");
                        mIsInitRPData = true;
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
            if (mRPDatabase != null) {
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        mRPData = snapshot.getValue(ALRPData.class);
                        if (MainApp.getApp().isMainApp()) {
                            fetchMainRPData();
                        } else {
                            rp_fetchRPData();
                        }
                        mIsInitRPData = true;
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                };
                mRPDatabase.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
        }
    }

    private void initMainData() {
        try {
            if (mMainDatabase != null) {
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        mMainData = snapshot.getValue(ALMainData.class);
                        fetchMainData();
                        mIsInitMainData = true;
                        if (MainApp.getApp().mMainActivity != null) { // 再刷一次，因为 isValid中增加了mIsInitMainData = true的条件，这个触发时间有一定延时
                            MainApp.getApp().mMainActivity.reflashGiftBox();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                };
                mMainDatabase.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
        }
    }

    private void fetchMainData() {
        boolean isNeedUpLoad = false;
        try {
            if (mMainData == null) { // 如果数据库没有，就构建一个新的上传
                isNeedUpLoad = true;
                mMainData = new ALMainData();
                mMainData.mMainMap.put(mAndroidId, Contants.MAIN_PKGNAME);
            } else {
                if (mMainData.mIsBlack) {
                    VipUtil.setVipState(false); // 直接设置为非vip
                    DlgCtrlUtils.showToast(MainApp.getApp().getString(R.string.black_tip));
                    MainApp.getApp().postDelayed(() -> {
                        System.exit(0);
                    }, 3000);
                    return;
                }

                if (mMainData.mMainMap.isEmpty()) {
                    isNeedUpLoad = true;
                    mMainData.mMainMap.put(mAndroidId, Contants.MAIN_PKGNAME);
                } else {
                    if (!mMainData.mMainMap.containsKey(mAndroidId)) {
                        if (mMainData.mMainMap.size()
                                < mMainData.mMainLimitCount) {// 如果数据库中主包数目没有超限，就构建一个新的
                            isNeedUpLoad = true;
                            mMainData.mMainMap.put(mAndroidId, Contants.MAIN_PKGNAME);
                        } else {
                            mIsMainExceedLimit = true;
                            MLog.e(TAG, "[fetchMainRPData] [server]mMainData-exceedlimit");
                        }
                    } else {
                        // 不用处理
                    }
                }
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        } finally {
            if (isNeedUpLoad) {
                trySaveMainData();
            }
            if (mIsMainExceedLimit) {
                if (MainApp.getApp().mMainActivity != null) {
                    DlgCtrlUtils.showExceedLimitDlg(MainApp.getApp().mMainActivity, true);
                }
            }
        }
    }

    private void rp_fetchRPData() {
        if (mRPData != null) {
            MLog.e(TAG, "[rp_fetchRPData] mRPData-" + mRPData + "(" + mRpPkgName + ")");
        }
    }

    private void fetchMainRPData() { // 在主包中拉取随机包列表信息
        try {
            String strRPGPI = MMKVUtils.getString(Contants.premium_local_order_data, "");
            if (TextUtils.isEmpty(strRPGPI)) { // 理论上，不可能为空
                MLog.e(TAG, "[fetchMainRPData] strRPGPI is empty");
                VipUtil.setVipState(false); // 直接设置为非vip
                mRPData = null; // 清空，不显示gift code
                return;
            }

            if (mRPData == null) { // 如果数据库没有，就构建一个新的
                mRPData = new ALRPData();
                mRpPkgName = RpHelper.getNewPackageName();
                mRPData.mRPMap.put(mAndroidId, mRpPkgName);
                mRPData.mRPGPI = strRPGPI;
                MLog.e(TAG, "[fetchMainRPData] [new]mRPData-" + mRPData + "(" + mRpPkgName + ")");
            } else { // 原来有数据，不更新mRPGPI，远程查不到就是数据损坏
                if (!TextUtils.equals(mRPData.mRPGPI, OldTag) && // 旧数据转移
                        !isSameOrder(strRPGPI, mRPData.mRPGPI)) {  // 理论上，不可能不相等， 同一个订单系列，token相同，对应key也会相同
                    MLog.e(TAG, "[fetchMainRPData] strRPGPI:" + strRPGPI + " mRPGPI:" + mRPData.mRPGPI);
                    VipUtil.setVipState(false); // 直接设置为非vip
                    mRPData = null; // 清空，不显示gift code
                    return;
                }
                mIsCanAutoShowGiftCode = true; // 后台数据已存在，说明原来至少有一台手机申请过了gift code,注意，这和aimpro逻辑不同了，以前的gift code是标识手机，现在gift code仅用于鉴别是不是google机器检测
                if (mRPData.mRPMap.isEmpty()) { // 如果数据库中随机包为空，就构建一个新的, 考虑到旧的转移过来就是为空，所以不需要再次申请gift code
                    mRpPkgName = RpHelper.getNewPackageName();
                    mRPData.mRPMap.put(mAndroidId, mRpPkgName);
                    MLog.e(TAG, "[fetchMainRPData] [server]mRPData-" + mRPData);
                } else {
                    if (!mRPData.mRPMap.containsKey(mAndroidId)) {
                        if (mRPData.mRPMap.size()
                                < mRPData.mRPLimitCount) {// 如果数据库中没有随机包,并且随机包数目没有超限，就构建一个新的
                            mRpPkgName = RpHelper.getNewPackageName();
                            mRPData.mRPMap.put(mAndroidId, mRpPkgName);
                            MLog.e(TAG, "[fetchMainRPData] [server]mRPData-new:" + mRPData + "(" + mRpPkgName + ")");
                        } else {
                            mRpPkgName = RpHelper.getNewPackageName(); // 先预留一个，方便后续付费增加
                            mIsRPExceedLimit = true;
                            MLog.e(TAG, "[fetchMainRPData] [server]mRPData-exceedlimit");
                        }
                    } else {
                        mRpPkgName = mRPData.mRPMap.get(mAndroidId);
                        MLog.e(TAG, "[fetchMainRPData] [server]mRPData-exist:" + mRPData + "(" + mRpPkgName + ")");
                    }
                }
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        } finally {
            if (MainApp.getApp().mMainActivity != null) {
                MainApp.getApp().mMainActivity.reflashGiftBox();
            }
        }
    }

    public void trySaveMainData() {
        try {
            if (mMainData != null) {
                mMainDatabase.setValue(mMainData).addOnSuccessListener(aVoid -> {
                    MLog.e(TAG, "setMainData success");
                });
            }
        } catch (Throwable e) {
            MLog.e(TAG, e.toString());
        }
    }

    public AtomicBoolean mIsSaveSuccessed = new AtomicBoolean(false);
    public boolean trySaveRPDataBeforeRepack() {
        try {
            mIsSaveSuccessed.set(false);
            String strRPGPI = MMKVUtils.getString(Contants.premium_local_order_data, "");
            if (!TextUtils.isEmpty(strRPGPI) && isValid()) {
                MLog.e(TAG, "[tryUpdateRPData]-strRPGPI:" + strRPGPI);
                mRPData.mRPGPI = strRPGPI;
                mRPData.mOrderId = mVipOrderId;
                mRPDatabase.setValue(mRPData).addOnSuccessListener(aVoid -> {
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

    public boolean isNeedFetchNRData() {
        long minVerCode = RemoteConfig.getInstance().getLong(Contants.db_norecode_fetch_min_vcode);
        long curVerCode = CustomUtils.getVerCode();
        if (curVerCode < minVerCode) {
            return false;
        }

        if (TextUtils.isEmpty(mEBallVersionName)) {
            return false;
        }

        if (TextUtils.isEmpty(mEBallNoRecordJson)) { // 没有就肯定要拉取了
            return true;
        }

        Long lastSaveTime = MMKVUtils.getLong(Contants.db_norecode_savetime, 0);
        Long daltaFetchTime = RemoteConfig.getInstance().getLong(Contants.db_norecode_fetch_timedelta);
        if (System.currentTimeMillis() > lastSaveTime + daltaFetchTime * 1000 * 60) { // daltaFetchTime以分为单位
            return true;
        }
        return false;
    }

    public void tryFetchNRData() {
        if (!CustomUtils.isSupportVAFullMode()) {
            return;
        }
        tryInitEBallVersionName();
        if (isNeedFetchNRData()) {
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
                            MLog.e(TAG, "[tryFetchNRData] success：" + mEBallNoRecordJson);
                            MMKVUtils.putLong(Contants.db_norecode_savetime, System.currentTimeMillis());
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                        }
                    };
                    nrDataMgr.addValueEventListener(postListener); // 使用实时监听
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

    AtomicBoolean mIsCheckOrderFinish = new AtomicBoolean(false);
    public MutableLiveData<Boolean> mCheckOrderRet = new MediatorLiveData<>();

    public void rp_checkValidOrder(long timeOut) {
        MLog.e(TAG, "[rp_checkValidOrder] start");
        HashMap<String, String> requestData = new Gson().fromJson(mRPData.mRPGPI, new TypeToken<HashMap<String, String>>() {
        }.getType());
        RBilling.verifyProduct(requestData, new RBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
            }

            @Override
            public void onVipCheck(boolean isVip) {
                mIsCheckOrderFinish.set(true);
                mCheckOrderRet.postValue(isVip);
            }
        }, null);

        MainApp.getApp().postDelayed(() -> {
            if (mIsCheckOrderFinish.compareAndSet(false, true)) {
                MLog.e(TAG, "[rp_checkValidOrder] time out");
                mCheckOrderRet.postValue(false);
            }
        }, timeOut);
    }


    // 仅用于转移数据
    Set<String> mConvertSet = new HashSet<>();
    private void fetchOldData() {
        if (!BuildConfig.DEBUG) {
            return;
        }
        mOldDataAll = FirebaseDatabase.getInstance().getReference().child(OldData);
        mRPDataAll = FirebaseDatabase.getInstance().getReference().child("RPData");
        if (mOldDataAll != null) {
            ValueEventListener postListener = new ValueEventListener() {

                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot child: snapshot.getChildren()) {
                        String key = child.getKey();
                        mConvertSet.add(key); // 每一个key都伪造一个对应的ALMainData，但是mMainMap没有数目，用于标识此订阅gift code已申请过了
                    }
                    convertNewData();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            };
            mOldDataAll.addListenerForSingleValueEvent(postListener);
        }
    }

    private void convertNewData() {
        if (!BuildConfig.DEBUG) {
            return;
        }
        if (!mConvertSet.isEmpty()) {
            String key = mConvertSet.iterator().next();
            MLog.e(TAG, "[convertNewData]:" + key);
            ALRPData rpData = new ALRPData();
            rpData.mRPGPI = OldTag;
            mRPDataAll.child(key).setValue(rpData).addOnSuccessListener(aVoid -> {
                MLog.e(TAG, "[convertNewData] success");
                mConvertSet.remove(key);
                convertNewData(); // loop
            });
        }
    }

    public boolean isSameOrder(String strLocal, String strRemote) { // 用于解决fastjson和gson生成的字符串不相同的问题
        try {
            HashMap<String, String> localMap = new Gson().fromJson(strLocal, new TypeToken<HashMap<String, String>>() {
            }.getType());
            HashMap<String, String> remoteMap = new Gson().fromJson(strRemote, new TypeToken<HashMap<String, String>>() {
            }.getType());
            String tokenKey = "purchase_token";
            if (localMap.containsKey(tokenKey) && remoteMap.containsKey(tokenKey)) {
                if (localMap.get(tokenKey).equalsIgnoreCase(remoteMap.get(tokenKey))) {
                    return true;
                }
            }
        } catch (Throwable e) {
            //
        }
        return false;
    }
}
