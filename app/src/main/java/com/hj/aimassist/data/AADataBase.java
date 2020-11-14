package com.hj.aimassist.data;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMD5Utils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAMMKVUtils;


public class AADataBase {
    private static volatile AADataBase instance;
    private static final String TAG = "AADataBase";
    private static final String RPData = "RPData";

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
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
        return mDatabase != null; // 仅在匿名登陆成功时才初始化
    }

    public void init() {
        mAuth = FirebaseAuth.getInstance();
        mAuth.signInAnonymously().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                AAMLog.e(TAG, "signInAnonymously:success");
                mDatabase = FirebaseDatabase.getInstance().getReference().child(RPData);

            } else {
                AAMLog.e(TAG, "signInAnonymously:failure", task.getException());
            }
        });
    }

    public boolean setRPData(AARPData data) {
        if (mDatabase != null) {
            mDatabase.child(data.mVipToken).setValue(data).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void aVoid) {
                    AAMLog.e(TAG, "setRPData success");
                }
            });
        }
        return false;
    }

    public AARPData getRPData(String mVipToken) { // vip token的md5值
        if (mDatabase != null) {
            ValueEventListener  postListener = new ValueEventListener() {

                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    AARPData data = snapshot.child(mVipToken).getValue(AARPData.class);
                    AAMLog.e(TAG, "data:" + data.toString());
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            };
            mDatabase.addListenerForSingleValueEvent(postListener);
        }
        return null;
    }
}
