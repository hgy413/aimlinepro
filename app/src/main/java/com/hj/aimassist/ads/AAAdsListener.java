package com.hj.aimassist.ads;

public interface AAAdsListener {

    void onAdInitComplete();

    void onAdClosed();

    void onAdLoaded();

    void onAdLoadFailed(int errorCode, String errorStr);

    void onAdOpened();

    void onAdUserEarnedReward();
}
