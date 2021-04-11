package com.lj.aimlinepro.cmd;

import android.util.Log;
import android.util.SparseArray;

public class CmdManager {
    private static final String TAG = "CmdManager";
    private static SparseArray<CmdInvoker> sCommanderMap = new SparseArray<>();

    public synchronized static CmdInvoker getCommander(int cmdId) {
        return sCommanderMap.get(cmdId);
    }

    public synchronized static void putCommander(int cmdId, CmdInvoker commander) {
        sCommanderMap.put(cmdId, commander);
    }

    public synchronized static void removeCommander(int cmdId) {
        sCommanderMap.remove(cmdId);
    }

    public synchronized static boolean hasCommand(int cmd) {
        try {
            CmdInvoker commander = sCommanderMap.get(cmd);
            return commander != null;
        } catch (Throwable e) {
            return false;
        }
    }

    public static <T> T invokeCommand(T defaultValue, int cmd, Object... args) {
        T ret = defaultValue;
        CmdInvoker commander = getCommander(cmd);
        if (commander != null) {
            try {
                ret = (T) commander.invoke(args);
            } catch (Throwable e) {
                Log.e(TAG, "", e);
                ret = defaultValue;
            }
        } else {
            if (sDEBUG) {
                Log.e(TAG, "invokeCommand Can not found CMD: 0x" + Integer.toHexString(cmd));
            }
        }
        return ret;
    }

    private static boolean sDEBUG = false;

    public static boolean isDebug() {
        return sDEBUG;
    }

    public static void setDebug(boolean debug) {
        sDEBUG = debug;
    }
}
