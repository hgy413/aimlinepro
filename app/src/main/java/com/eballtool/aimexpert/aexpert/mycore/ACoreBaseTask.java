package com.eballtool.aimexpert.aexpert.mycore;

import androidx.annotation.Keep;

// BaseTaskEvent
@Keep
public class ACoreBaseTask extends ACoreBaseTime {
    public String sceneIdentity;

    public String getSceneIdentity() {
        return this.sceneIdentity;
    }

    public void setSceneIdentity(String str) {
        this.sceneIdentity = str;
    }
}
