package com.fusionadapps.voiceapplock.voicescreenlock;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.IndicatorDots;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockListener;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockView;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock.VoiceLockActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class App_lockCurrentTimeActivity2 extends AppCompatActivity {

    String checkVoice;
    String checkVoiceLock;
    String currentTime = new SimpleDateFormat("HHmm", Locale.getDefault()).format(new Date());
    String currentTimes = new SimpleDateFormat("hhmm", Locale.getDefault()).format(new Date());
    ImageButton iv_back;
    private PinLockView mPinLockView;
    private TextView textView;
    RelativeLayout top;
    Animation animation;

    RelativeLayout voicedesign,pindesign,patterndesign,timedesign;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);

        setContentView(R.layout.activity_aapp_lock_current_time);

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
        this.top = (RelativeLayout) findViewById(R.id.top);

        pindesign = (RelativeLayout) findViewById(R.id.pindesign);
        patterndesign = (RelativeLayout) findViewById(R.id.patterndesign);
        timedesign = (RelativeLayout) findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) findViewById(R.id.voicedesign);
        pindesign.setVisibility(View.GONE);
        patterndesign.setVisibility(View.GONE);
        timedesign.setVisibility(View.GONE);
        voicedesign.setVisibility(View.GONE);

        this.checkVoice = getIntent().getStringExtra("from");
        this.checkVoiceLock = getIntent().getStringExtra(Constants.LOCK);
        PinLockListener pinLockListener = new PinLockListener() {
            @Override
            public void onComplete(String str) {
                if (App_lockCurrentTimeActivity2.this.checkVoiceLock.equals(Constants.CT_VOICE_LOCK)) {
                    if (App_lockCurrentTimeActivity2.this.currentTimes.equals(str) || App_lockCurrentTimeActivity2.this.currentTime.equals(str)) {
                        App_lockCurrentTimeActivity2.this.setPin(str);
                    } else {
                        App_lockCurrentTimeActivity2.this.checkPin(str);
                    }
                } else if (App_lockCurrentTimeActivity2.this.checkVoiceLock.equals(Constants.CT_APP_LOCK)) {
                    if (App_lockCurrentTimeActivity2.this.currentTimes.equals(str) || App_lockCurrentTimeActivity2.this.currentTime.equals(str)) {
                        App_lockCurrentTimeActivity2.this.setPin(str);
                    } else {
                        App_lockCurrentTimeActivity2.this.checkPin(str);
                    }
                }
            }

            @Override
            public void onEmpty() {
                Log.d("TAG::", "Pin empty");
            }

            @Override
            public void onPinChange(int i, String str) {
                Log.d("TAG::", "Pin changed, new length " + i + " with intermediate pin " + str);
            }
        };
        this.mPinLockView = (PinLockView) findViewById(R.id.pin_lock_view);
        IndicatorDots indicatorDots = (IndicatorDots) findViewById(R.id.indicator_dots);
        this.mPinLockView.attachIndicatorDots(indicatorDots);
        this.mPinLockView.setPinLockListener(pinLockListener);
        this.mPinLockView.setPinLength(4);
        indicatorDots.setIndicatorType(0);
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
        TextView textView = (TextView) findViewById(R.id.textView);
        this.textView = textView;
        textView.setText("Enter Screen Time as Password");
    }

    public void setPin(String str) {
        if (str.equals(this.currentTimes) || str.equals(this.currentTime)) {
            setResult(-1);
            startActivity(new Intent(this, AppLockActivity.class));
            finish();
            return;
        }
        shake();
        this.textView.setText(getString(R.string.pinlock_tryagain));
        this.mPinLockView.resetPinLockView();
    }

    public void checkPin(String str) {
        getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        if (str.equals(this.currentTimes) || str.equals(this.currentTime)) {
            setResult(-1);
            Intent intent = new Intent(getApplicationContext(), VoiceLockActivity.class);
            if (this.checkVoiceLock.equals(Constants.CT_APP_LOCK)) {
                intent.putExtra(Constants.LOCK, Constants.CT_APP_LOCK);
            } else {
                intent.putExtra(Constants.LOCK, Constants.CT_VOICE_LOCK);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
            startActivity(intent);
            startActivity(new Intent(this, AppLockActivity.class));
            finish();

            if (app_lock_voice2.ac_AppLockVoice2 !=null){
                app_lock_voice2.ac_AppLockVoice2.finish();
            }
            startActivity(new Intent(this, AppLockActivity.class));
            finish();
            return;
        }
        shake();
        this.textView.setText(getString(R.string.pinlock_wrongpin));
        this.mPinLockView.resetPinLockView();
    }

    private void shake() {
        ObjectAnimator.ofFloat(this.mPinLockView, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f).setDuration(1000L).start();
    }

    public void setThemePos() {
        switch (getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1)) {
            case 0:
                setContentView(R.layout.abstract_theme_pin);
                return;
            case 1:
                setContentView(R.layout.beach_theme_pin);
                return;
            case 2:
                setContentView(R.layout.candy_theme_pin);
                return;
            case 3:
                setContentView(R.layout.holloween_theme_pin);
                return;
            case 4:
                setContentView(R.layout.honey_theme_pin);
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
