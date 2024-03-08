package com.mhy.crash;

import android.content.Context;

public class SpiderMan {
    private static SpiderMan sInstance;
    public static final String TAG = "SpiderMan";

    private SpiderMan(Context context) {
    }

    public static SpiderMan initCrash(Context context) {
        if (sInstance == null) {
            synchronized (SpiderMan.class){
                if (sInstance == null){
                    sInstance= new SpiderMan(context);
                }
            }
        }
        return sInstance;
    }

    public void setTheme(int themeId) {

    }

    public void show(Throwable e) {

    }

    public void setOnCrashListener(OnCrashListener listener) {

    }

    public interface OnCrashListener {
        void onCrash(Thread t, Throwable ex);
    }
}