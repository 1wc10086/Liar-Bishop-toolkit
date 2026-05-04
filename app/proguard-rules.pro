-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

-keepclassmembers class * extends androidx.compose.runtime.Composer {
    <methods>;
}
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
