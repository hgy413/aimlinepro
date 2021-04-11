package com.lj.aimlinepro.data;

import androidx.annotation.Keep;

import com.google.firebase.database.IgnoreExtraProperties;

import java.util.HashMap;
import java.util.Map;

@Keep
@IgnoreExtraProperties
public class APRPData {
    public String mTimeOut = "2020-01-01-00:00:00";
    public String mOrderId = "";
    public Map<String, String> mMap = new HashMap<>();
}
