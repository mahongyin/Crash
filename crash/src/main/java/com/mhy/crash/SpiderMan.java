package com.mhy.crash;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.StyleRes;

import com.babyte.breakpad.BaByteBreakpad;
import com.babyte.breakpad.callback.NativeCrashInfoCallback;
import com.babyte.breakpad.data.CrashInfo;
import com.mhy.crash.utils.CrashModel;
import com.mhy.crash.utils.SpiderManUtils;
import com.simple.spiderman.R;

@SuppressLint("StaticFieldLeak")
public class SpiderMan implements Thread.UncaughtExceptionHandler {

    public static final String TAG = "SpiderMan";

    private static Context mContext;

    private static int mThemeId = R.style.SpiderManTheme_Dark;

    private static OnCrashListener mOnCrashListener;

    private SpiderMan() {
        //捕获1
        Thread.setDefaultUncaughtExceptionHandler(this);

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
                    //处理自己的逻辑  主线程
                    uncaughtException(Thread.currentThread(), e);
                }
            }
        });

    }

    protected static void init(Context context) {
        mContext = context;
        // 加上native崩溃
        initNativeCrash();
        new SpiderMan();
    }

    /**
     * native不理想的话 后续去掉这里吧
     */
    private static void initNativeCrash() {
        //发生native异常时:回调异常信息
        BaByteBreakpad.getInstance().initBreakpad(new NativeCrashInfoCallback() {
            @Override
            public void onCrashInfo(CrashInfo info) {
                String path = info.getPath() != null ? info.getPath() : "dump minidump file failed";
                String nativeInfo = info.getNativeInfo();
                String nativeThreadTrack = info.getNativeThreadTrack();
                String jvmThreadTrack = info.getJvmThreadTrack();

                Throwable e = new Throwable(nativeInfo);
                //格式化
                CrashModel model = new CrashModel();
                model.setEx(e);
                model.setTime(System.currentTimeMillis());
                model.setExceptionMsg(e.getMessage());
                model.setLineNumber(0);
                model.setClassName(jvmThreadTrack);
                model.setFileName(path);
                model.setMethodName(nativeThreadTrack);
                model.setExceptionType("native-crash");

                model.setFullException(path + "\n" + nativeInfo + "\n" + nativeThreadTrack + "\n" + jvmThreadTrack);
                model.setVersionCode(SpiderManUtils.getVersionCode(mContext));
                model.setVersionName(SpiderManUtils.getVersionName(mContext));

                handleException(model);
            }
        });

    }


    @Override
    public void uncaughtException(Thread t, @NonNull Throwable ex) {
        Log.e("Crash", "捕获线程: " + t.getName());
        if (allowShow(mContext)) {
            show(ex);
        }
        //回调异常
        callbackCrash(t, ex);
    }

    private void callbackCrash(Thread t, Throwable ex) {
        if (mOnCrashListener != null) {
            //Throwable cause = ex.getCause();
            mOnCrashListener.onCrash(t, ex);
        }
        //结束进程之前可以把你程序的注销或者退出代码放在这段代码之前
        if (allowKillApp(mContext)) {
            //杀掉App进程
            SpiderManUtils.killApp();
        } else {
            //让当前线程恢复运行
            // keepLive();
        }
    }

    public static void setTheme(@StyleRes int themeId) {
        mThemeId = themeId;
    }

    protected static int getThemeId() {
        return mThemeId;
    }

    /**
     * 启动显示
     */
    private static void handleException(CrashModel model) {
        Intent intent = new Intent(getContext(), CrashActivity.class);
        intent.putExtra(CrashActivity.CRASH_MODEL, model);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        mContext.startActivity(intent);
    }

    public static void show(Throwable e) {
        //显示异常信息 activity
        CrashModel model = SpiderManUtils.parseCrash(mContext, e);
        handleException(model);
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

    public interface OnCrashListener {
        void onCrash(Thread t, Throwable ex);
    }


    private boolean allowKillApp(Context mContext) {
        //默认 kill
        boolean allow = true;
        try {
            ApplicationInfo appInfo = mContext.getPackageManager()
                    .getApplicationInfo(mContext.getPackageName(), PackageManager.GET_META_DATA);
            allow = appInfo.metaData.getBoolean("crash_kill");
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return allow;
    }

    private boolean allowShow(Context mContext) {
        //默认 显示
        boolean allow = true;
        try {
            ApplicationInfo appInfo = mContext.getPackageManager()
                    .getApplicationInfo(mContext.getPackageName(), PackageManager.GET_META_DATA);
            allow = appInfo.metaData.getBoolean("crash_show");
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return allow;
    }

}