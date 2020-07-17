package com.eballtool.aimexpert.process;

import android.graphics.Bitmap;

public abstract class IProccessor {
    public BBallInterface mBallInterface;

    public abstract void handleBitmap(Bitmap bitmap, int arg2);

    public void setBallInterface(BBallInterface bInterface) {
        this.mBallInterface = bInterface;
    }
}
