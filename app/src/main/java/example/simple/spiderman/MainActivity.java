package example.simple.spiderman;

import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    Button button2;
    TextView tv_buildType;
    ExecutorService service = Executors.newSingleThreadExecutor();
    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            Looper.prepare();
            tv_buildType.setText("子线程操作ui");
            tv_buildType.append(".Crash后的方法不会执行了");
            Looper.loop();
            float o = Integer.valueOf("9&*(/0");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button button = findViewById(R.id.btn_show);
        Button button3 = findViewById(R.id.btn_show3);
        button2 = findViewById(R.id.btn_show2);
        tv_buildType = findViewById(R.id.tv_buildType);
        tv_buildType.setText(BuildConfig.BUILD_TYPE);
        findViewById(R.id.btn_crash).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = null;//自动捕获
                text.toUpperCase();
//                startActivity(new Intent(MainActivity.this,TestActivity.class));

            }
        });

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = null;
                text.toUpperCase();
                button.setText("Crash后的方法不会执行了");
//                try {
//                    String text = null;
//                    text.toUpperCase();
//                    button.setText("Crash后的方法不会执行了");
//                } catch (Exception e) {//自定义捕获
//                    SpiderMan.show(e);
//                }
            }
        });

        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                service.submit(runnable);
                service.execute(runnable);
                tv_buildType.append("Crash后的方法执行");
            }
        });
        findViewById(R.id.btn_show4).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, com.babyte.banativecrash.MainActivity.class));
            }
        });


        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, MainAct.class));
            }
        });
    }
}
