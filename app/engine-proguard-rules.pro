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

-keep @interface com.aimexpert.engine.client.hook.annotations.** {*;}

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

-keep class com.aimexpert.engine.client.AClient{
    public Application getCurrentApplication();
}

-keep class com.aimexpert.engine.client.AEngine {
    public <methods>;
}

-keep @interface com.aimexpert.engine.helper.Keep {*;}
-keep @com.aimexpert.engine.helper.Keep class **{
    public <methods>;
}

-repackageclasses com.hj.aimassist

#-keepattributes SourceFile,LineNumberTable
