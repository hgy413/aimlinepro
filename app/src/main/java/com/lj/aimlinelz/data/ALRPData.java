package com.lj.aimlinelz.data;

import androidx.annotation.Keep;

import com.google.firebase.database.IgnoreExtraProperties;

import java.util.HashMap;
import java.util.Map;

@Keep
@IgnoreExtraProperties
public class ALRPData {
    public boolean mIsBlack = false; // 是否拉黑用户
    public int mRPLimitCount = 2; // 初始限制两个随机包
    public String mRPGPI = ""; // 用于google API后台查数据
    public String mOrderId = "";
    public Map<String, String> mRPMap = new HashMap<>();// 用于保存随机包的个数
}
