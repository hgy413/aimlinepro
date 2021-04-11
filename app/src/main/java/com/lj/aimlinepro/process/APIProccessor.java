package com.lj.aimlinepro.process;

import android.graphics.Bitmap;

public abstract class APIProccessor {
    public APBBallInterface mBallInterface;

    public abstract void handleBitmap(Bitmap bitmap, int arg2);

    public void setBallInterface(APBBallInterface bInterface) {
        this.mBallInterface = bInterface;
    }
}
