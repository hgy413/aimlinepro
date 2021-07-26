package com.lj.aimlinelz.pad;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MLog;

import java.util.concurrent.atomic.AtomicBoolean;

public class PadManager {
    private static final String TAG = "PadManager";
    private static final String PAD = "PAD";
    private static volatile PadManager instance;

    public static PadManager get() {
        if (null == instance) {
            synchronized (PadManager.class) {
                if (null == instance) {
                    instance = new PadManager();
                }
            }
        }
        return instance;
    }

    private AtomicBoolean mIsLoading = new AtomicBoolean(false);
    private AtomicBoolean mIsNeedUpdate = new AtomicBoolean(false);

    public String mPadName;
    public String mPadJson = "";
    DatabaseReference mPadRef;
    public void initPad() {
        if (!CustomUtils.isTablet()) {
            return;
        }
        initPadName(MainApp.getApp());
        fetchPad();
    }

    private void fetchPad() {
        if (mIsLoading.compareAndSet(false, true)) {
            ValueEventListener postListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    try {
                        mPadJson = snapshot.getValue(String.class);
                        Log.e(TAG, "[fetchPad] success：" + mPadJson);
                        if (TextUtils.isEmpty(mPadJson)) {
                            mIsNeedUpdate.set(true);
                        }
                    } catch (Throwable e) {
                        Log.e(TAG, e.toString());
                    }
                    mIsLoading.set(false);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    mIsLoading.set(false);
                }
            };
            mPadRef = FirebaseDatabase.getInstance("https://aimlinepro-pad.firebaseio.com/").getReference().child(PAD).child(mPadName);
            mPadRef.addListenerForSingleValueEvent(postListener);
        }
    }

    public void initPadName(Context context) {
        if (TextUtils.isEmpty(mPadName)) {
            int screenWidth = CustomUtils.getWidthPixels(context);
            int screenHeigh = CustomUtils.getHeightPixels(context);
            mPadName = "" + screenWidth + "_" + screenHeigh;
            Log.e(TAG, "mPadName:" + mPadName);
        }
    }

    public void tryUpdatePadJson(String padJson) {
        try {
            if (mPadRef != null && mIsNeedUpdate.compareAndSet(true, false)) {
                if (!TextUtils.isEmpty(padJson)) {
                    mPadRef.setValue(padJson).addOnSuccessListener(unused -> MLog.e(TAG, "tryUpdatePadJson success"));
                }
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        }
    }
}
