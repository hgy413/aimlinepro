package com.eballtool.aimexpert.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

import com.eballtool.aimexpert.R;
import com.jaeger.library.StatusBarUtil;

public class FaqActivity extends AppCompatActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, FaqActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.ae_activity_faq);

        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
}
