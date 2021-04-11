package com.lody.virtual.client.core;

import android.os.Bundle;

public interface V32BitHelperCallback { // my

    V32BitHelperCallback EMPTY = new EmptyDelegate();

    class EmptyDelegate implements V32BitHelperCallback {

        @Override
        public Bundle invokeFromAnyWhere(Bundle param) {
            return null;
        }
    }

    Bundle invokeFromAnyWhere(Bundle param);
}
