package com.eballtool.aimexpert.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.eballtool.aimexpert.R;

public class HighlightRippleButton extends AppCompatButton {
    public float fRadius;
    public Drawable bgDrawable;

    public HighlightRippleButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        TypedArray array  = context.obtainStyledAttributes(attrs, R.styleable.HighlightRippleButton);
        bgDrawable = array.getDrawable(R.styleable.HighlightRippleButton_ripple_background);
        fRadius = array.getDimension(R.styleable.HighlightRippleButton_ripple_corner_radius, 0.0f);
        if (null != bgDrawable) {
            RippleDrawable rippleDrawable = (RippleDrawable) context.getDrawable(R.drawable.ae_ripple);
            rippleDrawable.setDrawableByLayerId(R.id.app_drawable, bgDrawable);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(this.fRadius);
            gradientDrawable.setColor(ContextCompat.getColor(context, R.color.colorPrimary));
            rippleDrawable.setDrawableByLayerId(16908334, gradientDrawable);
            setBackground(rippleDrawable);
        }
    }
}
