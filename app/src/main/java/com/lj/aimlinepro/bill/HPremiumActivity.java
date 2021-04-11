package com.lj.aimlinepro.bill;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.ReportUtils;

public class HPremiumActivity extends BasePremiumActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, HPremiumActivity.class);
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
        ReportUtils.getInstance().report(Contants.premium_page_show, bundle);
    }
}
