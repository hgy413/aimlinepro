package com.hj.aimassist.process;

import com.hj.aimassist.AAAppState;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.process.surface.AAAssistLineView;
import com.hj.aimassist.process.ui.AABallIntroView;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimsafely.asafely.kernel.myinfo.ASafeBallsInfo;
import com.hj.aimsafely.asafely.kernel.myinfo.ASafeBlackFrame;
import com.hj.aimassist.process.ui.AAFloatingBall;
import com.hj.aimassist.process.ui.AASettingView;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.hj.aimassist.utils.AAReportUtils;

import java.util.concurrent.atomic.AtomicBoolean;

public class AABBallGame implements AABBallInterface, AABaseObservable.BaseObservableCallback {
    private static volatile AABBallGame sInstance = null;

    public ASafeBlackFrame mBlackFrameEvent;
    private boolean mIsRewardState;
    private AAFloatingBall mFloatingBall;
    private AABallIntroView mBallIntroView;
    public AtomicBoolean mIsShowAssistLine;
    public AAAssistLineView mAssistLineView;
    private AASettingView mSettingView;
    private long mLastBubbleTime;
    private AAAppState mAppState;

    public static AABBallGame getInstance() {
        if (sInstance == null) {
            synchronized (AABBallGame.class) {
                if (sInstance == null) {
                    sInstance = new AABBallGame();
                }
            }
        }
        return sInstance;
    }

    public AABBallGame() {
        mIsRewardState = false;
        mLastBubbleTime = 0;
        mIsShowAssistLine = new AtomicBoolean(false);
        mLastBubbleTime = AAMMKVUtils.getLong(AAContant.time_last_bubble, -1L);
        mFloatingBall = new AAFloatingBall(AAMainApp.getApp());
        mBallIntroView = new AABallIntroView(AAMainApp.getApp());
        mAssistLineView = new AAAssistLineView(AAMainApp.getApp());
        mAppState = AAMainApp.getApp().getAppState();
        mAppState.registerCallBack((this));
        mFloatingBall.setOnClickListener(v -> {
            if (mFloatingBall.isBeginDrag()) {
                return;
            }
            AAReportUtils.getInstance().report(AAContant.floating_ball_click, null);
            if (mBallIntroView.isShown()) {
                mBallIntroView.removeView();
                mFloatingBall.setMoveEnable(true);
            }
            AAReportUtils.getInstance().report(AAContant.settings_dialog_show, null);
            if (mSettingView == null) {
                mSettingView = new AASettingView(AAMainApp.getApp());
            }
            mSettingView.showOrHideView();
        });
        mBallIntroView.setBallIntroListener(new AABallIntroView.BallIntroViewListener() {
            @Override
            public void ballBubbleClose() {
                AAReportUtils.getInstance().report(AAContant.floating_ball_bubble_close, null);
                mLastBubbleTime = System.currentTimeMillis();
                mFloatingBall.setMoveEnable(true);
            }

            @Override
            public void ballBubbleClick() {
                AAReportUtils.getInstance().report(AAContant.floating_ball_bubble_click, null);
                mLastBubbleTime = System.currentTimeMillis();
                if (mSettingView == null) {
                    mSettingView = new AASettingView(AAMainApp.getApp());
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
        AAReportUtils.getInstance().report(AAContant.floating_ball_show, null);
        mFloatingBall.showOrHideView();
    }

    @Override
    public String getKey() {
        return "AABBallGame";
    }

    @Override
    public void run(AABaseObservable observable, String key, Object value) {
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
            if (AACustomUtils.isEnableTrackLine()) {
                if (mAssistLineView != null) {
                    if (Thread.currentThread() != AAMainApp.getApp().mGameLoopHandler.getLooper().getThread()) {
                        AAMainApp.getApp().postGameLoop(() -> {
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
                    AAMainApp.getApp().post(() -> {
                        mSettingView.update();
                    });
                }
            } else {
                if(mAssistLineView != null) {
                    if (mAssistLineView.isShown()) {
                        if (Thread.currentThread() != AAMainApp.getApp().mGameLoopHandler.getLooper().getThread()) {
                            AAMainApp.getApp().postGameLoop(() -> {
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
                    AAMainApp.getApp().post(() -> {
                        mSettingView.update();
                    });
                }
            }
        }
    }

    public void drawBallsInfoEvent(ASafeBallsInfo bie) {
        if (!mAppState.mIsVip && !AARemoteConfig.getInstance().isTryVip() && !mAppState.mIsRewardState && System.currentTimeMillis() - mLastBubbleTime > 180000L) {
            mLastBubbleTime = System.currentTimeMillis();
            if ((mSettingView == null || !mSettingView.isShown())
                    && !mBallIntroView.isShown() && !mAppState.mIsGamePauseState) {
                //mFloatingBall.setMoveEnable(false);
                if (mIsRewardState != mAppState.mIsRewardState) {
                    mBallIntroView.showOrHideView();
                    mIsRewardState = mAppState.mIsRewardState;
                }
            }
        }

        if (AACustomUtils.isEnableTrackLine()) {
            mAssistLineView.addView();
            mAssistLineView.startSufaceDraw(bie, mBlackFrameEvent);
        }
    }
}
