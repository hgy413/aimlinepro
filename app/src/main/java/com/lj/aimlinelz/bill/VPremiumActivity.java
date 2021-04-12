package com.lj.aimlinelz.bill;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.ReportUtils;

public class VPremiumActivity extends BasePremiumActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        ReportUtils.getInstance().report(Contants.premium_page_show, bundle);
    }
}
