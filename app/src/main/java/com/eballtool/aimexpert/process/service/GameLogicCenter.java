package com.eballtool.aimexpert.process.service;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.util.Log;

import com.eballtool.aimexpert.AppState;
import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.process.BBallGame;
import com.eballtool.aimexpert.process.BBallProccessor;
import com.eballtool.aimexpert.process.BaseObservable;
import com.eballtool.aimexpert.process.IProccessor;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.MLog;

public class GameLogicCenter implements BaseObservable.BaseObservableCallback {
    private boolean isInit = false;

    private static final String TAG = "GameLogicCenter";
    private static volatile GameLogicCenter instance;
    public IProccessor mIProccessor;
    public BBallGame mBBallGame;
    public int miError;

    public static GameLogicCenter getInstance() {
        if (instance == null) {
            synchronized (GameLogicCenter.class) {
                if (instance == null) {
                    instance = new GameLogicCenter();
                }
            }
        }
        return instance;
    }

    public GameLogicCenter() {
        miError = 0;
        MainApp.getApp().getAppState().registerCallBack(this);
    }

    public void init() {
        if (isInit) {
            mBBallGame.floatBallShow();
            return;
        }
        mIProccessor = new BBallProccessor();
        mBBallGame = new BBallGame();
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
        return "GameLogicCenter";
    }

    @Override
    public void run(BaseObservable observable, String key, Object value) {
        int iType;
        AppState appState = MainApp.getApp().getAppState();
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
//                    Intent intent = new Intent(MainApp.getApp(), GameService.class);
//                    intent.setAction(Contant.action_stop);
//                    try {
//                        if (Build.VERSION.SDK_INT >= 26) {
//                            MainApp.getApp().startForegroundService(intent);
//                        } else {
//                            MainApp.getApp().startService(intent);
//                        }
//                    } catch (Exception e) {
//                        MLog.e(TAG, e.toString());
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
