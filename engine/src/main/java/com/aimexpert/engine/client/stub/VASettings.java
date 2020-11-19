package com.aimexpert.engine.client.stub;

import com.aimexpert.engine.client.AClient;

public class VASettings {
    public static final String BRAWL_STARS_PACKAGE_NAME = "com.supercell.brawlstars";     //荒野乱斗

    public static boolean ENABLE_ANTI_DEBUG = false;

    public static boolean ENABLE_FAKE_DEVICE_ID = false;

    public static boolean isBrawlStars() {
        return BRAWL_STARS_PACKAGE_NAME.equals(AClient.get().getCurrentPackage());
    }
}
