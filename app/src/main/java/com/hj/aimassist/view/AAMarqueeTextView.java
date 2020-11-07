package com.hj.aimassist.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

public class AAMarqueeTextView extends AppCompatTextView {

    public AAMarqueeTextView(Context context) {
        super(context);
    }

    public AAMarqueeTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public AAMarqueeTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public boolean isFocused() {
        return true;
    }
}
