package com.hj.aimassist.datamgr;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.hj.aimassist.data.AARPData;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAMLog;

import java.util.HashMap;
import java.util.Map;

public class AADataManager {
    private static volatile AADataManager instance;
    private static final String TAG = "AADataManager";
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
    public Map<String, AARPData> mRPDataMap = new HashMap<>();

    public static AADataManager getInstance() {
        if (instance == null) {
            synchronized (AADataManager.class) {
                if (instance == null) {
                    instance = new AADataManager();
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
                            AARPData rpData = child.getValue(AARPData.class);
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
            AAMLog.e(TAG, "[tryUpdateRPData]-strTimeOut:" + timeOut);
            mRPDataMgr.child(token).child("mTimeOut").setValue(timeOut).addOnSuccessListener(aVoid -> {
                AAMLog.e(TAG, "update success");
                mIsUpdate = true;
            });
            return true;
        }
        return false;
    }

    public boolean tryDeleteRPData(String token) {
        if (isValid()) {
            mIsUpdate = false;
            AAMLog.e(TAG, "[tryDeleteRPData]-" + token);
            mRPDataMgr.child(token).removeValue().addOnSuccessListener(aVoid -> {
                AAMLog.e(TAG, "delete success");
                mIsUpdate = true;
            });
            return true;
        }
        return false;
    }

    public void trySaveNRData(AANoRecordData noRecordData) {
        if (isValid()) {
            AAMLog.e(TAG, "[trySaveNRData]");
            String strVersion = noRecordData.strVersion.replace('.', '_');
            String strJson = JSON.toJSONString(noRecordData);
            mNRDataMgr.child(strVersion).setValue(strJson).addOnSuccessListener(aVoid -> {
                AAMLog.e(TAG, "[trySaveNRData] success");
                AADlgCtrlUtils.showToast("[trySaveNRData] success");
            });
        }
    }

    public void trySaveNRData32(AANoRecordData32 noRecordData) {
        if (isValid()) {
            AAMLog.e(TAG, "[trySaveNRData32]");
            String strVersion = noRecordData.strVersion.replace('.', '_');
            String strJson = JSON.toJSONString(noRecordData);
            mNRData32Mgr.child(strVersion).setValue(strJson).addOnSuccessListener(aVoid -> {
                AAMLog.e(TAG, "[trySaveNRData32] success");
                AADlgCtrlUtils.showToast("[trySaveNRData32] success");
            });
        }
    }
}
