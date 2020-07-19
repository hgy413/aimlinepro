package com.eballtool.aimexpert.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.utils.Contant;

public class VIPIntroView extends FrameLayout {
    private HighlightRippleButton mSubBtn;
    private TextView mPayDesc;
    private VIPCallback mListener;

    public interface VIPCallback {
        void onPayViClick();

        void onCloseClick();
    }

    public VIPIntroView(@NonNull Context context) {
        super(context);
        init();
    }

    public VIPIntroView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public void setListener(VIPCallback listener) {
        this.mListener = listener;
    }

    private void init() {
        View inflate = LayoutInflater.from(getContext()).inflate(R.layout.view_premium, null);
        addView(inflate);
        mPayDesc = findViewById(R.id.payment_description);
        mPayDesc.setText(RemoteConfig.getInstance().getString(Contant.premium_description));
        mSubBtn = inflate.findViewById(R.id.try_btn);
        mSubBtn.setText(RemoteConfig.getInstance().getString(Contant.premium_button_text));
        mSubBtn.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onPayViClick();
            }
        });
        inflate.findViewById(R.id.close).setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onCloseClick();
            }
        });
    }
}
