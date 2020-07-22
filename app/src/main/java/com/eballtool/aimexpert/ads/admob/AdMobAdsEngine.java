package com.eballtool.aimexpert.ads.admob;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.ads.AdsEngine;
import com.eballtool.aimexpert.ads.AdsListener;
import com.eballtool.aimexpert.utils.Contant;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdCallback;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

import java.util.concurrent.atomic.AtomicBoolean;


/**
 * 激励广告逻辑
 * 1.app进入开始初始化admob，初始化成功后尝试拉取激励广告
 * 2.激励广告拉取, 设置AtomicBoolean标志位true
 *    2.1. 激励广告拉取成功后设置AtomicBoolean标志位true
 *    2.2. 激励广告拉取失败，延次一秒继续尝试拉取，最多重试三次
 * 3.激励广告播放后，再次回归2
 * 4.MainAcitivity请求播放激励广告
 *     3.1. 激励广告正常播放完，给予奖励
 *     3.2. 激励广告一直未初始化成功，转圈等100秒，给予奖励
 */
public class AdMobAdsEngine extends AdsEngine {

    private AtomicBoolean mIsInitAds;

    // https://github.com/googleads/googleads-mobile-android-mediation google 官方多激励
    private AtomicBoolean mIsInitRewarded;
    private AtomicBoolean mIsSecondInitRewarded;

    private RewardedAd mRewardedAd;
    private RewardedAd mSecondRewardedAd;

    // 尝试试错次数
    private int miTryCount = 0;
    private int miTrySecondCount = 0;

    public AdMobAdsEngine(Context context) {
        super(context);
        mIsInitAds = new AtomicBoolean(false);
        mIsInitRewarded = new AtomicBoolean(false);
        mIsSecondInitRewarded = new AtomicBoolean(false);
    }

    @Override
    public String getAdsName() {
        return Contant.AdMob;
    }

    @Override
    public void initAds() {
        MobileAds.initialize(mContext, initializationStatus -> {
            if (initializationStatus != null) {
                mIsInitAds.set(true);
                for (AdsListener listener: mSet) {
                    listener.onAdInitComplete();
                }
                initRewardedAd();
            }
        });
    }

    @Override
    public boolean isInitAds() {
        return mIsInitAds.get();
    }

    @Override
    public void initRewardedAd() {
        if (isInitAds()) { // https://developers.google.cn/admob/android/rewarded-ads
            createAndLoadRewardedAd();
            createAndLoadSecondRewardedAd();
        }
    }

    @Override
    public boolean isInitRewarded() {
        return mIsInitRewarded.get() || mIsSecondInitRewarded.get();
    }

    @Override
    public void showRewardedAd() {
        if (mRewardedAd.isLoaded()) {
            mRewardedAd.show((Activity) mContext, new RewardedAdCallback() {
                @Override
                public void onRewardedAdClosed() {
                    for (AdsListener listener : mSet) {
                        listener.onAdClosed();
                    }
                    createAndLoadRewardedAd(); // 参考 https://developers.google.cn/admob/android/rewarded-ads
                }

                @Override
                public void onRewardedAdOpened() {
                    for (AdsListener listener : mSet) {
                        listener.onAdOpened();
                    }
                }

                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    for (AdsListener listener : mSet) {
                        listener.onAdUserEarnedReward();
                    }
                }
            });
        } else if (mSecondRewardedAd.isLoaded()) { // 第一个未加载就尝试显示第二个
            mSecondRewardedAd.show((Activity) mContext, new RewardedAdCallback() {
                @Override
                public void onRewardedAdClosed() {
                    for (AdsListener listener : mSet) {
                        listener.onAdClosed();
                    }
                    createAndLoadSecondRewardedAd(); // 参考 https://developers.google.cn/admob/android/rewarded-ads
                }

                @Override
                public void onRewardedAdOpened() {
                    for (AdsListener listener : mSet) {
                        listener.onAdOpened();
                    }
                }

                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    for (AdsListener listener : mSet) {
                        listener.onAdUserEarnedReward();
                    }
                }
            });
        }
    }

    private void createAndLoadRewardedAd() {
        mIsInitRewarded.set(false);
        mRewardedAd = new RewardedAd(mContext, RemoteConfig.getInstance().getString(Contant.reward_ad_id));
        mRewardedAd.loadAd(new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override
            public void onRewardedAdFailedToLoad(int errorCode) {
                mIsInitRewarded.set(false);
                for (AdsListener listener : mSet) {
                    listener.onAdLoadFailed(errorCode, "");
                }
                miTryCount ++;
                if (miTryCount <= 3) {
                    MainApp.getApp().postDelayed(() -> createAndLoadRewardedAd(), 1000L);
                }
            }

            @Override
            public void onRewardedAdLoaded() {
                mIsInitRewarded.set(true);
                miTryCount = 0;
                for (AdsListener listener : mSet) {
                    listener.onAdLoaded();
                }
            }
        });
    }

    private void createAndLoadSecondRewardedAd() {
        mIsSecondInitRewarded.set(false);
        mSecondRewardedAd = new RewardedAd(mContext, RemoteConfig.getInstance().getString(Contant.reward_ad_second_id));
        mSecondRewardedAd.loadAd(new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override
            public void onRewardedAdFailedToLoad(int errorCode) {
                mIsSecondInitRewarded.set(false);
                for (AdsListener listener : mSet) {
                    listener.onAdLoadFailed(errorCode, "");
                }
                miTrySecondCount ++;
                if (miTrySecondCount <= 3) {
                    MainApp.getApp().postDelayed(() -> createAndLoadSecondRewardedAd(), 1000L);
                }
            }

            @Override
            public void onRewardedAdLoaded() {
                mIsSecondInitRewarded.set(true);
                miTrySecondCount = 0;
                for (AdsListener listener : mSet) {
                    listener.onAdLoaded();
                }
            }
        });
    }
}
