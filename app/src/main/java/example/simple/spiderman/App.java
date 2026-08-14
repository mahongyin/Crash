package example.simple.spiderman;

import android.app.Application;
import android.widget.Toast;

import com.mhy.crash.SpiderMan;
import com.mhy.crash.utils.CrashModel;
import com.mhy.crash.utils.SpiderManUtils;

import java.io.File;


public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        //更改主题颜色
        SpiderMan.initCrash(this)
                .setTheme(R.style.SpiderManTheme_Dark)
                .setOnCrashListener(new SpiderMan.OnCrashListener() {
            @Override
            public void onCrash(Thread t, Throwable ex) {
                //saveCrash(t, ex);
            }
        });

    }

    private void saveCrash(Thread t, Throwable ex) {
        // 额外的功能 如果想自己保存
        CrashModel model = SpiderManUtils.parseCrash(this, ex);
        String time = String.valueOf(System.currentTimeMillis());
        String logPath = this.getApplicationContext().getCacheDir().getAbsolutePath() + File.separator + "log-" + time + ".txt";
        String text = SpiderManUtils.getShareText(this.getApplicationContext(), model);
        saveToFile(text, logPath);
//        showToast(model.toString());
    }

    public static void saveToFile(String text, String filePath) {
        try {
            SpiderManUtils.saveTextToFile(text, filePath);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    private void showToast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
