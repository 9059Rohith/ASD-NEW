# Keep Moshi generated adapters
-keep class com.team96.speakeasy.data.** { *; }
-keepclassmembers class kotlin.Metadata { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**

# Compose UI 1.6 exposes this bridge reflectively to lifecycle-compose 2.8.
-keep class androidx.compose.ui.platform.AndroidCompositionLocals_androidKt { *; }
-keep class androidx.lifecycle.compose.LocalLifecycleOwnerKt { *; }
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,Signature,InnerClasses,EnclosingMethod
