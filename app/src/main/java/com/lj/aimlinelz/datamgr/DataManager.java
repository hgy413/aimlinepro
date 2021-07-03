package com.lj.aimlinelz.datamgr;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.lj.aimlinelz.data.ALMainData;
import com.lj.aimlinelz.data.ALRPData;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MLog;

import java.util.HashMap;
import java.util.Map;

public class DataManager {
    private static volatile DataManager instance;
    private static final String TAG = "APDataManager";
    private static final String MainData = "MainData";
    private static final String RPData = "RPData";
    private static final String NRData = "NRData";
    private static final String NRData32 = "NRData32";
    private FirebaseAuth mAuth;
    private DatabaseReference mMainDataMgr;
    private DatabaseReference mRPDataMgr;
    public DatabaseReference mNRDataMgr;
    public DatabaseReference mNRData32Mgr;
    public boolean mIsInit = false;
    public boolean mIsFetchMainData = false;
    public boolean mIsFetchRPData = false;
    public boolean mIsMainUpdate = false;
    public boolean mIsRPUpdate = false;
    public Map<String, ALMainData> mMainDataMap = new HashMap<>();
    public Map<String, ALRPData> mRPDataMap = new HashMap<>();

    public static DataManager getInstance() {
        if (instance == null) {
            synchronized (DataManager.class) {
                if (instance == null) {
                    instance = new DataManager();
                }
            }
        }
        return instance;
    }

    public void init() {
        if (mIsInit) {
            return;
        }
        mAuth = FirebaseAuth.getInstance();
        mAuth.signInAnonymously().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                mMainDataMgr = FirebaseDatabase.getInstance().getReference().child(MainData);
                mRPDataMgr = FirebaseDatabase.getInstance().getReference().child(RPData);
                mNRDataMgr = FirebaseDatabase.getInstance().getReference().child(NRData);
                mNRData32Mgr = FirebaseDatabase.getInstance().getReference().child(NRData32);
                mIsInit = true;
            } else {
            }
        });
    }

    public boolean isValid() {
        return mMainDataMgr != null && mRPDataMgr != null && mNRDataMgr != null && mNRData32Mgr != null; // 仅在匿名登陆成功时才初始化
    }

    public boolean isDataFinish() {
        return mIsFetchMainData && mIsFetchRPData;
    }

    public boolean isUpdateMainFinish() {
        return mIsMainUpdate;
    }

    public boolean isUpdateRPFinish() {
        return mIsRPUpdate;
    }

    public void fetchMainDataMap() {
        try {
            mIsFetchMainData = false;
            if (mMainDataMgr != null) {
                mMainDataMap.clear();
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child: snapshot.getChildren()) {
                            String key = child.getKey();
                            ALMainData mainData = child.getValue(ALMainData.class);
                            mMainDataMap.put(key, mainData);
                        }
                        mIsFetchMainData = true;
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        mIsFetchMainData = true;
                    }
                };
                mMainDataMgr.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
            mIsFetchMainData = true;
        }
    }

    public void fetchRPDataMap() {
        try {
            mIsFetchRPData = false;
            if (mRPDataMgr != null) {
                mRPDataMap.clear();
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child: snapshot.getChildren()) {
                            String key = child.getKey();
                            ALRPData rpData = child.getValue(ALRPData.class);
                            mRPDataMap.put(key, rpData);
                        }
                        mIsFetchRPData = true;
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        mIsFetchRPData = true;
                    }
                };
                mRPDataMgr.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
            mIsFetchRPData = true;
        }
    }

    public boolean trySaveMainData(String token, int limitCount) {
        if (isValid()) {
            mIsMainUpdate = false;
            MLog.e(TAG, "[trySaveMainData]-" + token + " limitCount:" + limitCount);
            mMainDataMgr.child(token).child("mMainLimitCount").setValue(limitCount).addOnSuccessListener(avoid -> {
                MLog.e(TAG, "update success");
                mIsMainUpdate = true;
            });
            return true;
        }
        return false;
    }

    public boolean trySaveRPData(String token, int limitCount) {
        if (isValid()) {
            mIsRPUpdate = false;
            MLog.e(TAG, "[trySaveMainData]-" + token + " limitCount:" + limitCount);
            mRPDataMgr.child(token).child("mRPLimitCount").setValue(limitCount).addOnSuccessListener(avoid -> {
                MLog.e(TAG, "update success");
                mIsRPUpdate = true;
            });
            return true;
        }
        return false;
    }

    public boolean tryDeleteMainData(String token) {
        if (isValid()) {
            mIsMainUpdate = false;
            MLog.e(TAG, "[tryDeleteMainData]-" + token);
            mMainDataMgr.child(token).removeValue().addOnSuccessListener(aVoid -> {
                MLog.e(TAG, "delete success");
                mIsMainUpdate = true;
            });
            return true;
        }
        return false;
    }

    public boolean tryDeleteRPData(String token) {
        if (isValid()) {
            mIsRPUpdate = false;
            MLog.e(TAG, "[tryDeleteRPData]-" + token);
            mRPDataMgr.child(token).removeValue().addOnSuccessListener(aVoid -> {
                MLog.e(TAG, "delete success");
                mIsRPUpdate = true;
            });
            return true;
        }
        return false;
    }

    public void trySaveNRData(NoRecordData noRecordData) {
        if (isValid()) {
            MLog.e(TAG, "[trySaveNRData]");
            String strVersion = noRecordData.strVersion.replace('.', '_');
            String strJson = JSON.toJSONString(noRecordData);
            mNRDataMgr.child(strVersion).setValue(strJson).addOnSuccessListener(aVoid -> {
                MLog.e(TAG, "[trySaveNRData] success");
                DlgCtrlUtils.showToast("[trySaveNRData] success");
            });
        }
    }

    public void trySaveNRData32(NoRecordData32 noRecordData) {
        if (isValid()) {
            MLog.e(TAG, "[trySaveNRData32]");
            String strVersion = noRecordData.strVersion.replace('.', '_');
            String strJson = JSON.toJSONString(noRecordData);
            mNRData32Mgr.child(strVersion).setValue(strJson).addOnSuccessListener(aVoid -> {
                MLog.e(TAG, "[trySaveNRData32] success");
                DlgCtrlUtils.showToast("[trySaveNRData32] success");
            });
        }
    }
}
