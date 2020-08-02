package com.eballtool.aimexpert.process.ui;

import android.content.Context;
import android.graphics.PixelFormat;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.utils.WindowManagerUtils;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.MMKVUtils;

public class BallIntroView  extends BaseFloatingView {

    public BallIntroViewListener mListener;
    private int mHeiPixels;

    public interface BallIntroViewListener {
        void ballBubbleClose();
        void ballBubbleClick();
    }

    public BallIntroView(@NonNull Context context) {
        super(context);
        View inflate = FrameLayout.inflate(context, R.layout.ae_view_floating_ball_intro, this);
        mHeiPixels = CustomUtils.getHeightPixels(getContext());
        inflate.findViewById(R.id.close).setOnClickListener(v -> {
            removeView();
            if (mListener != null) {
                mListener.ballBubbleClose();
            }
        });

        inflate.setOnClickListener(v -> {
            removeView();
            if (mListener != null) {
                mListener.ballBubbleClick();
            }
        });
    }

    public void setBallIntroListener(BallIntroViewListener lister) {
        mListener = lister;
    }

    @Override
    public void initLayoutParams() {
        Context context = getContext();
        mLayoutParams = new WindowManager.LayoutParams();
        mLayoutParams.x = CustomUtils.getWidthPixels(context) - CustomUtils.dip2px(context, 186f);
        mLayoutParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        // no limit适用于超出屏幕的情况，若添加此flag需要增加边界检测逻辑
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        mLayoutParams.type = WindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 0x800033;
    }

    @Override
    public void showOrHideView() {
        String saveLocation = MMKVUtils.getString(Contant.saved_location, "");
        Context context = getContext();
        if (!TextUtils.isEmpty(saveLocation) && saveLocation.contains("_")) {
            mLayoutParams.y = ((int)(Float.parseFloat(saveLocation.split("_")[1]) * ((float) mHeiPixels) - ((float) CustomUtils.dip2px(context, 66f))));
        } else {
            mLayoutParams.y = (mHeiPixels * 2 / 3) - CustomUtils.dip2px(context, 66f);
        }
        super.showOrHideView();
    }
}
