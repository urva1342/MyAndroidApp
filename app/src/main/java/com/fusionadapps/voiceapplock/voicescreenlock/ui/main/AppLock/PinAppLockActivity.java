package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.IndicatorDots;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockListener;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockView;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.SecurityQuestion;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.pinlock.Utils;

public class PinAppLockActivity extends AppCompatActivity {
    public static final String TAG = "EnterPinActivity";
    SharedPreferences.Editor editor;
    private PinLockView mPinLockView;
    SharedPreferences sharedPreferences;
    private TextView textView;
    String checkVoice = "";
    private boolean mSetPin = false;
    private String mFirstPin = "";

    RelativeLayout voicedesign,pindesign,patterndesign,timedesign;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_pin_lock);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());

        setThemePos();

        pindesign = (RelativeLayout) findViewById(R.id.pindesign);
        patterndesign = (RelativeLayout) findViewById(R.id.patterndesign);
        timedesign = (RelativeLayout) findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) findViewById(R.id.voicedesign);
        pindesign.setVisibility(View.GONE);
        patterndesign.setVisibility(View.GONE);
        timedesign.setVisibility(View.GONE);
        voicedesign.setVisibility(View.GONE);

        this.checkVoice = getIntent().getStringExtra("from");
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
            Log.d("checkIntent", "onCreate: 1");
        } else {
            Log.d("checkIntent", "onCreate: 2");
            if (getPinFromSharedPreferences().equals("")) {
                Log.d("checkIntent", "onCreate: 3");
                changeLayoutForSetPin();
                this.mSetPin = true;
            } else {
                Log.d("checkIntent", "onCreate: 4");
            }
        }
        PinLockListener pinLockListener = new PinLockListener() {
            @Override
            public void onComplete(String str) {
                if (PinAppLockActivity.this.mSetPin) {
                    Log.d("checkIntent", "onCreate: 5");
                    PinAppLockActivity.this.setPin(str);
                    return;
                }
                Log.d("checkIntent", "onCreate: 6");
                PinAppLockActivity.this.checkPin(str);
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
            Log.d("checkIntent", "onCreate: 7");
            Log.d("pass", "" + this.mFirstPin);
            this.textView.setText(getString(R.string.pinlock_secondPin));
            this.mPinLockView.resetPinLockView();
        } else if (str.equals(this.mFirstPin)) {
            Log.d("checkIntent", "onCreate: 8");
            writePinToSharedPreferences(str);
            setResult(-1);

            AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentBackground);
            View inflate = getLayoutInflater().inflate(R.layout.custom_msg, (ViewGroup) null);

            ((TextView) inflate.findViewById(R.id.textsuccess)).setText("Set Pin Successfully");
            final AlertDialog create = builder.create();
            create.setCancelable(false);
            create.setView(inflate);
            create.setCanceledOnTouchOutside(false);

            ((LinearLayout) inflate.findViewById(R.id.btn_okay)).setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
//                    view.startAnimation(animation);
                    this.ButtonDone(create, view);
                }

                private void ButtonDone(AlertDialog create, View view) {
                    finish();
                }
            });
            create.show();

//            finish();
        } else {
            shake();
            Log.d("checkIntent", "onCreate: 9");
            this.textView.setText(getString(R.string.pinlock_tryagain));
            this.mPinLockView.resetPinLockView();
            this.mFirstPin = "";
        }
    }

    public void checkPin(String str) {
        String string = getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        if (Utils.sha256(str).equals(getPinFromSharedPreferences())) {
            setResult(-1);
            if (string.equals("RecoveryClick")) {
                Log.d("checkIntent", "onCreate: 10");
                Intent intent = new Intent(getApplicationContext(), SecurityQuestion.class);
                intent.putExtra("buttonevent", Constants.APP_LOCK);
                startActivity(intent);
                finish();
                return;
            }
            if (this.checkVoice.equals("pinlockk")) {
                Log.d("checkIntent", "onCreate: 11");
                finish();
            } else if (this.checkVoice.equals("SetLockActivity")) {
                Log.d("checkIntent", "onCreate: 12");
            }
            Log.d("checkIntent", "onCreate: 12");
            finishAndRemoveTask();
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
        super.onBackPressed();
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
}
