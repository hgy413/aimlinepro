package com.lj.aimlinelz.activity;

import android.app.Dialog;
import android.content.Context;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.lj.aimlinelz.R;


public class FastModeDialog extends Dialog {
    private TextView mTvTitle;
    private TextView mTvDesc;
    private Button mBtnCancel;
    private Button mBtnEnable;

    public FastModeDialog(@NonNull Context context) {
        super(context);
        Window window = getWindow();
        if (window != null) {
            window.requestFeature(1);
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setFlags(8, 8);
        }
        setCanceledOnTouchOutside(false);
        setCancelable(false);
        setContentView(R.layout.dialog_speed_mode);
        this.mTvTitle = findViewById(R.id.tv_title);
        this.mTvDesc = findViewById(R.id.tv_desc);
        this.mBtnCancel = findViewById(R.id.btn_cancel);
        this.mBtnEnable = findViewById(R.id.btn_enable);
        this.mTvDesc.setMovementMethod(LinkMovementMethod.getInstance());
    }

    public void setShowText(boolean isDisable, String strText) {
        if (isDisable) {
            this.mTvTitle.setText(getContext().getResources().getString(R.string.speed_mode_dialog_title_close));
            this.mTvDesc.setText(String.format(getContext().getResources().getString(R.string.speed_mode_dialog_desc_disable), strText));
            this.mBtnCancel.setText(getContext().getResources().getString(R.string.later));
            this.mBtnEnable.setText(getContext().getResources().getString(R.string.disable));
            return;
        }
        this.mTvTitle.setText(getContext().getResources().getString(R.string.speed_mode_dialog_title_enable));
        this.mTvDesc.setText(getContext().getResources().getString(R.string.speed_mode_dialog_desc_enable));
        this.mBtnCancel.setText(getContext().getResources().getString(R.string.cancel));
        this.mBtnEnable.setText(getContext().getResources().getString(R.string.enable));
    }

    public void setOkListener(View.OnClickListener onClickListener) {
        this.mBtnEnable.setOnClickListener(onClickListener);
    }

    public void setCancelListener(View.OnClickListener onClickListener) {
        this.mBtnCancel.setOnClickListener(onClickListener);
    }
}
