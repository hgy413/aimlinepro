package com.aimassist.ae.norecord;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.view.View;

public class LineView extends View {

    private Paint mPaint = new Paint();
    private float[] mLinePts;
    private boolean mIsClear = true;

    public void clearLinePts() {
        mIsClear = true;
    }

    public void setLinePts(float[] linePts) {
        mIsClear = false;
        mLinePts = linePts;
    }

    private void initPaint() {
        mPaint.setColor(Color.WHITE);
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setStrokeWidth(6f);
    }

    public LineView(Context context) {
        super(context);
        initPaint();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);

        if (!mIsClear) {
            canvas.drawLines(mLinePts, mPaint);
        }
    }
}
