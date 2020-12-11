package com.hj.assistpro.norecord;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.view.View;

import com.hj.assistpro.utils.APCustomUtils;

public class LineView extends View {
    private Paint mLinePaint = new Paint();
    private float[] mLinePts;
    private boolean mIsClear = true;

    private Rect mRadiusRect;
    private int mRadius;
    public void clearLinePts() {
        mIsClear = true;
    }

    public void setLinePts(float[] linePts) {
        mIsClear = false;
        mLinePts = linePts;

        initRadius();
    }

    public void setLineWidth(int lineType) {
        switch (lineType) {
            case 0:
                mLinePaint.setStrokeWidth(1f);
                break;
            case 1:
                mLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density * 1.0f);
                break;
            default:
                mLinePaint.setStrokeWidth(getResources().getDisplayMetrics().density * 2.0f);
                break;
        }
    }

    private void initRadius() {
        if (mRadius == 0) {
            int widthPixels = APCustomUtils.getWidthPixels(getContext());
            int heighPixels = APCustomUtils.getHeightPixels(getContext());
            mRadiusRect = new Rect();
            mRadiusRect.top = Math.round(((float) heighPixels) * 0.237037f);
            mRadiusRect.bottom = Math.round(((float) heighPixels) * 0.912963f);
            int v1 = (mRadiusRect.bottom - mRadiusRect.top) * 2;
            mRadiusRect.right = widthPixels - (widthPixels - v1) / 2;
            mRadius = Math.round(((float) mRadiusRect.height()) * 0.03f);
        }
    }

    private void initPaint() {
        mLinePaint.setAntiAlias(true);
        mLinePaint.setColor(Color.parseColor("#ffd822"));
        mLinePaint.setStyle(Paint.Style.STROKE);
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
            if (mLinePts[12] !=0 && mLinePts[13] != 0) {
                canvas.drawCircle(mLinePts[12],mLinePts[13], mRadius, mLinePaint);
                mLinePts[6] = mLinePts[12];
                mLinePts[7] = mLinePts[13];
            }
            canvas.drawLines(mLinePts, mLinePaint);
        }
    }
}
