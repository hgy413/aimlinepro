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
import com.hj.aimassist.utils.AAMD5Utils;
import com.hj.aimassist.view.AAHighlightRippleButton;
import com.jaeger.library.StatusBarUtil;

import java.util.Map;

public class AADataManagerActivity extends AppCompatActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, AADataManagerActivity.class);
        context.startActivity(intent);
    }

    private static final String TAG = "AADataManagerActivity";
    private EditText etQuery;
    private AAHighlightRippleButton btnQueryOrderId;
    private AAHighlightRippleButton btnQueryToken;
    private TextView tvInfo;
    private EditText etTimeout;
    private AAHighlightRippleButton btnSaveTimeOut;
    private RelativeLayout rlWait;
    private Handler mHandler;
    private String mCurrentToken;
    private AARPData mCurrentRPData;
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
        initView();
        btnQueryOrderId.setOnClickListener(v -> queryByOrderId());
        btnQueryToken.setOnClickListener(v -> queryByToken());
        btnSaveTimeOut.setOnClickListener(v -> updateTimeout());
        checkIsValid();
    }

    private void initView() {
        mHandler = new Handler();
        rlWait = findViewById(R.id.rl_wait);
        etQuery = findViewById(R.id.etQuery);
        btnQueryOrderId = findViewById(R.id.btnQueryOrderId);
        btnQueryToken = findViewById(R.id.btnQueryToken);
        tvInfo = findViewById(R.id.tvInfo);
        etTimeout = findViewById(R.id.etTimeout);
        btnSaveTimeOut = findViewById(R.id.btnSaveTimeOut);
    }

    private void checkIsValid() { // 先检测连接数据库成功
        rlWait.setVisibility(View.VISIBLE);
        if (AADataManager.getInstance().isValid()) {
            AADataManager.getInstance().fetchRPDataMap();
            mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsValid(), 1000);
    }

    private void checkIsDataFinish() {// 再检测拉取数据库数据成功
        rlWait.setVisibility(View.VISIBLE);
        if (AADataManager.getInstance().isDataFinish()) {
            rlWait.setVisibility(View.GONE);
            return;
        }
        mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
    }

    private void checkIsUpdateFinish() {
        rlWait.setVisibility(View.VISIBLE);
        if (AADataManager.getInstance().isUpdateFinish()) { // 更新后，需要重新拉取数据
            AADataManager.getInstance().fetchRPDataMap();
            mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsUpdateFinish(), 1000);
    }

    private void queryByOrderId() {
        String strOrderId = etQuery.getText().toString();
        if (!TextUtils.isEmpty(strOrderId)) {
            for (Map.Entry<String, AARPData> entry : AADataManager.getInstance().mRPDataMap.entrySet()) {
                if (TextUtils.equals(entry.getValue().mOrderId, strOrderId)) {
                    updateInfo(entry.getKey(), entry.getValue());
                    return;
                }
            }
            updateInfo(null, null);
        }
    }

    private void queryByToken() {
        String strToken = etQuery.getText().toString();
        if (!TextUtils.isEmpty(strToken)) {
            String strTokenMd5 =  AAMD5Utils.getMD5String(strToken);
            for (Map.Entry<String, AARPData> entry : AADataManager.getInstance().mRPDataMap.entrySet()) {
                if (TextUtils.equals(entry.getKey(), strTokenMd5)) {
                    updateInfo(entry.getKey(), entry.getValue());
                    return;
                }
            }
            updateInfo(null, null);
        }
    }

    private void updateTimeout() {
        if (!TextUtils.isEmpty(mCurrentToken) && null != mCurrentRPData) {
            String strTimeOut = etTimeout.getText().toString();
            if (!TextUtils.isEmpty(strTimeOut) && strTimeOut.length() == 19 && !TextUtils.equals(strTimeOut, mCurrentRPData.mTimeOut)) {
                AADataManager.getInstance().tryUpdateRPDataTime(mCurrentToken, strTimeOut);
                checkIsUpdateFinish();
            }
        }
    }

    private void updateInfo(String token, AARPData rpData) {
        if (rpData != null) {
            mCurrentToken = token;
            mCurrentRPData = rpData;
            String strInfo = String.format("token: %s\n" +
                    "mOrderId: %s\n" +
                    "mTimeOut: %s\n", token, rpData.mOrderId, rpData.mTimeOut);
            tvInfo.setText(strInfo);
            etTimeout.setText(rpData.mTimeOut);
            etTimeout.setVisibility(View.VISIBLE);
            btnSaveTimeOut.setVisibility(View.VISIBLE);
        } else {
            mCurrentToken = null;
            mCurrentRPData = null;
            tvInfo.setText("no find!!");
            etTimeout.setVisibility(View.GONE);
            btnSaveTimeOut.setVisibility(View.GONE);
        }
    }
}
