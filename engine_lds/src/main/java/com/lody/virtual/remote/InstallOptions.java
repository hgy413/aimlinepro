package com.lody.virtual.remote;

// todo ludashi modify
public class InstallOptions {
    /**
     * 如果app已经存在，不管版本是否变化，直接中断安装
     */
    public static final int TERMINATE_IF_EXIST = 0x02;

    /**
     * 如果app已经存在，不管版本是否变化，直接覆盖安装
     */
    public static final int FORCE_UPDATE = 0x04;

    /**
     * 如果app已经存在，比较新的安装包和旧的安装包的versionCode，
     * 仅当 新的 > 旧的 时才覆盖安装
     */
    public static final int COMPARE_VERSION = 0x08;    // todo ludashi add

    /**
     * 如果app已经存在，不管版本是否变化，不再继续安装
     * 的区别是本策略的最终返回结果将是安装成功
     */
    public static final int IGNORE_NEW_VERSION = 0x10;    // todo ludashi add


    /**
     * 通俗的解释：
     * [True]: 以双开的形式安装系统已有的app，版本也随系统的变化而变化
     * [False]: 将apk拷贝到本地私有目录，达到与外部隔离、独立运行的目的
     */
    public static final int USE_SOURCE_LOCATIONAPK = 0x20;   // todo ludashi add
}
