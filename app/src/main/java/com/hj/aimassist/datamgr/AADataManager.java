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

import java.util.HashMap;
import java.util.Map;

public class AADataManager {
    private static volatile AADataManager instance;
    private static final String TAG = "AADataManager";
    private static final String RPData = "RPData1";
    private FirebaseAuth mAuth;
    private DatabaseReference mDataMgr;
    public boolean mIsInit = false;
    public boolean mIsInitData = false;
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

    public void fetchRPDataMap() {
        try {
            mIsInitData = false;
            if (mDataMgr != null) {
                mRPDataMap.clear();
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child: snapshot.getChildren()) {
                            String key = child.getKey();
                            AARPData rpData = child.getValue(AARPData.class);
                            mRPDataMap.put(key, rpData);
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
}
