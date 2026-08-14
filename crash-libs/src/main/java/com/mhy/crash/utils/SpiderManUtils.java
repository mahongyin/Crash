package com.mhy.crash.utils;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class SpiderManUtils {

    /**
     * 把Throwable解析成CrashModel实体
     */
    public static CrashModel parseCrash(Context context, Throwable ex) {
        CrashModel model = new CrashModel();
        try {
            model.setEx(ex);
            model.setTime(System.currentTimeMillis());
            if (ex.getCause() != null) {
                ex = ex.getCause();
            }
            model.setPackageName(context.getPackageName());
            model.setExceptionMsg(ex.getMessage());
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            ex.printStackTrace(pw);
            pw.flush();
            String exceptionType = ex.getClass().getName();

            StackTraceElement element = parseThrowable(context, ex);
            if (element == null) return model;

            model.setLineNumber(element.getLineNumber());
            model.setClassName(element.getClassName());
            model.setFileName(element.getFileName());
            model.setMethodName(element.getMethodName());
            model.setExceptionType(exceptionType);

            model.setFullException(sw.toString());

            model.setVersionCode(SpiderManUtils.getVersionCode(context));
            model.setVersionName(SpiderManUtils.getVersionName(context));
        } catch (Exception e) {
            return model;
        }
        return model;
    }

    /**
     * 把Throwable解析成StackTraceElement
     */
    public static StackTraceElement parseThrowable(Context context, Throwable ex) {
        if (ex == null || ex.getStackTrace() == null || ex.getStackTrace().length == 0) return null;
        StackTraceElement element;
        String packageName = context.getPackageName();
        for (StackTraceElement ele : ex.getStackTrace()) {
            if (ele.getClassName().contains(packageName)) {
                element = ele;
                return element;
            }
        }
        element = ex.getStackTrace()[0];
        return element;
    }

    /**
     * 获取缓存目录
     */
    public static String getCachePath(Context context) {
        return context.getCacheDir().getAbsolutePath();
    }

    /**
     * 获取versionCode
     */
    public static String getVersionCode(Context context) {
        String versionCode = "";
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo packageInfo = pm.getPackageInfo(context.getPackageName(), 0);
            versionCode = String.valueOf(packageInfo.versionCode);
        } catch (Exception e) {

        }
        return versionCode;
    }

    /**
     * 获取versionName
     */
    public static String getVersionName(Context context) {
        String versionName = "";
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo packageInfo = pm.getPackageInfo(context.getPackageName(), 0);
            versionName = String.valueOf(packageInfo.versionName);
        } catch (Exception e) {

        }
        return versionName;
    }

    /**
     * 用反射获取Application
     */
    public static Application getApplicationByReflect() {
        try {
            @SuppressLint("PrivateApi")
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object thread = activityThread.getMethod("currentActivityThread").invoke(null);
            Object app = activityThread.getMethod("getApplication").invoke(thread);
            if (app == null) {
                throw new NullPointerException("you should init first");
            }
            return (Application) app;
        } catch (Exception e) {
            e.printStackTrace();
        }
        throw new NullPointerException("you should init first");
    }

    /**
     * 杀掉App进程
     */
    public static void killApp() {
        Log.e("Crash", "kill");
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    /**
     * 获取分享的文本
     */
    public static String getShareText(Context context, CrashModel model) {
        StringBuilder builder = new StringBuilder();
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd_HH:mm", Locale.getDefault());

        builder.append(context.getString(R.string.simpleCrashInfo))
                .append("\n")
                .append(model.getExceptionMsg())
                .append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append(context.getString(R.string.simpleClassName))
                .append(model.getFileName()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append(context.getString(R.string.simpleFunName)).append(model.getMethodName()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append(context.getString(R.string.simpleLineNum)).append(model.getLineNumber()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append(context.getString(R.string.simpleExceptionType)).append(model.getExceptionType()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append(context.getString(R.string.simpleTime)).append(df.format(model.getTime())).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        CrashModel.Device device = model.getDevice();

        builder.append(context.getString(R.string.simpleModel)).append(model.getDevice().getModel()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append(context.getString(R.string.simpleBrand)).append(model.getDevice().getBrand()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        String platform = "Android " + device.getRelease() + "-" + device.getVersion();
        builder.append(context.getString(R.string.simpleVersion)).append(platform).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append("CPU-ABI:").append(device.getCpuAbi()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append("versionCode:").append(model.getVersionCode()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append("versionName:").append(model.getVersionName()).append("\n");
        builder.append("\n");//空一行，好看点，(#^.^#)

        builder.append(context.getString(R.string.simpleAllInfo))
                .append("\n")
                .append(model.getFullException()).append("\n");

        return builder.toString();
    }

    /**
     * 保存文本到文件
     */
    public static void saveTextToFile(String text, File file) {
        try {
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            FileWriter writer = new FileWriter(file);
            writer.write(text);
            writer.flush();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 保存文本到文件
     */
    public static void saveTextToFile(String text, String path) {
        File file = new File(path);
        saveTextToFile(text, file);
    }

    /**
     * 读取文本文件内容
     *
     * @param path 文件路径
     * @return 文件内容，文件不存在或读取失败返回 null
     */
    public static String readTextFromFile(String path) {
        if (TextUtils.isEmpty(path)) return null;
        return readTextFromFile(new File(path));
    }

    /**
     * 读取文本文件内容
     *
     * @param file 文件
     * @return 文件内容，文件不存在或读取失败返回 null
     */
    public static String readTextFromFile(File file) {
        if (file == null || !file.exists() || !file.isFile()) return null;
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return sb.toString();
    }

    /**
     * 从历史日志文件解析出 CrashModel，用于历史记录页面展示
     *
     * @param path 日志文件路径
     * @return CrashModel，文件不存在或内容为空返回 null
     */
    public static CrashModel parseModelFromFile(String path) {
        if (TextUtils.isEmpty(path)) return null;
        File file = new File(path);
        if (!file.exists() || !file.isFile()) return null;
        String content = readTextFromFile(file);
        if (TextUtils.isEmpty(content)) return null;
        CrashModel model = new CrashModel();
        model.setExceptionMsg(content);
        model.setFullException(content);
        model.setTime(file.lastModified());
        return model;
    }

    /**
     * 删除指定目录（递归删除目录下所有文件及子目录）
     *
     * @param dir 目录路径
     * @return 是否删除成功
     */
    public static boolean deleteDir(String dir) {
        if (dir == null || dir.isEmpty()) return false;
        return deleteDir(new File(dir));
    }

    /**
     * 删除指定目录（递归删除目录下所有文件及子目录）
     *
     * @param dir 目录
     * @return 是否删除成功
     */
    public static boolean deleteDir(File dir) {
        if (dir == null || !dir.exists()) return false;
        if (dir.isFile()) {
            return dir.delete();
        }
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteDir(file);
            }
        }
        return dir.delete();
    }

    /**
     * 删除指定目录下的所有文件（保留目录本身，递归删除子目录中的文件）
     *
     * @param dir 目录路径
     * @return 是否删除成功
     */
    public static boolean deleteFilesInDir(String dir) {
        if (dir == null || dir.isEmpty()) return false;
        return deleteFilesInDir(new File(dir));
    }

    /**
     * 删除指定目录下的所有文件（保留目录本身，递归删除子目录中的文件）
     *
     * @param dir 目录
     * @return 是否删除成功
     */
    public static boolean deleteFilesInDir(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return false;
        File[] files = dir.listFiles();
        if (files == null) return false;
        boolean success = true;
        for (File file : files) {
            success &= deleteDir(file);
        }
        return success;
    }
}
