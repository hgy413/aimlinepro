package com.lj.aimlinepro.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.lj.aimlinepro.R;

public class APHighlightRippleButton extends AppCompatButton {
    public float fRadius;
    public Drawable bgDrawable;

    public APHighlightRippleButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        TypedArray array  = context.obtainStyledAttributes(attrs, R.styleable.APHighlightRippleButton);
        bgDrawable = array.getDrawable(R.styleable.APHighlightRippleButton_ripple_background);
        fRadius = array.getDimension(R.styleable.APHighlightRippleButton_ripple_corner_radius, 0.0f);
        if (null != bgDrawable) {
            RippleDrawable rippleDrawable = (RippleDrawable) context.getDrawable(R.drawable.aa_ripple);
            rippleDrawable.setDrawableByLayerId(R.id.app_drawable, bgDrawable);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(this.fRadius);
            gradientDrawable.setColor(ContextCompat.getColor(context, R.color.colorPrimary));
            rippleDrawable.setDrawableByLayerId(16908334, gradientDrawable);
            setBackground(rippleDrawable);
        }
    }
}
