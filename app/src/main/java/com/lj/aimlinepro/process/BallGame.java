package com.lj.aimlinepro.process;

import com.lj.aimlinepro.AppState;
import com.lj.aimlinepro.MainApp;
import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.CustomUtils;
import com.lj.aimlinepro.utils.MMKVUtils;
import com.lj.aimlinepro.utils.ReportUtils;
import com.lj.aimlinepro.process.surface.AssistLineView;
import com.lj.aimlinepro.process.ui.BallIntroView;
import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBallsInfo;
import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBlackFrame;
import com.lj.aimlinepro.process.ui.FloatingBall;
import com.lj.aimlinepro.process.ui.APSettingView;

import java.util.concurrent.atomic.AtomicBoolean;

public class BallGame implements BallInterface, BaseObservable.BaseObservableCallback {
    private static volatile BallGame sInstance = null;

    public ASafeBlackFrame mBlackFrameEvent;
    private boolean mIsRewardState;
    private FloatingBall mFloatingBall;
    private BallIntroView mBallIntroView;
    public AtomicBoolean mIsShowAssistLine;
    public AssistLineView mAssistLineView;
    private APSettingView mSettingView;
    private long mLastBubbleTime;
    private AppState mAppState;

    public static BallGame getInstance() {
        if (sInstance == null) {
            synchronized (BallGame.class) {
                if (sInstance == null) {
                    sInstance = new BallGame();
                }
            }
        }
        return sInstance;
    }

    public BallGame() {
        mIsRewardState = false;
        mLastBubbleTime = 0;
        mIsShowAssistLine = new AtomicBoolean(false);
        mLastBubbleTime = MMKVUtils.getLong(Contants.time_last_bubble, -1L);
        mFloatingBall = new FloatingBall(MainApp.getApp());
        mBallIntroView = new BallIntroView(MainApp.getApp());
        mAssistLineView = new AssistLineView(MainApp.getApp());
        mAppState = MainApp.getApp().getAppState();
        mAppState.registerCallBack((this));
        mFloatingBall.setOnClickListener(v -> {
            if (mFloatingBall.isBeginDrag()) {
                return;
            }
            ReportUtils.getInstance().report(Contants.floating_ball_click, null);
            if (mBallIntroView.isShown()) {
                mBallIntroView.removeView();
                mFloatingBall.setMoveEnable(true);
            }
            ReportUtils.getInstance().report(Contants.settings_dialog_show, null);
            if (mSettingView == null) {
                mSettingView = new APSettingView(MainApp.getApp());
            }
            mSettingView.showOrHideView();
        });
        mBallIntroView.setBallIntroListener(new BallIntroView.BallIntroViewListener() {
            @Override
            public void ballBubbleClose() {
                ReportUtils.getInstance().report(Contants.floating_ball_bubble_close, null);
                mLastBubbleTime = System.currentTimeMillis();
                mFloatingBall.setMoveEnable(true);
            }

            @Override
            public void ballBubbleClick() {
                ReportUtils.getInstance().report(Contants.floating_ball_bubble_click, null);
                mLastBubbleTime = System.currentTimeMillis();
                if (mSettingView == null) {
                    mSettingView = new APSettingView(MainApp.getApp());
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
        ReportUtils.getInstance().report(Contants.floating_ball_show, null);
        mFloatingBall.showOrHideView();
    }

    @Override
    public String getKey() {
        return "APBBallGame";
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

    public void drawBallsInfoEvent(ASafeBallsInfo bie) {
        if (CustomUtils.isEnableTrackLine()) {
            mAssistLineView.addView();
            mAssistLineView.startSufaceDraw(bie, mBlackFrameEvent);
        }
    }
}
