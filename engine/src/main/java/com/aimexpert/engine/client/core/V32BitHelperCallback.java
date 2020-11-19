package com.aimexpert.engine.client.core;

import android.os.Bundle;

public interface V32BitHelperCallback {

    V32BitHelperCallback EMPTY = new EmptyDelegate();

    class EmptyDelegate implements V32BitHelperCallback {

        @Override
        public Bundle invokeFromAnyWhere(Bundle param) {
            return null;
        }
    }

    Bundle invokeFromAnyWhere(Bundle param);
}
