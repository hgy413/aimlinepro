package com.lj.aimlinepro.asafely.kernel.myinfo;

import androidx.annotation.Keep;

// BaseTaskEvent
@Keep
public class ASafeBaseTask extends ASafeBaseTime {
    public String sceneIdentity;

    public String getSceneIdentity() {
        return this.sceneIdentity;
    }

    public void setSceneIdentity(String str) {
        this.sceneIdentity = str;
    }
}
