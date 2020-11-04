package android.ext;

public class RepackSigner {
    private boolean canceled = false;
    String inputApkPath;
    String outputApkPath;
    String newPackageName;
    String newLabel;

    public RepackSigner(IRepackListener listener) {
        inputApkPath = RepackHelper.getInputApkPath();
        outputApkPath = RepackHelper.getOutputApkPath();
    }

    public void run() {

    }
}
