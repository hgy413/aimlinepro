package mirror.android.opengl;

import mirror.RefClass;
import mirror.RefObject;

public class GLSurfaceView {
    public static Class<?> TYPE = RefClass.load(GLSurfaceView.class, "android.opengl.GLSurfaceView");
    public static RefObject<android.opengl.GLSurfaceView.Renderer> mRenderer;
}
