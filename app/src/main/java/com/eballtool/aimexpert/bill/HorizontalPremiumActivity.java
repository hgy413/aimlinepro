package com.eballtool.aimexpert.bill;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

public class HorizontalPremiumActivity extends BasePremiumActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, HorizontalPremiumActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        intent.putExtra("source", "in_game");
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setFullScreenMode(this);
        Bundle bundle = new Bundle();
        // todo
    }
}
