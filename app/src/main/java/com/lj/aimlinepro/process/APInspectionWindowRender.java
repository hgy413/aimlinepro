package com.lj.aimlinepro.process;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;

public class APInspectionWindowRender {
    public static int iColor = Color.parseColor("#ffff00ff");
    public static int size = 2;

    public Rect rect;
    public Paint paint;

    public APInspectionWindowRender(Context context) {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(iColor);
        rect = new Rect();
        rect.left = rect.top = 0;
        rect.right = rect.bottom = size;
    }

    public void drawRect(Canvas canvas) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        canvas.drawRect(rect, paint);
    }
}
