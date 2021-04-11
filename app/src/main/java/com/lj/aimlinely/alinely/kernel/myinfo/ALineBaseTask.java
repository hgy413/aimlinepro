package com.lj.aimlinely.alinely.kernel.myinfo;

import androidx.annotation.Keep;

// BaseTaskEvent
@Keep
public class ALineBaseTask extends ALineBaseTime {
    public String sceneIdentity;

    public String getSceneIdentity() {
        return this.sceneIdentity;
    }

    public void setSceneIdentity(String str) {
        this.sceneIdentity = str;
    }
}
