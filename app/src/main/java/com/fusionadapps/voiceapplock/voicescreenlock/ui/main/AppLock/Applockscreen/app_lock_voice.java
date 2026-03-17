package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.Applockscreen;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.LockReceiver;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.VoicePref;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Service.AppLockService;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock.VoiceLockActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

public class app_lock_voice extends AppCompatActivity {
    private static boolean mIslistening = false;
    private static SpeechRecognizer mSpeechRecognizer;
    private static speechRecognitionListenerJosh speechReconListener;
    LottieAnimationView animation_view_plus;
    String checkVoice;
    int checkVoiceLock = 0;
    Context context;
    public TextView forgetPassword;
    public ImageView iv_mic;
    public ImageView pattern;
    public RelativeLayout patterndesign;
    public ImageView pin;
    public RelativeLayout pindesign;
    public TextView setDate;
    public TextView setTime;
    SharedPreferences sharedPreferences;
    public ImageView time;
    public RelativeLayout timedesign;
    public TextView tv_Speech_to_text;
    public String txtVoice;
    Animation animation;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);

        setContentView(R.layout.activity_app_lock_voice);
        getWindow().setFlags(1024, 1024);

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
        this.context = this;
        this.checkVoiceLock = getIntent().getIntExtra("setVoiceLockCheck", 0);
        this.checkVoice = getIntent().getStringExtra("from");
        Log.d("checkVoice", "" + this.checkVoice);
        this.sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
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
        this.animation_view_plus = (LottieAnimationView) findViewById(R.id.animation_view_plus);
        this.iv_mic = (ImageView) findViewById(R.id.iv_mic);
        this.tv_Speech_to_text = (TextView) findViewById(R.id.tv_speech_to_text);
        this.pin = (ImageView) findViewById(R.id.pin);
        this.pattern = (ImageView) findViewById(R.id.pattern);
        this.time = (ImageView) findViewById(R.id.time);
        this.forgetPassword = (TextView) findViewById(R.id.ForgetPassword);
        this.pindesign = (RelativeLayout) findViewById(R.id.pindesign);
        this.patterndesign = (RelativeLayout) findViewById(R.id.patterndesign);
        this.timedesign = (RelativeLayout) findViewById(R.id.timedesign);
        this.setDate = (TextView) findViewById(R.id.setDate);
        this.setDate.setText(new SimpleDateFormat("E, dd LLL").format(new Date()));
        this.setTime = (TextView) findViewById(R.id.setTime);
        this.setTime.setText(new SimpleDateFormat("hh:mm aaa").format(new Date()));
        this.iv_mic.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                app_lock_voice.this.SetMic(view);
            }
        });
        this.time.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                app_lock_voice.this.SetTime(view);
            }
        });
        this.pin.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                app_lock_voice.this.SetPin(view);
            }
        });
        this.pattern.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                app_lock_voice.this.SetPattern(view);
            }
        });
        this.forgetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                app_lock_voice.this.SetForpass(view);
            }
        });
        buttonVisibility();
    }

    public void SetMic(View view) {
        setIv_mic();
    }

    public void SetTime(View view) {
        Intent intent = new Intent(getApplicationContext(), App_lockCurrentTimeActivity.class);
        intent.putExtra(Constants.LOCK, Constants.CT_VOICE_LOCK);
        intent.putExtra("from", "timelockk");
        startActivity(intent);
        finish();
    }

    public void SetPin(View view) {
        Intent intent = new Intent(getApplicationContext(), App_Lock_Pin_Activity.class);
        intent.putExtra("from", "pinlockk");
        intent.putExtra("from2", NotificationCompat.CATEGORY_SERVICE);
        startActivity(intent);
        finish();
    }

    public void SetPattern(View view) {
        Intent intent = new Intent(getApplicationContext(), App_lock_PatternPasswordActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(Constants.LOCK, Constants.PATTERN_APP_LOCK);
        intent.putExtra("from", "lockk");
        startActivity(intent);
        finish();
    }

    public void SetForpass(View view) {
        startActivity(new Intent(getApplicationContext(), App_lockForgetPassword.class));
        finish();
    }

    private void buttonVisibility() {
        this.sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        if (getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "").equals("")) {
            this.pindesign.setVisibility(View.GONE);
        } else {
            this.pindesign.setVisibility(View.VISIBLE);
        }
        if (getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "").equals("")) {
            this.patterndesign.setVisibility(View.GONE);
        } else {
            this.patterndesign.setVisibility(View.VISIBLE);
        }
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.Current_Time, 0);
        String string = sharedPreferences.getString(Constants.Format_24, "");
        String string2 = sharedPreferences.getString(Constants.Format_12, "");
        if (!string.equals("")) {
            this.timedesign.setVisibility(View.VISIBLE);
        } else if (!string2.equals("")) {
            this.timedesign.setVisibility(View.VISIBLE);
        } else {
            this.timedesign.setVisibility(View.GONE);
        }
    }

    private void setIv_mic() {
        this.animation_view_plus.setVisibility(View.VISIBLE);

        String lang = VoicePref.get(this);

        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("android.speech.extra.LANGUAGE", lang);
        intent.putExtra("android.speech.extra.LANGUAGE_PREFERENCE", lang);
        intent.putExtra("calling_package", getPackageName());
        intent.putExtra("android.speech.extra.MAX_RESULTS", 1);

        mSpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechReconListener = new speechRecognitionListenerJosh();
        mSpeechRecognizer.setRecognitionListener(speechReconListener);

        mSpeechRecognizer.startListening(intent);
    }

    public void setThemePos() {
        switch (getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1)) {
            case 0:
                setContentView(R.layout.abstract_theme_voice);
                return;
            case 1:
                setContentView(R.layout.beach_theme_voice);
                return;
            case 2:
                setContentView(R.layout.candy_theme_voice);
                return;
            case 3:
                setContentView(R.layout.holloween_theme_voice);
                return;
            case 4:
                setContentView(R.layout.honey_theme_voice);
                return;
            default:
                return;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.HOME");
        startActivity(intent);
        finishAndRemoveTask();
    }

    public class speechRecognitionListenerJosh implements RecognitionListener {
        private speechRecognitionListenerJosh() {
        }

        @Override
        public void onBeginningOfSpeech() {
            boolean unused = app_lock_voice.mIslistening = true;
            Log.e("checkData", "big");
        }

        @Override
        public void onBufferReceived(byte[] bArr) {
            Log.e("checkData", "buff");
        }

        @Override
        public void onEndOfSpeech() {
            Log.e("checkData", "endspe");
        }

        @Override
        public void onError(int i) {
            boolean unused = app_lock_voice.mIslistening = false;
            Integer.toString(i);
            Log.e("checkData", "error");
            app_lock_voice.this.animation_view_plus.setVisibility(View.GONE);
        }

        @Override
        public void onEvent(int i, Bundle bundle) {
            Log.e("checkData", NotificationCompat.CATEGORY_EVENT);
        }

        @Override
        public void onPartialResults(Bundle bundle) {
            ArrayList<String> stringArrayList = bundle.getStringArrayList("EXTRA_PARTIAL_RECOGNITION");
            if (stringArrayList == null || stringArrayList.size() <= 0) {
                return;
            }
            Log.e("checkData", "" + stringArrayList.get(0));
        }

        @Override
        public void onReadyForSpeech(Bundle bundle) {
            Log.e("checkData", "ready");
        }

        @Override
        public void onResults(Bundle bundle) {
            Log.e("checkData", "ok");
            ArrayList<String> stringArrayList = bundle.getStringArrayList("results_recognition");
            if (stringArrayList != null && stringArrayList.size() > 0) {
                Log.e("checkData", "res-----" + stringArrayList.get(0));
                app_lock_voice.this.animation_view_plus.setVisibility(View.GONE);
                app_lock_voice.this.getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
                app_lock_voice.this.tv_Speech_to_text.setText((CharSequence) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0));
                Log.i("Text:", "" + ((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0)));
                app_lock_voice app_lock_voiceVar = app_lock_voice.this;
                app_lock_voiceVar.txtVoice = app_lock_voiceVar.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
                Log.i("aaaaaaaaaaaaaaa", "111   - " + app_lock_voice.this.txtVoice);
                Log.i("aaaaaaaaaaaaaaa", "222   - " + ((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0)));
                if (app_lock_voice.this.txtVoice.equalsIgnoreCase((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0))) {
                    app_lock_voice.this.animation_view_plus.setVisibility(View.GONE);
                    if (app_lock_voice.this.checkVoiceLock == 1) {
                        Log.i("aaaaaaaaaaaaaaa", "checkVoiceLock 1" + app_lock_voice.this.checkVoiceLock);
                        String string = app_lock_voice.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
                        Log.d(Constants.APP_LOCK, "" + string);
                        if (string.equals("")) {
                            Log.i("aaaaaaaaaaaaaaa", "checkVoiceLock 2" + app_lock_voice.this.checkVoiceLock);
                            app_lock_voice.this.stopService(new Intent(app_lock_voice.this, AppLockService.class));
                        } else {
                            Log.i("aaaaaaaaaaaaaaa", "checkVoiceLock 3" + app_lock_voice.this.checkVoiceLock);
                            if (Build.VERSION.SDK_INT >= 26) {
                                Log.i("aaaaaaaaaaaaaaa", "checkVoiceLock 4" + app_lock_voice.this.checkVoiceLock);
                                app_lock_voice.this.startForegroundService(new Intent(app_lock_voice.this, AppLockService.class));
                            } else {
                                Log.i("aaaaaaaaaaaaaaa", "checkVoiceLock 5" + app_lock_voice.this.checkVoiceLock);
                                app_lock_voice.this.startService(new Intent(app_lock_voice.this, AppLockService.class));
                            }
                        }
                        Intent intent = new Intent(app_lock_voice.this.getApplicationContext(), VoiceLockActivity.class);
                        intent.putExtra(Constants.LOCK, Constants.APP_LOCK);
                        app_lock_voice.this.startActivity(intent);
                        app_lock_voice.this.finish();
                    } else {
                        Log.i("aaaaaaaaaaaaaaa", "checkVoiceLock 6 else" + app_lock_voice.this.checkVoiceLock);
                        SharedPreferences.Editor edit = app_lock_voice.this.context.getSharedPreferences("MyPref", 0).edit();
                        edit.putInt("checkPin", 0);
                        edit.apply();
                        LockReceiver lockReceiver = new LockReceiver();
                        IntentFilter intentFilter = new IntentFilter();
                        intentFilter.addAction("android.intent.action.SCREEN_ON");
                        intentFilter.addAction("android.intent.action.SCREEN_OFF");
                        app_lock_voice.this.registerReceiver(lockReceiver, intentFilter);
                        app_lock_voice.this.finishAffinity();
                    }
                    Toast.makeText(app_lock_voice.this.context, "Password Match", Toast.LENGTH_SHORT).show();
                } else {
                    Log.i("aaaaaaaaaaaaaaa", "checkVoiceLock 7" + app_lock_voice.this.checkVoiceLock);
                    app_lock_voice.this.animation_view_plus.setVisibility(View.GONE);
                    Toast.makeText(app_lock_voice.this.context, "No Match Found", Toast.LENGTH_SHORT).show();
                }
            }
            boolean unused = app_lock_voice.mIslistening = false;
        }

        @Override
        public void onRmsChanged(float f) {
            Log.e("checkData", "rms");
        }
    }
}
