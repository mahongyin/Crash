package com.babyte.banativecrash;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.babyte.breakpad.BaByteBreakpad;
import com.babyte.breakpad.callback.NativeCrashInfoCallback;
import com.babyte.breakpad.data.CrashInfo;

public class MainActivity extends AppCompatActivity {

    static {
        System.loadLibrary("native-lib");
    }

    public native void nativeCrash();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_native);
        //初始化
//        BaByteBreakpad.getInstance().initBreakpad(this.getCacheDir().getAbsolutePath(), new NativeCrashInfoCallback() {
//            @Override
//            public void onCrashInfo(CrashInfo info) {
//                BaByteBreakpad.getInstance().formatPrint("Crash", info);
//            }
//        });

        Button jniButton = findViewById(R.id.jniCrash);
        jniButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nativeCrash();
            }
        });
    }
}