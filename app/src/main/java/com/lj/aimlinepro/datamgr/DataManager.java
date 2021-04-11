package com.lj.aimlinepro.datamgr;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.lj.aimlinepro.utils.DlgCtrlUtils;
import com.lj.aimlinepro.utils.MLog;

import java.util.HashMap;
import java.util.Map;

public class DataManager {
    private static volatile DataManager instance;
    private static final String TAG = "APDataManager";
    private static final String RPData = "RPData1";
    private static final String NRData = "NRData";
    private static final String NRData32 = "NRData32";
    private FirebaseAuth mAuth;
    private DatabaseReference mRPDataMgr;
    public DatabaseReference mNRDataMgr;
    public DatabaseReference mNRData32Mgr;
    public boolean mIsInit = false;
    public boolean mIsFetchData = false;
    public boolean mIsUpdate = false;
    public Map<String, com.lj.aimlinepro.data.RPData> mRPDataMap = new HashMap<>();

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
                mRPDataMgr = FirebaseDatabase.getInstance().getReference().child(RPData);
                mNRDataMgr = FirebaseDatabase.getInstance().getReference().child(NRData);
                mNRData32Mgr = FirebaseDatabase.getInstance().getReference().child(NRData32);
                mIsInit = true;
            } else {
            }
        });
    }

    public boolean isValid() {
        return mRPDataMgr != null && mNRDataMgr != null && mNRData32Mgr != null; // 仅在匿名登陆成功时才初始化
    }

    public boolean isDataFinish() {
        return mIsFetchData;
    }

    public boolean isUpdateFinish() {
        return mIsUpdate;
    }

    public void fetchRPDataMap() {
        try {
            mIsFetchData = false;
            if (mRPDataMgr != null) {
                mRPDataMap.clear();
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child: snapshot.getChildren()) {
                            String key = child.getKey();
                            com.lj.aimlinepro.data.RPData rpData = child.getValue(com.lj.aimlinepro.data.RPData.class);
                            mRPDataMap.put(key, rpData);
                        }
                        mIsFetchData = true;
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        mIsFetchData = true;
                    }
                };
                mRPDataMgr.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
            mIsFetchData = true;
        }
    }

    public boolean tryUpdateRPDataTime(String token, String timeOut) {
        if (isValid()) {
            mIsUpdate = false;
            MLog.e(TAG, "[tryUpdateRPData]-strTimeOut:" + timeOut);
            mRPDataMgr.child(token).child("mTimeOut").setValue(timeOut).addOnSuccessListener(aVoid -> {
                MLog.e(TAG, "update success");
                mIsUpdate = true;
            });
            return true;
        }
        return false;
    }

    public boolean tryDeleteRPData(String token) {
        if (isValid()) {
            mIsUpdate = false;
            MLog.e(TAG, "[tryDeleteRPData]-" + token);
            mRPDataMgr.child(token).removeValue().addOnSuccessListener(aVoid -> {
                MLog.e(TAG, "delete success");
                mIsUpdate = true;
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
