package android.content.pm;


public class DataLoaderParams { // 4.1.2
    private DataLoaderParamsParcel mData;

    public DataLoaderParams(DataLoaderParamsParcel data) {
        this.mData = data;
    }

    public final DataLoaderParamsParcel getData() {
        return this.mData;
    }
}
