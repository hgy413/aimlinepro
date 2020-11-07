package com.hj.aimassist.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AAReportUtils;

import cn.jzvd.JzvdStd;

public class AAVPremiumActivity extends AABasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        AAReportUtils.getInstance().report(AAContant.premium_page_show, bundle);
    }

    @Override
    public void onBackPressed() {
        if (JzvdStd.backPress()) {
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        JzvdStd.releaseAllVideos();
    }
}
