package android.net;

import android.os.Parcel;
import android.os.Parcelable;

public class ScoredNetwork implements Parcelable { // 4.1.2

    protected ScoredNetwork(Parcel in) {
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ScoredNetwork> CREATOR = new Creator<ScoredNetwork>() {
        @Override
        public ScoredNetwork createFromParcel(Parcel in) {
            return new ScoredNetwork(in);
        }

        @Override
        public ScoredNetwork[] newArray(int size) {
            return new ScoredNetwork[size];
        }
    };
}
