package com.eballtool.aimexpert.process;

import com.eballtool.aimexpert.AppState;
import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.process.surface.AssistLineView;
import com.eballtool.aimexpert.process.ui.BallIntroView;
import com.eballtool.aimexpert.process.ui.FloatingBall;
import com.eballtool.aimexpert.process.ui.SettingView;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.eballtool.aimexpert.utils.ReportUtils;
import com.eballtool.aimexpert.aexpert.mycore.ACoreBallsInfo;
import com.eballtool.aimexpert.aexpert.mycore.ACoreBlackFrame;

import java.util.concurrent.atomic.AtomicBoolean;

public class BBallGame implements BBallInterface, BaseObservable.BaseObservableCallback {
    private static volatile BBallGame sInstance = null;

    public ACoreBlackFrame mBlackFrameEvent;
    private boolean mIsRewardState;
    private FloatingBall mFloatingBall;
    private BallIntroView mBallIntroView;
    public AtomicBoolean mIsShowAssistLine;
    public AssistLineView mAssistLineView;
    private SettingView mSettingView;
    private long mLastBubbleTime;
    private AppState mAppState;

    public static BBallGame getInstance() {
        if (sInstance == null) {
            synchronized (BBallGame.class) {
                if (sInstance == null) {
                    sInstance = new BBallGame();
                }
            }
        }
        return sInstance;
    }

    public BBallGame() {
        mIsRewardState = false;
        mLastBubbleTime = 0;
        mIsShowAssistLine = new AtomicBoolean(false);
        mLastBubbleTime = MMKVUtils.getLong(Contant.time_last_bubble, -1L);
        mFloatingBall = new FloatingBall(MainApp.getApp());
        mBallIntroView = new BallIntroView(MainApp.getApp());
        mAssistLineView = new AssistLineView(MainApp.getApp());
        mAppState = MainApp.getApp().getAppState();
        mAppState.registerCallBack((this));
        mFloatingBall.setOnClickListener(v -> {
            if (mFloatingBall.isBeginDrag()) {
                return;
            }
            ReportUtils.getInstance().report(Contant.floating_ball_click, null);
            if (mBallIntroView.isShown()) {
                mBallIntroView.removeView();
                mFloatingBall.setMoveEnable(true);
            }
            ReportUtils.getInstance().report(Contant.settings_dialog_show, null);
            if (mSettingView == null) {
                mSettingView = new SettingView(MainApp.getApp());
            }
            mSettingView.showOrHideView();
        });
        mBallIntroView.setBallIntroListener(new BallIntroView.BallIntroViewListener() {
            @Override
            public void ballBubbleClose() {
                ReportUtils.getInstance().report(Contant.floating_ball_bubble_close, null);
                mLastBubbleTime = System.currentTimeMillis();
                mFloatingBall.setMoveEnable(true);
            }

            @Override
            public void ballBubbleClick() {
                ReportUtils.getInstance().report(Contant.floating_ball_bubble_click, null);
                mLastBubbleTime = System.currentTimeMillis();
                if (mSettingView == null) {
                    mSettingView = new SettingView(MainApp.getApp());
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
        ReportUtils.getInstance().report(Contant.floating_ball_show, null);
        mFloatingBall.showOrHideView();
    }

    @Override
    public String getKey() {
        return "BBallGame";
    }

    @Override
    public void run(BaseObservable observable, String key, Object value) {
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
            if (CustomUtils.isEnableTrackLine()) {
                if (mAssistLineView != null) {
                    if (Thread.currentThread() != MainApp.getApp().mGameLoopHandler.getLooper().getThread()) {
                        MainApp.getApp().postGameLoop(() -> {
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
                    MainApp.getApp().post(() -> {
                        mSettingView.update();
                    });
                }
            } else {
                if(mAssistLineView != null) {
                    if (mAssistLineView.isShown()) {
                        if (Thread.currentThread() != MainApp.getApp().mGameLoopHandler.getLooper().getThread()) {
                            MainApp.getApp().postGameLoop(() -> {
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
                    MainApp.getApp().post(() -> {
                        mSettingView.update();
                    });
                }
            }
        }
    }

    public void drawBallsInfoEvent(ACoreBallsInfo bie) {
        if (!mAppState.mIsVip && !mAppState.mIsRewardState && System.currentTimeMillis() - mLastBubbleTime > 180000L) {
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

        if (CustomUtils.isEnableTrackLine()) {
            mAssistLineView.addView();
            mAssistLineView.startSufaceDraw(bie, mBlackFrameEvent);
        }
    }
}
