package com.hj.aimassist.datamgr;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.hj.aimassist.data.AARPData;

import java.util.ArrayList;
import java.util.List;

public class AADataManager {
    private static volatile AADataManager instance;
    private static final String TAG = "AADataManager";
    private static final String RPData = "RPData1";
    private FirebaseAuth mAuth;
    private DatabaseReference mDataMgr;
    public boolean mIsInit = false;
    public boolean mIsInitData = false;
    public List<AARPData> mRPDataList = new ArrayList<>();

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
                mDataMgr = FirebaseDatabase.getInstance().getReference().child(RPData);
                mIsInit = true;
            } else {
            }
        });
    }

    public boolean isValid() {
        return mDataMgr != null; // 仅在匿名登陆成功时才初始化
    }

    public boolean isDataValid() {
        return mIsInitData;
    }

    public void fetchRPDataList() {
        try {
            mIsInitData = false;
            if (mDataMgr != null) {
                mRPDataList.clear();
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child: snapshot.getChildren()) {
                            AARPData rpData = child.getValue(AARPData.class);
                            mRPDataList.add(rpData);
                            mIsInitData = true;
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        mIsInitData = true;
                    }
                };
                mDataMgr.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
            mIsInitData = true;
        }
    }

    public AARPData findByOrderId(String orderId) {
        try {
            for (AARPData aarpData : mRPDataList) {
                if (TextUtils.equals(orderId, aarpData.mOrderId)) {
                    return aarpData;
                }
            }
        } catch (Exception e) {
            //
        }
        return null;
    }
}
