package com.hj.assistpro.process.ui;

import android.content.Context;
import android.graphics.PixelFormat;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.gy.aimassist.R;
import com.hj.assistpro.utils.APCustomUtils;
import com.hj.assistpro.utils.APWindowManagerUtils;
import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APMMKVUtils;

public class APBallIntroView extends APBaseFloatingView {

    public BallIntroViewListener mListener;
    private int mHeiPixels;

    public interface BallIntroViewListener {
        void ballBubbleClose();
        void ballBubbleClick();
    }

    public APBallIntroView(@NonNull Context context) {
        super(context);
        View inflate = FrameLayout.inflate(context, R.layout.aa_view_floating_ball_intro, this);
        mHeiPixels = APCustomUtils.getHeightPixels(getContext());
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
        mLayoutParams.x = APCustomUtils.getWidthPixels(context) - APCustomUtils.dip2px(context, 186f);
        mLayoutParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        mLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        // no limit适用于超出屏幕的情况，若添加此flag需要增加边界检测逻辑
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        mLayoutParams.type = APWindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 0x800033;
    }

    @Override
    public void showOrHideView() {
        String saveLocation = APMMKVUtils.getString(APContant.saved_location, "");
        Context context = getContext();
        if (!TextUtils.isEmpty(saveLocation) && saveLocation.contains("_")) {
            mLayoutParams.y = ((int)(Float.parseFloat(saveLocation.split("_")[1]) * ((float) mHeiPixels) - ((float) APCustomUtils.dip2px(context, 66f))));
        } else {
            mLayoutParams.y = (mHeiPixels * 2 / 3) - APCustomUtils.dip2px(context, 66f);
        }
        super.showOrHideView();
    }
}
