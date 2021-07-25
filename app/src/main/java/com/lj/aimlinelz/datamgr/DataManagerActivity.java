package com.lj.aimlinelz.datamgr;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.aimline.pro.BuildConfig;
import com.alibaba.fastjson.JSON;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.data.ALMainData;
import com.lj.aimlinelz.data.ALRPData;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MD5Utils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.view.HighlightRippleButton;
import com.jaeger.library.StatusBarUtil;

import java.util.Map;

public class DataManagerActivity extends AppCompatActivity {
    public static void start(Context context) {
        if (!BuildConfig.DEBUG) {
            DlgCtrlUtils.showToast("error.,please check!!!!");
        } else {
            Intent intent = new Intent(context, DataManagerActivity.class);
            context.startActivity(intent);
        }
    }

    private static final String TAG = "APDataManagerActivity";
    private EditText etQuery;
    private HighlightRippleButton btnQueryToken;

    private LinearLayout ll_Data;

    private LinearLayout ll_MainData;
    private EditText etMainLimitCount;
    private TextView tvMainDataInfo;
    private HighlightRippleButton btnDeleteMainData;
    private HighlightRippleButton btnSaveMainData;

    private LinearLayout ll_rpData;
    private EditText etRpLimitCount;
    private TextView tvRpDataInfo;
    private HighlightRippleButton btnDeleteRpData;
    private HighlightRippleButton btnSaveRpData;

    private HighlightRippleButton btnSaveNoRecord;
    private HighlightRippleButton btnQueryRecord;

    private String mCurrentMainTokenMd5;
    private String mCurrentRPTokenMd5;
    private ALMainData mCurrentMainData;
    private ALRPData mCurrentRPData;

    private RelativeLayout rlWait;
    private Handler mHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.activity_datamananger);
        TextView textView = findViewById(R.id.tv_version);
        textView.setText("Version: " + CustomUtils.getVersionName(this));
        DataManager.getInstance().init();
        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        initView();
        checkIsValid();
    }

    private void initView() {
        mHandler = new Handler();
        rlWait = findViewById(R.id.rl_wait);
        etQuery = findViewById(R.id.etQuery);
        btnQueryToken = findViewById(R.id.btnQueryToken);

        ll_Data = findViewById(R.id.ll_Data);

        ll_MainData = findViewById(R.id.ll_MainData);
        etMainLimitCount = findViewById(R.id.etMainLimitCount);
        tvMainDataInfo = findViewById(R.id.tvMainDataInfo);
        btnDeleteMainData = findViewById(R.id.btnDeleteMainData);
        btnSaveMainData = findViewById(R.id.btnSaveMainData);

        ll_rpData = findViewById(R.id.ll_rpData);
        etRpLimitCount = findViewById(R.id.etRpLimitCount);
        tvRpDataInfo = findViewById(R.id.tvRpDataInfo);
        btnDeleteRpData = findViewById(R.id.btnDeleteRpData);
        btnSaveRpData = findViewById(R.id.btnSaveRpData);

        btnSaveNoRecord = findViewById(R.id.btnSaveNoRecord);
        btnQueryRecord = findViewById(R.id.btnQueryRecord);

        btnQueryToken.setOnClickListener(v -> queryByToken());

        btnSaveMainData.setOnClickListener(v -> onSaveMainData());
        btnSaveRpData.setOnClickListener(v -> onSaveRpData());

        btnDeleteMainData.setOnClickListener(v -> onDeleteMainData());
        btnDeleteRpData.setOnClickListener(v -> onDeleteRpData());

        btnSaveNoRecord.setOnClickListener(v -> saveNRData());
        btnQueryRecord.setOnClickListener(v -> queryNRData());
        // 防止误点击
        btnSaveNoRecord.setVisibility(View.GONE);
        btnQueryRecord.setVisibility(View.GONE);
    }

    private void checkIsValid() { // 先检测连接数据库成功
        rlWait.setVisibility(View.VISIBLE);
        if (DataManager.getInstance().isValid()) {
            DataManager.getInstance().fetchMainDataMap();
            DataManager.getInstance().fetchRPDataMap();
            mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsValid(), 1000);
    }

    private void checkIsDataFinish() {// 再检测拉取数据库数据成功
        rlWait.setVisibility(View.VISIBLE);
        if (DataManager.getInstance().isDataFinish()) {
            rlWait.setVisibility(View.GONE);
            for (Map.Entry<String, ALRPData> entry : DataManager.getInstance().mRPDataMap.entrySet()) {
                ALRPData rpData = entry.getValue();
                if (!TextUtils.isEmpty(rpData.mOrderId)) {
                    MLog.e(TAG, "[checkIsDataFinish]:" + rpData.mOrderId);
                }
            }
            return;
        }
        mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
    }

    //----------------------------------------------------------------------------------------------
    private void queryByToken() {
        ll_Data.setVisibility(View.GONE);
        ll_MainData.setVisibility(View.GONE);
        ll_rpData.setVisibility(View.GONE);
        mCurrentMainTokenMd5 = null;
        mCurrentMainData = null;
        mCurrentRPTokenMd5 = null;
        mCurrentRPData = null;
        String strToken = etQuery.getText().toString();
        if (!TextUtils.isEmpty(strToken)) {
            ALMainData mainData = null;
            String mainTokenMd5 = null;
            String strTokenMd5 = MD5Utils.getMD5String(strToken); // 我们允许直接传入tokenMd5
            for (Map.Entry<String, ALMainData> entry : DataManager.getInstance().mMainDataMap.entrySet()) {
                if (TextUtils.equals(entry.getKey(), strTokenMd5) || TextUtils.equals(entry.getKey(), strToken)) {
                    mainTokenMd5 = entry.getKey();
                    mainData = entry.getValue();
                    break;
                }
            }
            ALRPData rpData = null;
            String rpTokenMd5 = null;
            for (Map.Entry<String, ALRPData> entry : DataManager.getInstance().mRPDataMap.entrySet()) {
                if (TextUtils.equals(entry.getKey(), strTokenMd5) || TextUtils.equals(entry.getKey(), strToken)) {
                    rpTokenMd5 = entry.getKey();
                    rpData = entry.getValue();
                    break;
                }
            }
            updateInfo(mainTokenMd5, rpTokenMd5, mainData, rpData);
        }
    }

    private void updateInfo(String mainTokenMd5, String rpTokenMd5, ALMainData mainData, ALRPData rpData) {
        mCurrentMainTokenMd5 = mainTokenMd5;
        mCurrentRPTokenMd5 = rpTokenMd5;
        mCurrentMainData = mainData;
        mCurrentRPData = rpData;
        if (!TextUtils.isEmpty(mainTokenMd5) && mainData != null) {
            ll_Data.setVisibility(View.VISIBLE);
            ll_MainData.setVisibility(View.VISIBLE);
            etMainLimitCount.setText(String.valueOf(mainData.mMainLimitCount));

            String strInfo = String.format("key: %s\n\n" + "is: %s\n\n" + "map:\n\n",
                                            mainTokenMd5, mainData.mIsBlack);
            for (Map.Entry<String, String> entry : mainData.mMainMap.entrySet()) {
                String strPkg = String.format("androidId: %s pkg: %s\n", entry.getKey(), entry.getValue());
                strInfo += strPkg;
            }
            tvMainDataInfo.setText(strInfo);
        }

        if (!TextUtils.isEmpty(rpTokenMd5) && rpData != null) {
            ll_Data.setVisibility(View.VISIBLE);
            ll_rpData.setVisibility(View.VISIBLE);
            etRpLimitCount.setText(String.valueOf(rpData.mRPLimitCount));

            String strInfo = String.format("key: %s\n\n" + "is: %s\n\n" + "gpi:\n\n %s\n\n" + "order:\n %s\n\n" + "map:\n\n",
                    rpTokenMd5, rpData.mIsBlack, rpData.mRPGPI, rpData.mOrderId);
            for (Map.Entry<String, String> entry : rpData.mRPMap.entrySet()) {
                String strPkg = String.format("androidId: %s pkg: %s\n", entry.getKey(), entry.getValue());
                strInfo += strPkg;
            }
            tvRpDataInfo.setText(strInfo);
        }
    }

    private void onSaveMainData() {
        String value = etMainLimitCount.getText().toString();
        if (!TextUtils.isEmpty(mCurrentMainTokenMd5) && mCurrentMainData != null && !TextUtils.isEmpty(value)) {
            int limitCount = Integer.valueOf(value);
            DataManager.getInstance().trySaveMainData(mCurrentMainTokenMd5, limitCount);
            checkIsUpdateMainFinish();
        }
    }

    private void checkIsUpdateMainFinish() {
        rlWait.setVisibility(View.VISIBLE);
        if (DataManager.getInstance().isUpdateMainFinish()) { // 更新后，需要重新拉取数据
            DataManager.getInstance().fetchMainDataMap();
            mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsUpdateMainFinish(), 1000);
    }

    private void onSaveRpData() {
        String value = etRpLimitCount.getText().toString();
        if (!TextUtils.isEmpty(mCurrentRPTokenMd5) && mCurrentRPData != null && !TextUtils.isEmpty(value)) {
            int limitCount = Integer.valueOf(value);
            DataManager.getInstance().trySaveRPData(mCurrentRPTokenMd5, limitCount);
            checkIsUpdateRPFinish();
        }
    }

    private void checkIsUpdateRPFinish() {
        rlWait.setVisibility(View.VISIBLE);
        if (DataManager.getInstance().isUpdateRPFinish()) { // 更新后，需要重新拉取数据
            DataManager.getInstance().fetchRPDataMap();
            mHandler.postDelayed(() -> checkIsDataFinish(), 1000);
            return;
        }
        mHandler.postDelayed(() -> checkIsUpdateRPFinish(), 1000);
    }

    private void onDeleteMainData() {
        if (!TextUtils.isEmpty(mCurrentMainTokenMd5) && mCurrentMainData != null) {
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            builder.setCancelable(true);
            String strInfo = String.format("delete:" + mCurrentMainTokenMd5);
            builder.setTitle(strInfo);
            builder.addButton(getResources().getString(R.string.ok),
                    getResources().getColor(R.color.p_button_text_color),
                    getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        DataManager.getInstance().tryDeleteMainData(mCurrentMainTokenMd5);
                        checkIsUpdateMainFinish();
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

    private void onDeleteRpData() {
        if (!TextUtils.isEmpty(mCurrentRPTokenMd5) && mCurrentRPData != null) {
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            builder.setCancelable(true);
            String strInfo = String.format("delete:" + mCurrentRPTokenMd5);
            builder.setTitle(strInfo);
            builder.addButton(getResources().getString(R.string.ok),
                    getResources().getColor(R.color.p_button_text_color),
                    getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        DataManager.getInstance().tryDeleteRPData(mCurrentRPTokenMd5);
                        checkIsUpdateRPFinish();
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

    //----------------------------------------------------------------------------------------------
    private void saveNRData() {
        NoRecordData data = new NoRecordData();
        DataManager.getInstance().trySaveNRData(data);
//        NoRecordData32 data = new NoRecordData32();
//        DataManager.getInstance().trySaveNRData32(data);
    }

    private void queryNRData() {
        try {
            if (DataManager.getInstance().mNRDataMgr != null) {
                ValueEventListener postListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child: snapshot.getChildren()) {
                            String key = child.getKey();//5_2_2
                            String strJson = child.getValue(String.class);
                            NoRecordDataEmpty data1 = JSON.parseObject(strJson, NoRecordDataEmpty.class);
                            MLog.e(TAG, strJson);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                };
                DataManager.getInstance().mNRDataMgr.addListenerForSingleValueEvent(postListener);
            }
        } catch (Exception e) {
        }
    }
}
