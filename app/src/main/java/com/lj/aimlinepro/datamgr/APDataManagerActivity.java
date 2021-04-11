package com.lj.aimlinepro.datamgr;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.alibaba.fastjson.JSON;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.data.APRPData;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APMD5Utils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.view.APHighlightRippleButton;
import com.jaeger.library.StatusBarUtil;

import java.util.Map;

public class APDataManagerActivity extends AppCompatActivity {
    public static void start(Context context) {
        Intent intent = new Intent(context, APDataManagerActivity.class);
        context.startActivity(intent);
    }

    private static final String TAG = "APDataManagerActivity";
    private EditText etQuery;
    private APHighlightRippleButton btnQueryOrderId;
    private APHighlightRippleButton btnQueryToken;
    private TextView tvInfo;
    private EditText etTimeout;
    private APHighlightRippleButton btnSaveTimeOut;
    private APHighlightRippleButton btnDelete;
    private RelativeLayout rlWait;
    private Handler mHandler;
    private String mCurrentToken;
    private APRPData mCurrentRPData;
    private APHighlightRippleButton btnSaveNoRecord;
    private APHighlightRippleButton btnQueryRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.aa_activity_datamananger);
        TextView textView = findViewById(R.id.tv_version);
        textView.setText("Version: " + APCustomUtils.getVersionName(this));
        APDataManager.getInstance().init();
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
        btnDelete.setOnClickListener(v -> deleteRPData());
        btnSaveNoRecord.setOnClickListener(v -> saveNRData());
        btnQueryRecord.setOnClickListener(v -> queryNRData());
        checkIsValid();
    }

    private void initView() {
        mHandler = new Handler();
        rlWait = findViewById(R.id.rl_wait);
        etQuery = findViewById(R.id.etQuery);
        btnQueryOrderId = findViewById(R.id.btnQueryOrderId);
        btnQueryToken = findViewById(R.id.btnQueryToken);
        btnDelete = findViewById(R.id.btnDelete);
        tvInfo = findViewById(R.id.tvInfo);
        etTimeout = findViewById(R.id.etTimeout);
        btnSaveTimeOut = findViewById(R.id.btnSaveTimeOut);
        btnSaveNoRecord = findViewById(R.id.btnSaveNoRecord);
        btnQueryRecord = findViewById(R.id.btnQueryRecord);
    }

    private void checkIsValid() { // 先检测连接数据库成功
        rlWait.setVisibility(View.VISIBLE);
        if (APDataManager.getInstance().isValid()) {
            APDataManager.getInstance().fetchRPDataMap();
            mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsValid(), 1000);
    }

    private void checkIsDataFinish() {// 再检测拉取数据库数据成功
        rlWait.setVisibility(View.VISIBLE);
        if (APDataManager.getInstance().isDataFinish()) {
            rlWait.setVisibility(View.GONE);
            return;
        }
        mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
    }

    private void checkIsUpdateFinish() {
        rlWait.setVisibility(View.VISIBLE);
        if (APDataManager.getInstance().isUpdateFinish()) { // 更新后，需要重新拉取数据
            APDataManager.getInstance().fetchRPDataMap();
            mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsUpdateFinish(), 1000);
    }

    private void queryByOrderId() {
        String strOrderId = etQuery.getText().toString();
        if (!TextUtils.isEmpty(strOrderId)) {
            for (Map.Entry<String, APRPData> entry : APDataManager.getInstance().mRPDataMap.entrySet()) {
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
            String strTokenMd5 =  APMD5Utils.getMD5String(strToken);
            for (Map.Entry<String, APRPData> entry : APDataManager.getInstance().mRPDataMap.entrySet()) {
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
                APDataManager.getInstance().tryUpdateRPDataTime(mCurrentToken, strTimeOut);
                checkIsUpdateFinish();
            }
        }
    }

    private void deleteRPData() {
        if (!TextUtils.isEmpty(mCurrentToken) && null != mCurrentRPData) {
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            builder.setCancelable(true);
            String strInfo = String.format("delete:" + mCurrentToken);
            builder.setTitle(strInfo);
            builder.addButton(getResources().getString(R.string.ok),
                    getResources().getColor(R.color.p_button_text_color),
                    getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        APDataManager.getInstance().tryDeleteRPData(mCurrentToken);
                        checkIsUpdateFinish();
                    });
            builder.addButton(getResources().getString(R.string.cancel),
                    getResources().getColor(R.color.p_button_text_color),
                    getResources().getColor(R.color.light_gray),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                    });
            builder.show();
        }
    }

    private void updateInfo(String token, APRPData rpData) {
        if (rpData != null) {
            mCurrentToken = token;
            mCurrentRPData = rpData;
            String strInfo = String.format("token: %s\n" +
                    "mOrderId: %s\n" +
                    "mTimeOut: %s\n", token, rpData.mOrderId, rpData.mTimeOut);
            String strTimeOutEcode = APCustomUtils.encryptAndDencrypt(rpData.mTimeOut,'c');
            if (!rpData.mMap.isEmpty()) {
                for (Map.Entry<String, String> entry : rpData.mMap.entrySet()) {
                    String strPkg = String.format("code: %08x pkg: %s \nETimeout: %s", entry.getKey().hashCode() ^ 0x654321, entry.getValue(), strTimeOutEcode);
                    strInfo += strPkg;
                }
            }
            tvInfo.setText(strInfo);
            etTimeout.setText(rpData.mTimeOut);
            etTimeout.setVisibility(View.VISIBLE);
            btnSaveTimeOut.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            mCurrentToken = null;
            mCurrentRPData = null;
            tvInfo.setText("no find!!");
            etTimeout.setVisibility(View.GONE);
            btnSaveTimeOut.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
        }
    }

    private void saveNRData() {
//        APNoRecordData data = new APNoRecordData();
//        APDataManager.getInstance().trySaveNRData(data);
        APNoRecordData32 data = new APNoRecordData32();
        APDataManager.getInstance().trySaveNRData32(data);
    }

    private void queryNRData() {
        try {
            if (APDataManager.getInstance().mNRDataMgr != null) {
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child: snapshot.getChildren()) {
                            String key = child.getKey();//5_2_2
                            String strJson = child.getValue(String.class);
                            APNoRecordDataEmpty data1 = JSON.parseObject(strJson, APNoRecordDataEmpty.class);
                            APMLog.e(TAG, strJson);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                };
                APDataManager.getInstance().mNRDataMgr.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
        }
    }
}
