package example.simple.spiderman;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.mhy.crash.SpiderMan;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    Button button2;
    ExecutorService service = Executors.newSingleThreadExecutor();
    Runnable runnable =new Runnable() {
        @Override
        public void run() {
            button2.setText("run thread");
            float o =Integer.valueOf("9&*(/0");
        }
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        button2 =findViewById(R.id.btn_show2);
        TextView tv_buildType = findViewById(R.id.tv_buildType);
        tv_buildType.setText(BuildConfig.BUILD_TYPE);
        findViewById(R.id.btn_crash).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = null;//自动捕获
                text.toUpperCase();
//                startActivity(new Intent(MainActivity.this,TestActivity.class));

            }
        });

        findViewById(R.id.btn_show).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    String text = null;
                    text.toUpperCase();
                } catch (Exception e) {//自定义捕获
                    SpiderMan.show(e);
                }
            }
        });

        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                service.submit(runnable);
                service.execute(runnable);
            }
        });
    }
}
