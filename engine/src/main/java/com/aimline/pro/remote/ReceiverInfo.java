package com.aimline.pro.remote;

import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

/**
 *
 */
// 4.0.2
public class ReceiverInfo implements Parcelable {
    public ActivityInfo info;
    public List<IntentFilter> filters;

    public ReceiverInfo(ActivityInfo info, List<IntentFilter> filters) {
        this.info = info;
        this.filters = filters;
    }

    protected ReceiverInfo(Parcel in) {
        info = in.readParcelable(ActivityInfo.class.getClassLoader());
        filters = in.createTypedArrayList(IntentFilter.CREATOR);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(info, flags);
        dest.writeTypedList(filters);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ReceiverInfo> CREATOR = new Creator<ReceiverInfo>() {
        @Override
        public ReceiverInfo createFromParcel(Parcel in) {
            return new ReceiverInfo(in);
        }

        @Override
        public ReceiverInfo[] newArray(int size) {
            return new ReceiverInfo[size];
        }
    };
}
