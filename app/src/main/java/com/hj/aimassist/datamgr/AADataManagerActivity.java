package com.hj.aimassist.datamgr;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.gy.aimassist.R;
import com.hj.aimassist.data.AARPData;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.view.AAHighlightRippleButton;
import com.jaeger.library.StatusBarUtil;

public class AADataManagerActivity extends AppCompatActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, AADataManagerActivity.class);
        context.startActivity(intent);
    }

    private EditText etOrderId;
    private AAHighlightRippleButton btnQueryOrderId;
    private RelativeLayout rlWait;
    private Handler mHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.aa_activity_datamananger);
        TextView textView = findViewById(R.id.tv_version);
        textView.setText("Version: " + AACustomUtils.getVersionName(this));
        AADataManager.getInstance().init();
        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        mHandler = new Handler();
        rlWait = findViewById(R.id.rl_wait);
        etOrderId = findViewById(R.id.etOrderId);
        btnQueryOrderId = findViewById(R.id.btnQueryOrderId);
        btnQueryOrderId.setOnClickListener(v -> queryOrderId());

        checkIsValid();
    }

    private void checkIsValid() { // 先检测连接数据库成功
        rlWait.setVisibility(View.VISIBLE);
        if (AADataManager.getInstance().isValid()) {
            AADataManager.getInstance().fetchRPDataList();
            mHandler.postDelayed(() -> fetchRPDataList(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsValid(), 1000);
    }

    private void fetchRPDataList() {// 再检测拉取数据库数据成功
        rlWait.setVisibility(View.VISIBLE);
        if (AADataManager.getInstance().isDataValid()) {
            rlWait.setVisibility(View.GONE);
            return;
        }
        mHandler.postDelayed(() -> fetchRPDataList(), 1000);
    }

    private void queryOrderId() {
        String strOrderId = etOrderId.getText().toString();
        if (!TextUtils.isEmpty(strOrderId)) {
            AARPData find = AADataManager.getInstance().findByOrderId(strOrderId);
            if (find != null) {

            }
        }
    }
}
