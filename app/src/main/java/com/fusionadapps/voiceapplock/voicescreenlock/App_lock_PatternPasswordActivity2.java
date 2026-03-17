package com.fusionadapps.voiceapplock.voicescreenlock;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock.VoiceLockActivity;
import com.takwolf.android.lock9view.Lock9View;

public class App_lock_PatternPasswordActivity2 extends AppCompatActivity {
    String Pinpassword;
    String checkVoice;
    String checkVoiceLock;
    ImageButton iv_back;
    Lock9View patternLock;
    SharedPreferences sharedPreferences;
    Animation animation;

    RelativeLayout voicedesign,pindesign,patterndesign,timedesign;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_app_lock_pattern_password);
        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());


        setThemePos();
        initDefine();
        this.iv_back = (ImageButton) findViewById(R.id.iv_back);

        pindesign = (RelativeLayout) findViewById(R.id.pindesign);
        patterndesign = (RelativeLayout) findViewById(R.id.patterndesign);
        timedesign = (RelativeLayout) findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) findViewById(R.id.voicedesign);
        pindesign.setVisibility(View.GONE);
        patterndesign.setVisibility(View.GONE);
        timedesign.setVisibility(View.GONE);
        voicedesign.setVisibility(View.GONE);

        SharedPreferences sharedPreferences = getSharedPreferences("PATTERN", 0);
        this.sharedPreferences = sharedPreferences;
        this.Pinpassword = sharedPreferences.getString(Constants.PATTERN_PASSWORD, "");
        Log.d(Constants.PATTERN_PASSWORD, "" + this.Pinpassword);
        this.checkVoiceLock = getIntent().getStringExtra(Constants.LOCK);
        this.checkVoice = getIntent().getStringExtra("from");
        Log.d("checkIntent", "" + this.checkVoice);
        applyDisplayCutouts();
    }

    private void applyDisplayCutouts(){
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());

            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void initDefine() {
        Lock9View lock9View = (Lock9View) findViewById(R.id.lock_view_circle);
        this.patternLock = lock9View;
        lock9View.setGestureCallback(new Lock9View.GestureCallback() {
            @Override
            public void onNodeConnected(@NonNull int[] numbers) {

            }

            @Override
            public void onGestureFinished(@NonNull int[] numbers) {
                StringBuilder patternBuilder = new StringBuilder();
                for (int num : numbers) {
                    patternBuilder.append(num);
                }

                String patternString = patternBuilder.toString(); // e.g., "14789"
                App_lock_PatternPasswordActivity2.this.SetPaternMatch(patternString);

            }

        });
    }

    public void SetPaternMatch(String str) {
        getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        if (this.checkVoiceLock.equals(Constants.PATTERN_VOICE_LOCK)) {
            SharedPreferences sharedPreferences = getSharedPreferences("PATTERN", 0);
            this.sharedPreferences = sharedPreferences;
            this.Pinpassword = sharedPreferences.getString(Constants.PATTERN_PASSWORD, "");
            Log.d(Constants.PATTERN_PASSWORD, "" + this.Pinpassword);
            if (this.Pinpassword.matches(str)) {
                Toast.makeText(getApplicationContext(), "Success : Pattern Match", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getApplicationContext(), VoiceLockActivity.class);
                intent.putExtra(Constants.LOCK, Constants.PATTERN_VOICE_LOCK);
                startActivity(intent);
                finish();
                return;
            }
            Toast.makeText(getApplicationContext(), "Wrong Pattern Try Again", Toast.LENGTH_SHORT).show();
        } else if (this.checkVoiceLock.equals(Constants.PATTERN_APP_LOCK)) {
            if (getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "").matches(str)) {
                Toast.makeText(getApplicationContext(), "Success : Pattern Match", Toast.LENGTH_SHORT).show();
//                finishAndRemoveTask();
                startActivity(new Intent(this, AppLockActivity.class));
                finish();

                if (app_lock_voice2.ac_AppLockVoice2 !=null){
                    app_lock_voice2.ac_AppLockVoice2.finish();
                }
                startActivity(new Intent(this, AppLockActivity.class));
                finish();

                return;
            }
            Toast.makeText(getApplicationContext(), "Wrong Pattern Try Again", Toast.LENGTH_SHORT).show();
        }
    }

    public void setThemePos() {
        switch (getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1)) {
            case 0:
                setContentView(R.layout.abstract_theme_pattern);
                return;
            case 1:
                setContentView(R.layout.beach_theme_pattern);
                return;
            case 2:
                setContentView(R.layout.candy_theme_pattern);
                return;
            case 3:
                setContentView(R.layout.holloween_theme_pattern);
                return;
            case 4:
                setContentView(R.layout.honey_theme_pattern);
                return;
            default:
                return;
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        finishAndRemoveTask();
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}
