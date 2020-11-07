package com.hj.aimassist.ads;

import android.os.Bundle;

import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.hj.aimassist.utils.AAReportUtils;

public class AAReportAdsListener implements AAAdsListener {

    private String mAdsName;
    private int iReportAdLoadFailedNum = 0;

    public AAReportAdsListener(String adsName) {
        mAdsName = adsName;
    }

    @Override
    public void onAdInitComplete() {
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        AAReportUtils.getInstance().report(AAContant.init_succeed, bundle);
    }

    @Override
    public void onAdClosed() {
    }

    @Override
    public void onAdLoaded() {
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        AAReportUtils.getInstance().report(AAContant.reward_ad_loaded, bundle);
    }

    @Override
    public void onAdLoadFailed(int errorCode, String errorStr) {
        if (iReportAdLoadFailedNum <= 2) {
            iReportAdLoadFailedNum ++;
            Bundle bundle = new Bundle();
            bundle.putString("source", mAdsName);
            bundle.putString("code", String.valueOf(errorCode));
            bundle.putString("message", errorStr);
            AAReportUtils.getInstance().report(AAContant.rareward_ad_load_failed, bundle);
        }
    }

    @Override
    public void onAdOpened() {
        int iCount = AAMMKVUtils.getInt(AAContant.rewarded_video_view_count, 0);
        iCount++;
        AAMMKVUtils.putInt(AAContant.rewarded_video_view_count, iCount);
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        bundle.putString("count",  String.valueOf(iCount));
        AAReportUtils.getInstance().report(AAContant.rewarded_video_view_count, bundle);
    }

    @Override
    public void onAdUserEarnedReward() {
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        AAReportUtils.getInstance().report(AAContant.reward_ad_earned_reward, bundle);
    }
}
