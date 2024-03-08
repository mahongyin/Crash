package com.babyte.breakpad.callback;

import androidx.annotation.Keep;

@Keep
public interface NativeCrashCallback {
    void onCrash(String miniDumpPath,
            String crashInfo,
            String nativeThreadTrack,
            String crashThreadName);
}