package com.eballtool.aimexpert.ads.admob;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;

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

public class AdMobAdsEngine extends AdsEngine {

    private AtomicBoolean mIsInitAds;
    private AtomicBoolean mIsInitRewarded;
    private RewardedAd mRewardedAd;

    public AdMobAdsEngine(Context context) {
        super(context);
        mIsInitAds = new AtomicBoolean(false);
        mIsInitRewarded = new AtomicBoolean(false);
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
        if (isInitAds()) {
            mRewardedAd = new RewardedAd(mContext, RemoteConfig.getInstance().getString(Contant.reward_ad_id));
            mRewardedAd.loadAd(new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
                @Override
                public void onRewardedAdFailedToLoad(int errorCode) {
                    mIsInitRewarded.set(false);
                    for (AdsListener listener : mSet) {
                        listener.onAdLoadFailed(errorCode, "");
                    }
                }


                @Override
                public void onRewardedAdLoaded() {
                    mIsInitRewarded.set(true);
                    for (AdsListener listener : mSet) {
                        listener.onAdLoaded();
                    }
                }
            });
        }
    }

    @Override
    public boolean isInitRewarded() {
        return mIsInitRewarded.get();
    }

    @Override
    public void showRewardedAd() {
        mRewardedAd.show((Activity) mContext, new RewardedAdCallback() {
            @Override
            public void onRewardedAdClosed() {
                for (AdsListener listener : mSet) {
                    listener.onAdClosed();
                }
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
