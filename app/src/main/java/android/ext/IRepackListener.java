package android.ext;

public interface IRepackListener {
    void OnProcess(int iProcess);
    void onSucessed();
    void onFailed(String err, Throwable exception);
}
