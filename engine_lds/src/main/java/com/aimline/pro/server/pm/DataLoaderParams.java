package com.aimline.pro.server.pm;

import android.content.pm.DataLoaderParamsParcel;

public class DataLoaderParams { // 4.0.2
    private DataLoaderParamsParcel mData;

    public DataLoaderParams(DataLoaderParamsParcel data) {
        this.mData = data;
    }

    public final DataLoaderParamsParcel getData() {
        return this.mData;
    }
}
