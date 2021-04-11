package com.lj.aimlinepro.process.service;

import android.graphics.Bitmap;
import android.util.Log;

import com.lj.aimlinepro.APAppState;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.process.APBBallGame;
import com.lj.aimlinepro.process.APBBallProccessor;
import com.lj.aimlinepro.process.APBaseObservable;
import com.lj.aimlinepro.process.APIProccessor;

public class APGameLogicCenter implements APBaseObservable.BaseObservableCallback {
    private boolean isInit = false;

    private static final String TAG = "APGameLogicCenter";
    private static volatile APGameLogicCenter instance;
    public APIProccessor mIProccessor;
    public APBBallGame mBBallGame;
    public int miError;

    public static APGameLogicCenter getInstance() {
        if (instance == null) {
            synchronized (APGameLogicCenter.class) {
                if (instance == null) {
                    instance = new APGameLogicCenter();
                }
            }
        }
        return instance;
    }

    public APGameLogicCenter() {
        miError = 0;
        APMainApp.getApp().getAppState().registerCallBack(this);
    }

    public void init() {
        if (isInit) {
            mBBallGame.floatBallShow();
            return;
        }
        mIProccessor = new APBBallProccessor();
        mBBallGame = new APBBallGame();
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
        return "APGameLogicCenter";
    }

    @Override
    public void run(APBaseObservable observable, String key, Object value) {
        int iType;
        APAppState appState = APMainApp.getApp().getAppState();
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
//                    Intent intent = new Intent(APMainApp.getApp(), APGameService.class);
//                    intent.setAction(APContant.action_stop);
//                    try {
//                        if (Build.VERSION.SDK_INT >= 26) {
//                            APMainApp.getApp().startForegroundService(intent);
//                        } else {
//                            APMainApp.getApp().startService(intent);
//                        }
//                    } catch (Exception e) {
//                        APMLog.e(TAG, e.toString());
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
