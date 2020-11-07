package com.hj.aimassist.ads;

import android.content.Context;

import java.util.HashSet;
import java.util.Set;

public abstract class AAAdsEngine {
    public Set<AAAdsListener> mSet;
    protected Context mContext;

    public AAAdsEngine(Context context) {
        mSet = new HashSet();
        mContext = context;
    }

    public abstract String getAdsName();

    public abstract void initAds();

    public abstract boolean isInitAds();

    public abstract void initRewardedAd();

    public abstract boolean isInitRewarded();

    public abstract void showRewardedAd();
}
