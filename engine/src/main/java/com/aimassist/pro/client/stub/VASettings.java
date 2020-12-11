package com.aimassist.pro.client.stub;

import com.aimassist.pro.client.AAProcess;

public class VASettings {
    public static final String BRAWL_STARS_PACKAGE_NAME = "com.supercell.brawlstars";     //荒野乱斗

    public static boolean ENABLE_ANTI_DEBUG = false;

    public static boolean ENABLE_FAKE_DEVICE_ID = false;

    public static boolean isBrawlStars() {
        return BRAWL_STARS_PACKAGE_NAME.equals(AAProcess.get().getCurrentPackage());
    }
}
