package com.gy.aimassist.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.gy.aimassist.utils.Contant;
import com.gy.aimassist.utils.ReportUtils;

import cn.jzvd.JzvdStd;

public class VerticalPremiumActivity extends BasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        ReportUtils.getInstance().report(Contant.premium_page_show, bundle);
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
