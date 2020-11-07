package com.hj.aimassist.process.service;

import android.graphics.Bitmap;
import android.util.Log;

import com.hj.aimassist.AAAppState;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.process.AABBallGame;
import com.hj.aimassist.process.AABBallProccessor;
import com.hj.aimassist.process.AABaseObservable;
import com.hj.aimassist.process.AAIProccessor;

public class AAGameLogicCenter implements AABaseObservable.BaseObservableCallback {
    private boolean isInit = false;

    private static final String TAG = "AAGameLogicCenter";
    private static volatile AAGameLogicCenter instance;
    public AAIProccessor mIProccessor;
    public AABBallGame mBBallGame;
    public int miError;

    public static AAGameLogicCenter getInstance() {
        if (instance == null) {
            synchronized (AAGameLogicCenter.class) {
                if (instance == null) {
                    instance = new AAGameLogicCenter();
                }
            }
        }
        return instance;
    }

    public AAGameLogicCenter() {
        miError = 0;
        AAMainApp.getApp().getAppState().registerCallBack(this);
    }

    public void init() {
        if (isInit) {
            mBBallGame.floatBallShow();
            return;
        }
        mIProccessor = new AABBallProccessor();
        mBBallGame = new AABBallGame();
        mIProccessor.setBallInterface(mBBallGame);
        mBBallGame.floatBallShow();

        isInit = true;
    }

    public void handleBitmap(Bitmap bitmap, int widthGap) {
        try {
            if (mIProccessor != null) {
                mIProccessor.handleBitmap(bitmap, widthGap);
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @Override
    public String getKey() {
        return "AAGameLogicCenter";
    }

    @Override
    public void run(AABaseObservable observable, String key, Object value) {
        int iType;
        AAAppState appState = AAMainApp.getApp().getAppState();
        int hash = key.hashCode();
        if (hash == 0xAA32F5D0) {
            iType = key.equals("orientation") ? 0 : -1;
        } else if (hash == 0x39D73604 && (key.equals("game_state"))) {
            iType = 1;
        } else {
            iType = -1;
        }

        if (iType == 0) { // 方向
            if (mIProccessor != null) {
                if (appState.miRotation == 2 || appState.miRotation == 0) { // 不是横屏
                    if (mBBallGame != null) {
                        mBBallGame.removeView();
                    }
//                    mBBallGame = null;
//                    mIProccessor.setBallInterface(null);
//                    Intent intent = new Intent(AAMainApp.getApp(), AAGameService.class);
//                    intent.setAction(AAContant.action_stop);
//                    try {
//                        if (Build.VERSION.SDK_INT >= 26) {
//                            AAMainApp.getApp().startForegroundService(intent);
//                        } else {
//                            AAMainApp.getApp().startService(intent);
//                        }
//                    } catch (Exception e) {
//                        AAMLog.e(TAG, e.toString());
//                    }
                } else {
                    if (mBBallGame != null) {
                        mBBallGame.floatBallShow();
                    }
                }
            }
        } else if (iType == 1) { // game_state
            if (value.equals("pause")) {
//                if (mBBallGame != null) {
//                    mBBallGame.removeView();
//                }
            } else if (value.equals("resume")) {
//                if (mBBallGame != null) {
//                    mBBallGame.floatBallShow();
//                }
            }
        }
    }
}
