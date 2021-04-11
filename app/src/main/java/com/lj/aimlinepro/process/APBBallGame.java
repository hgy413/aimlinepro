package com.lj.aimlinepro.process;

import com.lj.aimlinepro.APAppState;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APMMKVUtils;
import com.lj.aimlinepro.utils.APReportUtils;
import com.lj.aimlinepro.process.surface.APAssistLineView;
import com.lj.aimlinepro.process.ui.APBallIntroView;
import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBallsInfo;
import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBlackFrame;
import com.lj.aimlinepro.process.ui.APFloatingBall;
import com.lj.aimlinepro.process.ui.APSettingView;

import java.util.concurrent.atomic.AtomicBoolean;

public class APBBallGame implements APBBallInterface, APBaseObservable.BaseObservableCallback {
    private static volatile APBBallGame sInstance = null;

    public ASafeBlackFrame mBlackFrameEvent;
    private boolean mIsRewardState;
    private APFloatingBall mFloatingBall;
    private APBallIntroView mBallIntroView;
    public AtomicBoolean mIsShowAssistLine;
    public APAssistLineView mAssistLineView;
    private APSettingView mSettingView;
    private long mLastBubbleTime;
    private APAppState mAppState;

    public static APBBallGame getInstance() {
        if (sInstance == null) {
            synchronized (APBBallGame.class) {
                if (sInstance == null) {
                    sInstance = new APBBallGame();
                }
            }
        }
        return sInstance;
    }

    public APBBallGame() {
        mIsRewardState = false;
        mLastBubbleTime = 0;
        mIsShowAssistLine = new AtomicBoolean(false);
        mLastBubbleTime = APMMKVUtils.getLong(APContant.time_last_bubble, -1L);
        mFloatingBall = new APFloatingBall(APMainApp.getApp());
        mBallIntroView = new APBallIntroView(APMainApp.getApp());
        mAssistLineView = new APAssistLineView(APMainApp.getApp());
        mAppState = APMainApp.getApp().getAppState();
        mAppState.registerCallBack((this));
        mFloatingBall.setOnClickListener(v -> {
            if (mFloatingBall.isBeginDrag()) {
                return;
            }
            APReportUtils.getInstance().report(APContant.floating_ball_click, null);
            if (mBallIntroView.isShown()) {
                mBallIntroView.removeView();
                mFloatingBall.setMoveEnable(true);
            }
            APReportUtils.getInstance().report(APContant.settings_dialog_show, null);
            if (mSettingView == null) {
                mSettingView = new APSettingView(APMainApp.getApp());
            }
            mSettingView.showOrHideView();
        });
        mBallIntroView.setBallIntroListener(new APBallIntroView.BallIntroViewListener() {
            @Override
            public void ballBubbleClose() {
                APReportUtils.getInstance().report(APContant.floating_ball_bubble_close, null);
                mLastBubbleTime = System.currentTimeMillis();
                mFloatingBall.setMoveEnable(true);
            }

            @Override
            public void ballBubbleClick() {
                APReportUtils.getInstance().report(APContant.floating_ball_bubble_click, null);
                mLastBubbleTime = System.currentTimeMillis();
                if (mSettingView == null) {
                    mSettingView = new APSettingView(APMainApp.getApp());
                }
                mSettingView.showOrHideView();
                mFloatingBall.setMoveEnable(true);
            }
        });
    }

    public void removeView() {
        if (mFloatingBall != null && (mFloatingBall.isShown())) {
            mFloatingBall.removeView();
        }

        if (mBallIntroView != null && (mBallIntroView.isShown())) {
            mBallIntroView.removeView();
        }

        if (mAssistLineView != null && (mAssistLineView.isShown())) {
            mAssistLineView.removeView();
        }

        if (mSettingView != null && (mSettingView.isShown())) {
            mSettingView.removeView();
        }
    }

    public void floatBallShow() {
        APReportUtils.getInstance().report(APContant.floating_ball_show, null);
        mFloatingBall.showOrHideView();
    }

    @Override
    public String getKey() {
        return "APBBallGame";
    }

    @Override
    public void run(APBaseObservable observable, String key, Object value) {
        int iType;
        int hash = key.hashCode();
        if (hash == 0xD73FCEEA) {
            iType = key.equals("assistLineOpenState") ? 0 : -1;
        } else if (hash == 877903563 && (key.equals("screenshotState"))) {
            iType = 1;
        } else {
            iType = -1;
        }

        if (iType == 0 || iType == 1) {
            if (APCustomUtils.isEnableTrackLine()) {
                if (mAssistLineView != null) {
                    if (Thread.currentThread() != APMainApp.getApp().mGameLoopHandler.getLooper().getThread()) {
                        APMainApp.getApp().postGameLoop(() -> {
                            mAssistLineView.addView();
                            mAssistLineView.startSufaceDraw(null, null);
                            mAssistLineView.setDraw3lines(mAppState.mIsSupportThreeLines);
                        });
                    } else {
                        mAssistLineView.addView();
                        mAssistLineView.startSufaceDraw(null, null);
                        mAssistLineView.setDraw3lines(mAppState.mIsSupportThreeLines);
                    }
                }
                mFloatingBall.setFloatballDrawable();
                if (mSettingView != null) {
                    APMainApp.getApp().post(() -> {
                        mSettingView.update();
                    });
                }
            } else {
                if(mAssistLineView != null) {
                    if (mAssistLineView.isShown()) {
                        if (Thread.currentThread() != APMainApp.getApp().mGameLoopHandler.getLooper().getThread()) {
                            APMainApp.getApp().postGameLoop(() -> {
                                mAssistLineView.removeView();
                            });
                        } else {
                            mAssistLineView.removeView();
                        }
                    }
                    mAssistLineView.setDraw3lines(mAppState.mIsSupportThreeLines);
                }

                mFloatingBall.setFloatballDrawable();
                if (mSettingView != null) {
                    APMainApp.getApp().post(() -> {
                        mSettingView.update();
                    });
                }
            }
        }
    }

    public void drawBallsInfoEvent(ASafeBallsInfo bie) {
        if (APCustomUtils.isEnableTrackLine()) {
            mAssistLineView.addView();
            mAssistLineView.startSufaceDraw(bie, mBlackFrameEvent);
        }
    }
}
