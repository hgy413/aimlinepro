package com.eballtool.aimexpert.ads.fb;

import android.content.Context;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.ads.AdsEngine;
import com.eballtool.aimexpert.ads.AdsListener;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.MLog;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.AdSettings;
import com.facebook.ads.AudienceNetworkAds;
import com.facebook.ads.RewardedVideoAd;
import com.facebook.ads.RewardedVideoAdListener;

import java.util.concurrent.atomic.AtomicBoolean;

public class FbAdsEngine extends AdsEngine {
    private static final String TAG = "FbAdsEngine";
    private AtomicBoolean mIsInitAds;

    private AtomicBoolean mIsInitRewarded;
    private RewardedVideoAd mRewardedAd;

    // 尝试试错次数
    private int miTryCount = 0;

    public FbAdsEngine(Context context) {
        super(context);
        mIsInitAds = new AtomicBoolean(false);
        mIsInitRewarded = new AtomicBoolean(false);
    }

    @Override
    public String getAdsName() {
        return Contant.AdFb;
    }

    @Override
    public void initAds() {
        AudienceNetworkAds
                .buildInitSettings(MainApp.getApp())
                .withInitListener(initResult -> {
                    if (initResult.isSuccess()) {
                        MLog.i(TAG, "initAds is Ok");
                        mIsInitAds.set(true);
                        for (AdsListener listener: mSet) {
                            listener.onAdInitComplete();
                        }
                        AdSettings.addTestDevice("2615b9ec-2c9f-4503-94cf-24619a3f92cd");
                        initRewardedAd();
                    }
                })
                .initialize();
    }

    @Override
    public boolean isInitAds() {
        return mIsInitAds.get();
    }

    @Override
    public void initRewardedAd() {
        if (isInitAds()) { // https://developers.facebook.com/docs/audience-network/guides/ad-formats/rewarded-video/android
            createAndLoadRewardedAd();
        }
    }

    @Override
    public boolean isInitRewarded() {
        return mIsInitRewarded.get();
    }

    @Override
    public void showRewardedAd() {
        if (mRewardedAd.isAdLoaded()) {
            mRewardedAd.show();
        }
    }

    private void createAndLoadRewardedAd() {
        mIsInitRewarded.set(false);
        if (mRewardedAd != null) {
            mRewardedAd.destroy();
            mRewardedAd = null;
        }
        mRewardedAd = new RewardedVideoAd(MainApp.getApp(), RemoteConfig.getInstance().getRewardId(false));
        mRewardedAd.setAdListener(new RewardedVideoAdListener() {
            @Override
            public void onError(Ad ad, AdError error) {
                // Rewarded video ad failed to load
                MLog.e(TAG, "Rewarded video ad failed to load: " + error.getErrorMessage());
                mIsInitRewarded.set(false);
                for (AdsListener listener : mSet) {
                    listener.onAdLoadFailed(error.getErrorCode(), "");
                }
                miTryCount ++;
                if (miTryCount <= 3) {
                    MainApp.getApp().postDelayed(() -> createAndLoadRewardedAd(), 1000L);
                }
            }

            @Override
            public void onAdLoaded(Ad ad) {
                // Rewarded video ad is loaded and ready to be displayed
                MLog.d(TAG, "Rewarded video ad is loaded and ready to be displayed!");
                mIsInitRewarded.set(true);
                miTryCount = 0;
                for (AdsListener listener : mSet) {
                    listener.onAdLoaded();
                }
            }

            @Override
            public void onAdClicked(Ad ad) {
                // Rewarded video ad clicked
                MLog.d(TAG, "Rewarded video ad clicked!");
                for (AdsListener listener : mSet) {
                    listener.onAdOpened();
                }
            }

            @Override
            public void onLoggingImpression(Ad ad) {
            }

            @Override
            public void onRewardedVideoCompleted() {
                // Rewarded Video View Complete - the video has been played to the end.
                // You can use this event to initialize your reward
                MLog.d(TAG, "Rewarded video completed!");
                for (AdsListener listener : mSet) {
                    listener.onAdUserEarnedReward();
                }
            }

            @Override
            public void onRewardedVideoClosed() {
                // The Rewarded Video ad was closed - this can occur during the video
                // by closing the app, or closing the end card.
                MLog.d(TAG, "Rewarded video ad closed!");
                for (AdsListener listener : mSet) {
                    listener.onAdClosed();
                }
                MainApp.getApp().postDelayed(() -> createAndLoadRewardedAd(), 1000L);
            }
        });
        mRewardedAd.loadAd();
    }
}
