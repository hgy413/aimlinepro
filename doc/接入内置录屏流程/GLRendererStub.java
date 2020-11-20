package com.magicdog.app.main.delegate.opengl;

import android.opengl.GLSurfaceView;

import com.lody.virtual.client.hook.base.MethodInvocationProxy;
import com.lody.virtual.client.hook.base.MethodInvocationStub;
import com.lody.virtual.client.hook.base.MethodProxy;
import com.magicdog.utils.ScreenShotUtils;
import com.xinlan.imageeditlibrary.LDPProtect;

import java.lang.reflect.Method;

public class GLRendererStub extends MethodInvocationProxy<MethodInvocationStub<GLSurfaceView.Renderer>> {
    private final GLSurfaceView mGLSurfaceView;

    public GLRendererStub(GLSurfaceView surfaceView) {
        super(new MethodInvocationStub<>(mirror.android.opengl.GLSurfaceView.mRenderer.get(surfaceView)));
        mGLSurfaceView = surfaceView;
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new MethodProxy() {
            @LDPProtect
            @Override
            public String getMethodName() {
                return "onDrawFrame";
            }

            @Override
            public boolean beforeCall(Object who, Method method, Object... args) {
                ScreenShotUtils.onBeforeDrawFrame();
                return super.beforeCall(who, method, args);
            }

            @Override
            public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
                ScreenShotUtils.onAfterDrawFrame();
                return super.afterCall(who, method, args, result);
            }
        });
    }

    @Override
    public void inject() {
        try {
            mirror.android.opengl.GLSurfaceView.mRenderer.set(mGLSurfaceView, getInvocationStub().getProxyInterface());
        } catch (Throwable ignore) {
            //
        }
    }

    @Override
    public boolean isEnvBad() {
        return false;
    }
}
