-dontshrink
-keepattributes *Annotation*,InnerClasses
-keepattributes Signature,EnclosingMethod
-keepclassmembers class * implements java.io.Serializable {*;}

-dontwarn android.**
-dontwarn com.android.**
-dontwarn mirror.**

-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.ContentProvider

# Parcelable
-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

-keepclassmembers class * extends android.os.Binder{
    public <methods>;
}

-keep @interface com.aimline.pro.client.hook.annotations.** {*;}

-keepclasseswithmembernames class * {
    native <methods>;
}
# android
-keep class android.**{
    *;
}
-keep @interface mirror.** {*;}
-keepclassmembers class mirror.**{
   public *;
}

-keep class com.aimline.pro.client.PClient{
    public Application getCurrentApplication();
}

-keep class com.aimline.pro.client.ProNEngine {
    public <methods>;
}

-keep @interface com.aimline.pro.helper.Keep {*;}
-keep @com.aimline.pro.helper.Keep class **{
    public <methods>;
}

-keep class com.swift.sandhook.** {*;}
-keep class de.robv.android.xposed.** {*;}

#-repackageclasses com.lj.aimline

#-keepattributes SourceFile,LineNumberTable
