// Headless synthetic executable only. The real application must provide its
// actual NativeActivity or JNI integration, never this shim.
#if !defined(__ANDROID__)
#error Android probe glue must only be built for Android
#endif
struct android_app;
extern "C" android_app* GetAndroidApp(void) { return nullptr; }
