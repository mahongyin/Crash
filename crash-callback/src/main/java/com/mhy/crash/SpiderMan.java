package com.mhy.crash;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mhy.crash.utils.SpiderManUtils;

@SuppressLint("StaticFieldLeak")
public class SpiderMan implements Thread.UncaughtExceptionHandler {

    private static Context mContext;

    private static OnCrashListener mOnCrashListener;
// 已存在的异常处理器
//    private static Thread.UncaughtExceptionHandler mOldHandler;

    private SpiderMan() {
        Looper looper;
        looper = Looper.myLooper();
        if (looper == null) {
            looper = mContext.getMainLooper();
        }
        if (looper == null) {
            looper = Looper.getMainLooper();
        }
        //捕获1
        new Handler(looper).post(() -> {
            while (true) { // Looper.loop()内部是一个死循环，出现异常时才会退出，所以这里使用while(true)。
                try {
                    Looper.loop();
                } catch (Throwable e) {
                    //回调异常
                    uncaughtException(Thread.currentThread(), e);
                }
            }
        });
// 完全抛弃系统默认的处理
//        if (Thread.getDefaultUncaughtExceptionHandler() != null && Thread.getDefaultUncaughtExceptionHandler() != this) {
//            mOldHandler = Thread.getDefaultUncaughtExceptionHandler();
//        }
        //捕获2
        Thread.setDefaultUncaughtExceptionHandler(this);
    }

    protected static void init(Context context) {
        mContext = context;
        new SpiderMan();
    }

    /**
     * 系统默认的处理
     */
//    private void transmitException(Thread t, Throwable ex) {
//        if (mOldHandler == null) return;
//        if (mOldHandler == this) return;
//        mOldHandler.uncaughtException(t, ex);
//    }

    /**
     * 异常回call这里
     */
    @Override
    public void uncaughtException(Thread t, Throwable ex) {
        Log.e("Crash", "捕获线程: " + t.getName());
        //transmitException(t, ex);
        callbackCrash(t, ex);
    }

    private  void callbackCrash(Thread t, Throwable ex) {
        if (mOnCrashListener != null) {
            mOnCrashListener.onCrash(t, ex);
        }
        //结束进程之前可以把你程序的注销或者退出代码放在这段代码之前
        if (allowKillApp(mContext)) {
            //杀掉App进程
            SpiderManUtils.killApp();
        }
    }

    /**
     * 让当前线程恢复运行  没效果 反而异常
     */
    private  void keepLive() {
        try {
            //fix No Looper; Looper.prepare() wasn't called on this thread.
            if (Looper.myLooper() == null) {
                Looper.prepare();
            }
            Looper.loop(); //异常
        } catch (Exception e) {
            //崩吧
            //uncaughtException(Thread.currentThread(), e);
//            SpiderManUtils.killApp();
        }
    }

    public static Context getContext() {
        if (mContext == null) {
            throw new NullPointerException("Please call init method in Application onCreate");
        }
        return mContext;
    }

    public static void setOnCrashListener(OnCrashListener listener) {
        mOnCrashListener = listener;
    }

    /**
     * 将异常信息抛出给外部
     */
    public interface OnCrashListener {
        void onCrash(Thread t, Throwable ex);
    }

    private static boolean allowKillApp(Context mContext) {
        boolean allow = false;
        try {
            ApplicationInfo appInfo = mContext.getPackageManager()
                    .getApplicationInfo(mContext.getPackageName(), PackageManager.GET_META_DATA);
            allow = appInfo.metaData.getBoolean("crash_kill");
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return allow;
    }

}