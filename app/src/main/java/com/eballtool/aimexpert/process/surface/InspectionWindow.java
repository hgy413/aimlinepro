package com.eballtool.aimexpert.process.surface;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.eballtool.aimexpert.process.InspectionWindowRender;

public class InspectionWindow extends SurfaceView implements SurfaceHolder.Callback {

    public InspectionWindowRender mInspectionWindowRender;
    public SurfaceHolder mSurfaceHolder;
    public int iRotation;
    public int size;

    public InspectionWindow(Context context) {
        super(context);
        mInspectionWindowRender = new InspectionWindowRender(context);
        size = 2;
        iRotation = -1;
        mSurfaceHolder = getHolder();
        mSurfaceHolder.addCallback(this);
        setZOrderOnTop(true);
        mSurfaceHolder.setFormat(PixelFormat.TRANSLUCENT);
    }

    public void drawRect() {
        Canvas canvas = mSurfaceHolder.lockCanvas();
        if (canvas != null) {
            this.getContext();
            mInspectionWindowRender.drawRect(canvas);
            mSurfaceHolder.unlockCanvasAndPost(canvas);
        }
    }

    public boolean drawRect(int rotation) {
        if (rotation != this.iRotation) {
            iRotation = rotation;
            drawRect();
            return true;
        }

        int v0 = InspectionWindowRender.size;
        if(this.size != InspectionWindowRender.size) {
            this.size = v0;
            Rect rect = mInspectionWindowRender.rect;
            rect.left = 0;
            rect.top = 0;
            rect.right = v0;
            rect.bottom = v0;
            this.drawRect();
            return true;
        }

        return false;
    }

    @Override
    protected void onAttachedToWindow() {
        try {
            super.onAttachedToWindow();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {

    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        drawRect();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {

    }


}
