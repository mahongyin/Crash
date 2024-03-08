package com.babyte.breakpad.callback;


import com.babyte.breakpad.data.CrashInfo;

public interface NativeCrashInfoCallback{
    void onCrashInfo(CrashInfo info);
}