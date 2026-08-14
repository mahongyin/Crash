package com.mhy.crash;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simple.spiderman.R;

import java.io.File;
import java.io.FileFilter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 崩溃历史记录列表页
 * 读取 cacheDir/Hcrash 目录下的日志文件，点击后跳转到 CrashActivity 展示
 */
public class CrashHistoryActivity extends AppCompatActivity {

    public static final String HISTORY_DIR = "Hcrash";

    private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(SpiderMan.initCrash(this).getThemeId());
        setContentView(R.layout.activity_crash_history);

        final ListView listView = findViewById(R.id.list_history);
        final TextView tvEmpty = findViewById(R.id.tv_empty);

        File dir = new File(getCacheDir().getAbsolutePath() + File.separator + HISTORY_DIR);
        File[] files = dir.listFiles(new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                return pathname.isFile() && pathname.getName().endsWith(".txt");
            }
        });

        List<File> fileList = new ArrayList<>();
        if (files != null) {
            fileList.addAll(Arrays.asList(files));
        }
        // 按修改时间倒序排列
        Collections.sort(fileList, new Comparator<File>() {
            @Override
            public int compare(File o1, File o2) {
                return Long.compare(o2.lastModified(), o1.lastModified());
            }
        });

        if (fileList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        }

        List<Map<String, String>> data = new ArrayList<>();
        for (File file : fileList) {
            Map<String, String> item = new HashMap<>();
            item.put("title", file.getName());
            item.put("summary", df.format(new Date(file.lastModified()))
                    + "  " + formatSize(file.length()));
            data.add(item);
        }

        SimpleAdapter adapter = new SimpleAdapter(this, data,
                android.R.layout.simple_list_item_2,
                new String[]{"title", "summary"},
                new int[]{android.R.id.text1, android.R.id.text2});
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= fileList.size()) {
                return;
            }
            File file = fileList.get(position);
            if (!file.exists()) {
                Toast.makeText(CrashHistoryActivity.this,
                        R.string.simpleImageNotExist, Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(CrashHistoryActivity.this, CrashActivity.class);
            intent.putExtra(CrashActivity.CRASH_FILE_PATH, file.getAbsolutePath());
            startActivity(intent);
        });
    }

    private String formatSize(long size) {
        if (size < 1024) {
            return size + "B";
        } else if (size < 1024 * 1024) {
            return String.format(Locale.getDefault(), "%.1fKB", size / 1024f);
        }
        return String.format(Locale.getDefault(), "%.1fMB", size / 1024f / 1024f);
    }
}
