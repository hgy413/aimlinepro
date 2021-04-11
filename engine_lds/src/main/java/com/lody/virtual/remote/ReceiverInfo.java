package com.lody.virtual.remote;

import android.content.ComponentName;
import android.content.IntentFilter;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

/**
 *
 */
// lds
public class ReceiverInfo implements Parcelable {
    public ComponentName componentName;
    public IntentFilter[] filters;
    public String name;

    public ReceiverInfo(ComponentName componentName, IntentFilter[] filters, String name) {
        this.componentName = componentName;
        this.filters = filters;
        this.name = name;
    }

    protected ReceiverInfo(Parcel in) {
        componentName = in.readParcelable(ComponentName.class.getClassLoader());
        filters = in.createTypedArray(IntentFilter.CREATOR);
        name = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(componentName, flags);
        dest.writeTypedArray(filters, flags);
        dest.writeString(name);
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
