package android.content.pm;

import android.os.Parcel;
import android.os.Parcelable;

// 4.0.2
public class DataLoaderParamsParcel implements Parcelable {
    protected DataLoaderParamsParcel(Parcel in) {
    }

    public static final Creator<DataLoaderParamsParcel> CREATOR = new Creator<DataLoaderParamsParcel>() {
        @Override
        public DataLoaderParamsParcel createFromParcel(Parcel in) {
            return new DataLoaderParamsParcel(in);
        }

        @Override
        public DataLoaderParamsParcel[] newArray(int size) {
            return new DataLoaderParamsParcel[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
    }
}
