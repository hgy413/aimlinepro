package com.eballtool.aimexpert.ads.admob;

import android.os.Bundle;

import com.eballtool.aimexpert.ads.AdsListener;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.MLog;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.eballtool.aimexpert.utils.ReportUtils;

public class ReportAdsListener implements AdsListener {

    private String mAdsName;
    private int iReportAdLoadFailedNum = 0;

    public ReportAdsListener(String adsName) {
        mAdsName = adsName;
    }

    @Override
    public void onAdInitComplete() {
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        ReportUtils.getInstance().report(Contant.init_succeed, bundle);
    }

    @Override
    public void onAdClosed() {
    }

    @Override
    public void onAdLoaded() {
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        ReportUtils.getInstance().report(Contant.reward_ad_loaded, bundle);
    }

    @Override
    public void onAdLoadFailed(int errorCode, String errorStr) {
        if (iReportAdLoadFailedNum <= 2) {
            iReportAdLoadFailedNum ++;
            Bundle bundle = new Bundle();
            bundle.putString("source", mAdsName);
            bundle.putString("code", String.valueOf(errorCode));
            bundle.putString("message", errorStr);
            ReportUtils.getInstance().report(Contant.rareward_ad_load_failed, bundle);
        }
    }

    @Override
    public void onAdOpened() {
        int iCount = MMKVUtils.getInt(Contant.rewarded_video_view_count, 0);
        iCount++;
        MMKVUtils.putInt(Contant.rewarded_video_view_count, iCount);
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        bundle.putString("count",  String.valueOf(iCount));
        ReportUtils.getInstance().report(Contant.rewarded_video_view_count, bundle);
    }

    @Override
    public void onAdUserEarnedReward() {
        Bundle bundle = new Bundle();
        bundle.putString("source", mAdsName);
        ReportUtils.getInstance().report(Contant.reward_ad_earned_reward, bundle);
    }
}
