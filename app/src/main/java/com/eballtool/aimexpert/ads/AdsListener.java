package com.eballtool.aimexpert.ads;

public interface AdsListener {

    void onAdInitComplete();

    void onAdClosed();

    void onAdLoaded();

    void onAdLoadFailed(int errorCode, String errorStr);

    void onAdOpened();

    void onAdUserEarnedReward();
}
