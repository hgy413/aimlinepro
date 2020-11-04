package android.ext;

public interface IRepackListener {
    void onProgress(int iProcess);
    void onSucessed();
    void onFailed(String err, Throwable exception);
}
