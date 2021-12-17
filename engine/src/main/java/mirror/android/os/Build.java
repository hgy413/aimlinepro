package mirror.android.os;


import mirror.RefClass;

public class Build {
    public static Class<?> TYPE = RefClass.load(Build.class, android.os.Build.class);
}