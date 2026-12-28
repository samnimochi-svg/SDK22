# Project specific ProGuard / R8 rules for SDK22
# Enables aggressive code shrinking, resource shrinking, and obfuscation.

# 1. Repackage & Flatten Internal Package Hierarchy
# Moves obfuscated internal classes into a single package 'o' to conceal project structure.
-repackageclasses 'o'
-allowaccessmodification

# 2. Hide Original Source File Names while keeping LineNumberTable for mapping.txt retrace
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# 3. Strip Debug / Info / Verbose / Warning Logs in Release Builds
# Prevents leaking internal logic, ports, and diagnostic strings via Logcat.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}

# 4. Native JNI Methods
# Prevent obfuscation of native methods called by Conscrypt and Spake2 JNI
-keepclasseswithmembernames class * {
    native <methods>;
}

# 5. Conscrypt Security Provider & JNI
-keep class org.conscrypt.** { *; }
-dontwarn org.conscrypt.**

# 6. ADB Client (libadb-android & Spake2 JNI)
-keep class io.github.muntashirakon.adb.** { *; }
-dontwarn io.github.muntashirakon.adb.**
-keep class io.github.muntashirakon.crypto.** { *; }
-dontwarn io.github.muntashirakon.crypto.**

# 7. Sun Security & Cert/Key Generation (android.sun.*)
# Used for local RSA keypair and self-signed certificate generation for ADB pairing
-keep class android.sun.** { *; }
-dontwarn android.sun.**

# 8. Keep ViewModel constructors instantiated via AndroidX reflection
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}

# 9. Standard Android Parcelable & Serializable Keep Rules
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

-keepnames class * implements java.io.Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
