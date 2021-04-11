package com.lj.aimlinepro.bill;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APReportUtils;

public class APHPremiumActivity extends APBasePremiumActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, APHPremiumActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        intent.putExtra("source", "in_game");
        try {
            context.startActivity(intent);
        } catch (Throwable ignore) {
            //
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = new Bundle();
        bundle.putString("source", getSource());
        APReportUtils.getInstance().report(APContant.premium_page_show, bundle);
    }
}
