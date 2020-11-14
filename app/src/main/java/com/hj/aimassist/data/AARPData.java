package com.hj.aimassist.data;

import androidx.annotation.Keep;

import com.google.firebase.database.IgnoreExtraProperties;

import java.util.HashMap;
import java.util.Map;

@Keep
@IgnoreExtraProperties
public class AARPData {
    public String mVipToken;
    public Map<String, String> mMap = new HashMap<>();

    @Override
    public String toString() {
        return "AARPData{" +
                "mVipToken='" + mVipToken + '\'' +
                ", mMap=" + mMap +
                '}';
    }
}
