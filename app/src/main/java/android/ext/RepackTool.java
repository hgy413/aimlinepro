package android.ext;

import java.util.ArrayList;

public class RepackTool {
    public static void start(IRepackListener listener) {
        repack(listener);
    }

    static void repack(IRepackListener listener) {
        new Thread() {
            RepackSigner repackSigner = new RepackSigner(listener);
        }.start();
    }
}
