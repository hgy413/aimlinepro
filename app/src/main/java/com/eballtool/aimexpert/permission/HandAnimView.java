package com.eballtool.aimexpert.permission;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.utils.CustomUtils;

public class HandAnimView extends FrameLayout {

    public ObjectAnimator objectAnimator;
    public ObjectAnimator objectAnimator1;
    public AnimatorSet animatorSet;
    public boolean isStop = false;
    public View view;

    public HandAnimView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        isStop = false;
        context.obtainStyledAttributes(attrs, R.styleable.HandAnimView);
        View inflate = LayoutInflater.from(getContext()).inflate(R.layout.ae_view_permission_hand, null);
        this.view = inflate.findViewById(R.id.permission_anim_hand);
        addView(inflate);
    }

    public void start() {
        CustomUtils.dip2px(this.getContext(), 3f);
        Path path = new Path();
        path.moveTo(0f, 0f);
        path.cubicTo(0.42f, 0f, 0.58f, 1f, 1f, 1f);
        this.objectAnimator = ObjectAnimator.ofFloat(this.view, "scaleX", new float[]{1f, 0.93f, 1f, 0.93f, 1f});
        this.objectAnimator.setDuration(850L);
        this.objectAnimator.setInterpolator(new PathInterpolator(path));
        this.objectAnimator1 = ObjectAnimator.ofFloat(this.view, "scaleY", new float[]{1f, 0.93f, 1f, 0.93f, 1f});
        this.objectAnimator1.setDuration(850L);
        this.objectAnimator1.setInterpolator(new PathInterpolator(path));
        this.animatorSet = new AnimatorSet();
        this.animatorSet.playTogether(new Animator[]{this.objectAnimator, this.objectAnimator1});
        this.animatorSet.start();
        this.animatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {

            }

            @Override
            public void onAnimationEnd(Animator animation) {
                animatorSet.setStartDelay(1200);
                animatorSet.start();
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
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        start();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            if (isStop) {
                start();
                isStop = false;
                return;
            }
        } else if (visibility == INVISIBLE || visibility == GONE) {
            isStop = true;
            if (objectAnimator != null) {
                objectAnimator.cancel();
            }

            if (objectAnimator1 != null) {
                objectAnimator1.cancel();
            }

            if (animatorSet != null) {
                animatorSet.removeAllListeners();
                this.animatorSet.cancel();
            }
        }
    }
}
