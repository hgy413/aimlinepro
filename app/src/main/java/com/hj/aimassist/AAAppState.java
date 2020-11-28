package com.hj.aimassist;

import com.hj.aimassist.process.AABaseObservable;

public class AAAppState extends AABaseObservable {
    public boolean mIsScreenshotState;
    public boolean mIsEnableTraceline;
    public boolean mIsVip; // 支付成功
    public boolean mIsRewardState; // 奖励状态
    public volatile boolean mIsGamePauseState;
    public boolean mIsSupportRefect;
    public boolean mIsSupportThreeLines;
    public int miLineStyle; // 0为thin 1为normal 2为bold
    public volatile int miRotation;
    public boolean miUnknow;
    public boolean mIsDrawGuideLine;
    public boolean mIsDrawGuideLineOk;
    public boolean mIsRemoteLoad;
    public boolean mIsUseAI; // 是否使用AI识别，在虚拟化，并开了fullmode时不使用AI识别
    public int miCurrentStartType; // 当前正在使用的启动方式

    public AAAppState() {
        mIsScreenshotState = false;
        mIsEnableTraceline = false;
        miUnknow = false;
        mIsVip = false;
        mIsRewardState = false;
        mIsSupportRefect = false;
        miLineStyle = 0;
        mIsDrawGuideLine = false;
        mIsDrawGuideLineOk = false;
        mIsRemoteLoad = false;
        mIsUseAI = true;
        miCurrentStartType = 0;
    }

    public boolean setRotation(int rotation) {
        synchronized (AAAppState.class) {
            if (rotation == miRotation) {
                return false;
            }
            if (miUnknow) {
                miUnknow = false;
                return false;
            }
            miRotation = rotation;
            setCanRun();
            runCallback("orientation", Integer.valueOf(rotation));
            return true;
        }
    }

    public void setScreenshotState(boolean isEnable) {
        mIsScreenshotState = isEnable;
        setCanRun();
        runCallback("screenshotState", Boolean.valueOf(isEnable));
    }

    public void setRemoteLoad(boolean isEnable) {
        if (!mIsRemoteLoad) {
            mIsRemoteLoad = true;
            setCanRun();
            runCallback("remoteConfigState", Boolean.valueOf(true));
        }
    }

    public void setLineStyle(int style) {
        if (miLineStyle != style) {
            miLineStyle = style;
            setCanRun();
            runCallback("guidelineStyle", Integer.valueOf(style));
        }
    }

    public void setTraceline(boolean isEnable) {
        mIsEnableTraceline = isEnable;
        setCanRun();
        runCallback("assistLineOpenState", null);
    }

    public void setRefect(boolean isEnable) {
        if (mIsSupportRefect != isEnable) {
            mIsSupportRefect = isEnable;
            setCanRun();
            runCallback("assistLineOpenState", Boolean.valueOf(isEnable));
        }
    }

    public void setThreadLines(boolean isEnable) {
        if (mIsSupportThreeLines != isEnable) {
            mIsSupportThreeLines = isEnable;
            setCanRun();
            runCallback("assistLineOpenState", Boolean.valueOf(isEnable));
        }
    }

    public void setRewardState(boolean isEnable) {
        if (mIsRewardState != isEnable) {
            mIsRewardState = isEnable;
            setCanRun();
            runCallback("rewardState", Boolean.valueOf(isEnable));
        }
    }

    public void setGamePauseState() {
        if (!mIsGamePauseState) {
            mIsGamePauseState = true;
            setCanRun();
            runCallback("game_state", "pause");
        }
    }

    public void setGameResumeState() {
        if (mIsGamePauseState) {
            mIsGamePauseState = false;
            setCanRun();
            runCallback("game_state", "resume");
        }
    }
}
