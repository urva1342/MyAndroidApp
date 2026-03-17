package com.fusionadapps.voiceapplock.voicescreenlock;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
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
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.PinAppLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.pinlock.Utils;

public class App_Lock_Pin_Activity2 extends AppCompatActivity {

    public static final String TAG = "EnterPinActivity";
    String checkVoice;
    SharedPreferences.Editor editor;
    String from2;
    ImageButton iv_back;
    private PinLockView mPinLockView;
    SharedPreferences sharedPreferences;
    private TextView textView;
    private boolean mSetPin = false;
    private String mFirstPin = "";

    RelativeLayout voicedesign,pindesign,patterndesign,timedesign;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_app_lock_pin);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());

        setThemePos();
        ImageButton imageButton = (ImageButton) findViewById(R.id.iv_back);
        this.iv_back = imageButton;

        pindesign = (RelativeLayout) findViewById(R.id.pindesign);
        patterndesign = (RelativeLayout) findViewById(R.id.patterndesign);
        timedesign = (RelativeLayout) findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) findViewById(R.id.voicedesign);
        pindesign.setVisibility(View.GONE);
        patterndesign.setVisibility(View.GONE);
        timedesign.setVisibility(View.GONE);
        voicedesign.setVisibility(View.GONE);

        this.checkVoice = getIntent().getStringExtra("from");
        this.from2 = getIntent().getStringExtra("from2");
        Log.d("checkIntent", "" + this.checkVoice);
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PIN_PREFERENCE, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        Log.d(NotificationCompat.CATEGORY_CALL, "Call Activity");
        this.textView = (TextView) findViewById(R.id.textView);
        boolean booleanExtra = getIntent().getBooleanExtra("setpin", false);
        this.mSetPin = booleanExtra;
        if (booleanExtra) {
            changeLayoutForSetPin();
        } else if (getPinFromSharedPreferences().equals("")) {
            changeLayoutForSetPin();
            this.mSetPin = true;
        }
        PinLockListener pinLockListener = new PinLockListener() {
            @Override
            public void onComplete(String str) {
                if (App_Lock_Pin_Activity2.this.mSetPin) {
                    App_Lock_Pin_Activity2.this.setPin(str);
                } else {
                    App_Lock_Pin_Activity2.this.checkPin(str);
                }
            }

            @Override
            public void onEmpty() {
                Log.d("EnterPinActivity", "Pin empty");
            }

            @Override
            public void onPinChange(int i, String str) {
                Log.d("EnterPinActivity", "Pin changed, new length " + i + " with intermediate pin " + str);
            }
        };
        this.mPinLockView = (PinLockView) findViewById(R.id.pin_lock_view);
        IndicatorDots indicatorDots = (IndicatorDots) findViewById(R.id.indicator_dots);
        this.mPinLockView.attachIndicatorDots(indicatorDots);
        this.mPinLockView.setPinLockListener(pinLockListener);
        this.mPinLockView.setPinLength(4);
        indicatorDots.setIndicatorType(0);
        checkForFont();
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

    private void checkForFont() {
        Intent intent = getIntent();
        if (intent.hasExtra("textFont1")) {
            setTextFont(intent.getStringExtra("textFont1"));
        }
    }

    private void setTextFont(String str) {
        try {
            this.textView.setTypeface(Typeface.createFromAsset(getAssets(), str));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void writePinToSharedPreferences(String str) {
        getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit().putString(Constants.PIN_PASSWORD, Utils.sha256(str)).apply();
    }

    private String getPinFromSharedPreferences() {
        return getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "");
    }

    public void setPin(String str) {
        if (this.mFirstPin.equals("")) {
            this.mFirstPin = str;
            Log.d("pass", "" + this.mFirstPin);
            this.textView.setText(getString(R.string.pinlock_secondPin));
            this.mPinLockView.resetPinLockView();
        } else if (str.equals(this.mFirstPin)) {
            writePinToSharedPreferences(str);
            setResult(-1);
            finish();
        } else {
            shake();
            this.textView.setText(getString(R.string.pinlock_tryagain));
            this.mPinLockView.resetPinLockView();
            this.mFirstPin = "";
        }
    }

    public void checkPin(String str) {
        getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        if (Utils.sha256(str).equals(getPinFromSharedPreferences())) {
            setResult(-1);
            if (this.from2.equals(NotificationCompat.CATEGORY_SERVICE)) {
                startActivity(new Intent(this, AppLockActivity.class));
                finish();

                if (app_lock_voice2.ac_AppLockVoice2 !=null){
                    app_lock_voice2.ac_AppLockVoice2.finish();
                }
                startActivity(new Intent(this, AppLockActivity.class));
                finish();
                return;
            }
            Intent intent = new Intent(getApplicationContext(), PinAppLockActivity.class);
            intent.putExtra(Constants.LOCK, Constants.PIN_APP_LOCK);
            intent.putExtra("from", "SetLockActivity");
            startActivity(intent);
            return;
        }
        shake();
        this.textView.setText(getString(R.string.pinlock_wrongpin));
        this.mPinLockView.resetPinLockView();
    }

    private void shake() {
        ObjectAnimator.ofFloat(this.mPinLockView, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f).setDuration(1000L).start();
    }

    private void changeLayoutForSetPin() {
        this.textView.setText(getString(R.string.pinlock_settitle));
    }

    @Override
    public void onBackPressed() {
        setResult(1);
        finish();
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
}
