package com.eballtool.aimexpert.permission;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Path;
import android.os.Handler;
import android.text.Html;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.utils.CustomUtils;

public class PermissionBottomAnimView extends FrameLayout {

    private View aimLayout;
    private View aimhand;
    private ImageView toggle;
    private ObjectAnimator objectAnimator;
    private ObjectAnimator objectAnimator1;
    private ObjectAnimator objectAnimator2;
    private ObjectAnimator objectAnimator3;
    private AnimatorSet animatorSet;
    private boolean isStop = false;

    public PermissionBottomAnimView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        View inflate = LayoutInflater.from(getContext()).inflate(R.layout.ae_view_permission_guide, null);
        aimLayout = inflate.findViewById(R.id.permission_anim_layout);
        aimhand = inflate.findViewById(R.id.permission_anim_hand);
        toggle = inflate.findViewById(R.id.toggle);
        TextView textView = inflate.findViewById(R.id.permission_anim_title);
        textView.setText(Html.fromHtml(context.obtainStyledAttributes(attrs, R.styleable.PermissionBottomAnimView).getString(0)));
        addView(inflate);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float f2 = (float) h;
        float f3 = 0.0f - (0.08f * f2);
        ObjectAnimator ofFloat = ObjectAnimator.ofFloat(this, "translationY", new float[]{f2, f3});
        Path path = new Path();
        path.moveTo(0.0f, 0.0f);
        path.cubicTo(0.02f, 0.0f, 0.0f, 0.99f, 1.0f, 1.0f);
        ofFloat.setInterpolator(new PathInterpolator(path));
        ObjectAnimator ofFloat2 = ObjectAnimator.ofFloat(this, "translationY", new float[]{f3, 0.0f});
        Path path2 = new Path();
        path2.moveTo(0.0f, 0.0f);
        path2.cubicTo(0.42f, 0.0f, 0.58f, 1.0f, 1.0f, 1.0f);
        ofFloat2.setInterpolator(new PathInterpolator(path2));
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playSequentially(new Animator[]{ofFloat, ofFloat2});
        animatorSet.start();
        animatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {

            }

            @Override
            public void onAnimationEnd(Animator animation) {
                start();
            }

            @Override
            public void onAnimationCancel(Animator animation) {

            }

            @Override
            public void onAnimationRepeat(Animator animation) {

            }
        });
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            if (isStop) {
                start();
                isStop = false;
            }
        } else if (visibility == INVISIBLE || visibility == GONE) {
            isStop = true;
            if (objectAnimator != null) {
                objectAnimator.cancel();
            }
            if (objectAnimator1 != null) {
                objectAnimator1.cancel();
            }
            if (objectAnimator2 != null) {
                objectAnimator2.cancel();
            }
            if (objectAnimator3 != null) {
                objectAnimator3.cancel();
            }
            if (animatorSet != null) {
                animatorSet.removeAllListeners();
                animatorSet.cancel();
            }
        }
    }

    public void start() {
        float v0 = (float)(-CustomUtils.dip2px(this.getContext(), 3f));
        Path path = new Path();
        path.moveTo(0f, 0f);
        path.cubicTo(0.42f, 0f, 0.58f, 1f, 1f, 1f);
        objectAnimator = ObjectAnimator.ofFloat(aimLayout, "translationX", new float[]{0f, v0, 0f, v0, 0f});
        objectAnimator.setDuration(850L);
        objectAnimator.setInterpolator(new PathInterpolator(path));
        objectAnimator1 = ObjectAnimator.ofFloat(aimLayout, "translationY", new float[]{0f, v0, 0f, v0, 0f});
        objectAnimator1.setDuration(850L);
        objectAnimator1.setInterpolator(new PathInterpolator(path));
        objectAnimator2 = ObjectAnimator.ofFloat(aimhand, "scaleX", new float[]{1f, 0.93f, 1f, 0.93f, 1f});
        objectAnimator2.setDuration(850L);
        objectAnimator2.setInterpolator(new PathInterpolator(path));
        objectAnimator3 = ObjectAnimator.ofFloat(aimhand, "scaleY", new float[]{1f, 0.93f, 1f, 0.93f, 1f});
        objectAnimator3.setDuration(850L);
        objectAnimator3.setInterpolator(new PathInterpolator(path));
        animatorSet = new AnimatorSet();
        animatorSet.playTogether(new Animator[]{objectAnimator, objectAnimator1, objectAnimator2, objectAnimator3});
        animatorSet.start();
        animatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {

            }

            @Override
            public void onAnimationEnd(Animator animation) {
                toggle.setImageResource(R.drawable.ae_toggle_on);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        toggle.setImageResource(R.drawable.ae_toggle_off);
                        animatorSet.setStartDelay(1200);
                        animatorSet.start();
                    }
                }, 5000);
            }

            @Override
            public void onAnimationCancel(Animator animation) {

            }

            @Override
            public void onAnimationRepeat(Animator animation) {

            }
        });
    }
}
