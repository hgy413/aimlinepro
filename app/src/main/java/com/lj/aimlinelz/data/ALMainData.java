package com.lj.aimlinelz.data;

import androidx.annotation.Keep;

import com.google.firebase.database.IgnoreExtraProperties;

import java.util.HashMap;
import java.util.Map;

@Keep
@IgnoreExtraProperties
public class ALMainData {
    public boolean mIsBlack = false; // 是否拉黑用户
    public int mMainLimitCount = 4; // 初始限制4个主包
    public Map<String, String> mMainMap = new HashMap<>();// 用于保存主包的个数
}
