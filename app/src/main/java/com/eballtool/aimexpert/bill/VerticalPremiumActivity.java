package com.eballtool.aimexpert.bill;

import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.ReportUtils;
import com.gw.swipeback.SwipeBackLayout;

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
