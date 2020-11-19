package com.aimexpert.engine.client.hook.proxies.input;

import android.view.inputmethod.EditorInfo;

import com.aimexpert.engine.client.hook.base.MethodProxy;
import com.aimexpert.engine.helper.utils.ArrayUtils;

import java.lang.reflect.Method;

/**
 *
 */

class MethodProxies {

    static class StartInput extends StartInputOrWindowGainedFocus {

        @Override
        public String getMethodName() {
            return "startInput";
        }
    }

    static class WindowGainedFocus extends StartInputOrWindowGainedFocus {

        @Override
        public String getMethodName() {
            return "windowGainedFocus";
        }


    }

    static class StartInputOrWindowGainedFocus extends MethodProxy {


        @Override
        public String getMethodName() {
            return "startInputOrWindowGainedFocus";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int editorInfoIndex = ArrayUtils.indexOfFirst(args, EditorInfo.class);
            if (editorInfoIndex != -1) {
                EditorInfo attribute = (EditorInfo) args[editorInfoIndex];
                attribute.packageName = getHostPkg();
            }
            return method.invoke(who, args);
        }
    }
}
