package android.ext;

public interface IRpListener {
    void onProgress(int iProcess);
    void onSucessed();
    void onFailed(String err, Throwable exception);
}
