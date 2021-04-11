package com.lj.aimlinepro.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

public class APMarqueeTextView extends AppCompatTextView {

    public APMarqueeTextView(Context context) {
        super(context);
    }

    public APMarqueeTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public APMarqueeTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public boolean isFocused() {
        return true;
    }
}
