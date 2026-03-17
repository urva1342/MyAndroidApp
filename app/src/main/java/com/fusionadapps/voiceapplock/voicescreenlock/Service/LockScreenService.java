package com.fusionadapps.voiceapplock.voicescreenlock.Service;

import android.animation.ObjectAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.VoicePref;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.AppHelper;
import com.fusionadapps.voiceapplock.voicescreenlock.newLockReceiver;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.IndicatorDots;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockListener;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockView;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.pinlock.Utils;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock.VoiceLockActivity;
import com.takwolf.android.lock9view.Lock9View;

import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class LockScreenService extends Service {
    private static final String KEY_PIN = "pin";
    private static final String PREFERENCES = "pinLock";
    public static final String TAG = "EnterPinActivity";
    public static TextView forgetPassword = null;
    public static ImageView iv_mic = null;
    private static boolean mIslistening = false;
    private static SpeechRecognizer mSpeechRecognizer;
    RelativeLayout voicedesign;
    public static RelativeLayout patterndesign;
    public static RelativeLayout patterndesign_pin;
    public static RelativeLayout patterndesign_pattern;
    public static RelativeLayout patterndesign_time;
    public static RelativeLayout pindesign;
    public static RelativeLayout pindesign_pin;
    public static RelativeLayout pindesign_pattern;
    public static RelativeLayout pindesign_time;
    public static TextView setDate;
    public static TextView setTime;
    private static speechRecognitionListenerJosh speechReconListener;
    public static RelativeLayout timedesign;
    public static RelativeLayout timedesign_pin;
    public static RelativeLayout timedesign_pattern;
    public static RelativeLayout timedesign_time;
    public static TextView tv_Speech_to_text;
    public static String txtData;
    public static String txtVoice;
    String Pinpassword;
    Spinner RecoveryPasscode;
    LinearLayout Save;
    LottieAnimationView animation_view_plus;
    EditText editPassword;
    int flag;
    int flagClock;
    int flagpatternLock;
    int flagpinLock;
    WindowManager.LayoutParams layoutParamsClockLock;
    WindowManager.LayoutParams layoutParamsForgot;
    WindowManager.LayoutParams layoutParamsPatternLock;
    WindowManager.LayoutParams layoutParamsPinLock;
    Lock9View mPatternLockView;
    private PinLockView mPinLockView;
    private PinLockView mTimeLockView;
    MySharedPreference mySharedPreference_VL;
    private View overlayView;
    public String q;
    newLockReceiver receiver;
    TextView textPassword;
    private TextView textView;
    ImageButton imageButton;
    String txtData2;
    View viewClockLock;
    View viewForgot;
    View viewPatternLock;
    View viewPinLock;
    private WindowManager windowManager;
    private WindowManager windowManagerClockLock;
    private WindowManager windowManagerForgot;
    private WindowManager windowManagerPatternLock;
    private WindowManager windowManagerPinLock;
    String[] question = {"Where were you born?", "What is the name of your BFF?", "What is name of your first school?", "What was your childhood nickname?"};
    int checkVoiceLock = 0;
    private String correctPattern = "";
    private int flagForgot = 0;
    private boolean mSetPin = false;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    String txtDataforgotpass;

    private void checkForPinLock() {

    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }


    private boolean isPinLockAdded = false;
    private boolean isPatternLockAdded = false;
    private boolean isTimeLockAdded = false;

    @Override
    public void onCreate() {
        super.onCreate();
        new IntentFilter("android.intent.action.SCREEN_ON");
        this.mySharedPreference_VL = MySharedPreference.getMySharedPreference(this, Constants.PREFS);
        SharedPreferences.Editor edit = getSharedPreferences("MyPref", 0).edit();
        edit.putInt("checkPin", 1);
        edit.apply();
        this.receiver = new newLockReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        registerReceiver(this.receiver, intentFilter);

        this.sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
    }

    @Override
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent != null) {
            PendingIntent activity = PendingIntent.getActivity(getApplicationContext(), 545, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728);
            NotificationManager notificationManager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
            Notification build = new NotificationCompat.Builder(this, "default").setContentTitle("Voice Lock Service Running...").setSmallIcon(R.drawable.title_ic).setAutoCancel(false).setContentIntent(activity).setWhen(System.currentTimeMillis()).setPriority(1).build();
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel notificationChannel = new NotificationChannel("default", "Voice Lock Service Running...", NotificationManager.IMPORTANCE_DEFAULT);
                notificationChannel.setSound(null, null);
                notificationChannel.enableLights(false);
                notificationChannel.setLightColor(-16776961);
                notificationChannel.enableVibration(true);
                notificationManager.createNotificationChannel(notificationChannel);
            }
            if (Build.VERSION.SDK_INT > 29) {
                startForeground(8319, build, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            } else {
                startForeground(8319, build);
            }
            com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference mySharedPreference = new com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference();
            Log.d("checkitemcheck", "onStartCommand: " + mySharedPreference.getcheckservicelock(this));
            Log.d("checkitemcheck", "onStartCommand: " + (mySharedPreference.getcheckservicelock(this) ^ true));
            if (!mySharedPreference.getcheckservicelock(this)) {

                if (AppHelper.Check.equals("Splash")) {

                } else {
                    showOverlay();
                }

            } else {
                new com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference().setcheckservicelock(this, false);
            }
        }
        return Service.START_STICKY;
    }

    @Override
    public void onDestroy() {
        unregisterReceiver();
        super.onDestroy();
    }

    private void unregisterReceiver() {
        try {
            newLockReceiver newlockreceiver = this.receiver;
            if (newlockreceiver != null) {
                unregisterReceiver(newlockreceiver);
                this.receiver = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showOverlay() {
        Log.d("check", "showOverlay: ");
        if (Build.VERSION.SDK_INT < 26) {
            this.flagForgot = 2002;
        } else {
            this.flagForgot = 2038;
        }
        if (getSharedPreferences(Constants.PREFS, 0).getBoolean("AppLockService", false)) {
            startService(new Intent(this, AppLockService.class));
        }
        this.windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, this.flagForgot, 1024, -3);
        Date time2 = Calendar.getInstance().getTime();
        PrintStream printStream = System.out;
        printStream.println("Current time => " + time2);
        new SimpleDateFormat("EEEE", Locale.getDefault()).format(Calendar.getInstance().getTime());
        new SimpleDateFormat("dd MMMM", Locale.getDefault()).format(time2);
        layoutParams.gravity = Gravity.CENTER;
        LayoutInflater layoutInflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View voiceThemePos = setVoiceThemePos();
        this.overlayView = voiceThemePos;
        this.animation_view_plus = (LottieAnimationView) voiceThemePos.findViewById(R.id.animation_view_plus);
        iv_mic = (ImageView) this.overlayView.findViewById(R.id.iv_mic);
        tv_Speech_to_text = (TextView) this.overlayView.findViewById(R.id.tv_speech_to_text);

        forgetPassword = (TextView) this.overlayView.findViewById(R.id.ForgetPassword);
        pindesign = (RelativeLayout) this.overlayView.findViewById(R.id.pindesign);
        patterndesign = (RelativeLayout) this.overlayView.findViewById(R.id.patterndesign);
        timedesign = (RelativeLayout) this.overlayView.findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) this.overlayView.findViewById(R.id.voicedesign);
        setDate = (TextView) this.overlayView.findViewById(R.id.setDate);
        setDate.setText(new SimpleDateFormat("E, dd LLL").format(new Date()));
        setTime = (TextView) this.overlayView.findViewById(R.id.setTime);
        setTime.setText(new SimpleDateFormat("hh:mm aaa").format(new Date()));
        iv_mic.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.SetMic(view);
            }
        });
        pindesign.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.SetPin(view);
            }
        });
        patterndesign.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.SetPattern(view);
            }
        });
        timedesign.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.SetTimer(view);
            }
        });
        forgetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.SetForgetPass(view);
            }
        });

        this.sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);

        if (getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "").equals("")) {
            pindesign.setVisibility(View.GONE);
        } else {
            pindesign.setVisibility(View.VISIBLE);
        }
        if (getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "").equals("")) {
            patterndesign.setVisibility(View.GONE);
        } else {
            patterndesign.setVisibility(View.VISIBLE);
        }
        SharedPreferences sharedPreferences = getSharedPreferences("CurrentTime", 0);
        String string = sharedPreferences.getString("24Format", "");
        String string2 = sharedPreferences.getString("12Format", "");
        if (!string.equals("")) {
            timedesign.setVisibility(View.VISIBLE);
        } else if (!string2.equals("")) {
            timedesign.setVisibility(View.VISIBLE);
        } else {
            timedesign.setVisibility(View.GONE);
        }
        try {
            this.windowManager.addView(this.overlayView, layoutParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
        new com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference().setcheckservicelock(this, true);
    }

    public void SetMic(View view) {
        setIv_mic();
    }

    public void SetPin(View view) {
        setPin();
    }

    public void SetPattern(View view) {

        setPattern();
    }

    public void SetTimer(View view) {

        setCTime();
    }

    public void SetForgetPass(View view) {
        setForgetPassword();
    }

    public void removeOverlay() {
        if (this.overlayView == null || this.windowManager == null) {
            return;
        }
        try {
            newLockReceiver.checks = false;
            new com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference().setcheckservicelock(this, false);
            this.windowManager.removeView(this.overlayView);
            Log.d("checklogs", "removeOverlay: ");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            Log.d("checklogs", "removeOverlay: " + e);
        } catch (Exception e2) {
            e2.printStackTrace();
            Log.d("checklogs", "removeOverlay: " + e2);
        }
    }

    private void setCTime() {
        SharedPreferences sharedPreferences = getSharedPreferences("CurrentTime", 0);
        String string = sharedPreferences.getString("24Format", "");
        String string2 = sharedPreferences.getString("12Format", "");
        if (!string.equals("")) {
            timedesign.setClickable(true);
            setCurrentTimePass();
        } else if (!string2.equals("")) {
            timedesign.setClickable(true);
            setCurrentTimePass();
        } else {
            timedesign.setClickable(false);
        }
    }

    private void setIv_mic() {
        this.animation_view_plus.setVisibility(View.VISIBLE);

        String lang = VoicePref.get(this);

        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.putExtra("android.speech.extra.LANGUAGE_PREFERENCE", lang);
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("calling_package", getPackageName());
        intent.putExtra("android.speech.extra.MAX_RESULTS", 1);
        mSpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        LockScreenService.speechRecognitionListenerJosh speechrecognitionlistenerjosh = new speechRecognitionListenerJosh();
        speechReconListener = speechrecognitionlistenerjosh;
        mSpeechRecognizer.setRecognitionListener(speechrecognitionlistenerjosh);
        mSpeechRecognizer.startListening(intent);
    }

    public void setForgetPassword() {

        SharedPreferences sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        this.txtDataforgotpass = getSharedPreferences("mypref", 0).getString("passwordapp", "");

        if (Build.VERSION.SDK_INT < 26) {
            this.flagForgot = 2002;
        } else {
            this.flagForgot = 2038;
        }
        try {
            this.windowManagerForgot = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
            this.layoutParamsForgot = new WindowManager.LayoutParams(-1, -1, this.flagForgot, 1024, -3);
            View inflate = LayoutInflater.from(getApplicationContext()).inflate(R.layout.activity_forget_password, (ViewGroup) null);
            this.viewForgot = inflate;
            this.windowManagerForgot.addView(inflate, this.layoutParamsForgot);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.editPassword = (EditText) this.viewForgot.findViewById(R.id.editPassword);
        this.Save = (LinearLayout) this.viewForgot.findViewById(R.id.save);
        this.RecoveryPasscode = (Spinner) this.viewForgot.findViewById(R.id.RecoveryPassword);
//        final SharedPreferences sharedPreferences = getSharedPreferences("mypref", 0);
        this.txtData2 = getSharedPreferences("mypref", 0).getString("passwordapp", "");
        Log.d("GetPassword:", "" + this.txtData2);
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, (int) R.layout.simple_spinner_item, this.question);
        arrayAdapter.setDropDownViewResource(17367049);
        this.RecoveryPasscode.setAdapter((SpinnerAdapter) arrayAdapter);
        this.Save.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.SavePass(sharedPreferences, editor, view);
            }
        });
        this.RecoveryPasscode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
                LockScreenService lockScreenService = LockScreenService.this;
                lockScreenService.q = lockScreenService.question[i];
                Toast.makeText(LockScreenService.this.getApplicationContext(), LockScreenService.this.question[i], Toast.LENGTH_LONG).show();
            }
        });
        ((ImageView) this.viewForgot.findViewById(R.id.back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.ForPass(view);
            }
        });
    }

    public void SavePass(SharedPreferences sharedPreferences, SharedPreferences.Editor editor, View view) {
        SharedPreferences.Editor edit = getApplicationContext().getSharedPreferences("MyPref", 0).edit();
        edit.putInt("checkPin", 0);
        edit.apply();
        String obj = this.editPassword.getText().toString();
        this.txtData2 = getSharedPreferences("mypref", 0).getString("passwordapp", "");
        Log.d("GetPassword:", "" + this.txtData2);
        Log.d("GetPassword:", "" + obj);
        int i = sharedPreferences.getInt("qindex", 0);
        Log.d("GetPassword:", "" + txtData);
        Log.d("GetPassword:", "" + getSharedPreferences("mypref", 0).getString("passwordapp", ""));
        if (this.question[i].equalsIgnoreCase(this.q)) {
            if (this.txtData2.equals(obj)) {
                SharedPreferences.Editor edit2 = getSharedPreferences("mypref", 0).edit();
                try {
                    edit2.remove("checkclick");
//                    editor.remove(Constants.PATTERN_PASSWORD);
                    MySharedPreference.getMySharedPreference(this, Constants.PREFS).setVoiceLockService(false);
                    edit2.apply();
                    clearSharedPreferences();
                    Toast.makeText(getApplicationContext(), "Password Match", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.d("GetPassword:", "setForgetPassword: " + e);
                    e.printStackTrace();
                }
                Intent intent = new Intent(getApplicationContext(), AppLockActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra("forgot", true);
                startActivity(intent);
                removeOverlay();
                this.windowManagerForgot.removeView(this.viewForgot);
                return;
            }
            this.editPassword.setError("No Match Found");
            Toast.makeText(getApplicationContext(), "No Match Found", Toast.LENGTH_SHORT).show();
            return;
        }
        this.editPassword.setError("Question No Match,Please select valid question");
        Toast.makeText(getApplicationContext(), "Question No Match,Please select valid question", Toast.LENGTH_SHORT).show();
    }

    public void ForPass(View view) {
        try {
            this.windowManagerForgot.removeView(this.viewForgot);
            this.windowManager.addView(this.overlayView, this.layoutParamsForgot);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearSharedPreferences() {
        stopService(new Intent(this, LockScreenService.class));
        SharedPreferences.Editor edit = getSharedPreferences(Constants.MyPREFERENCES, 0).edit();
        edit.remove(Constants.VOICE_PASSWORD);
        edit.apply();
        SharedPreferences.Editor edit2 = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).edit();
        edit2.remove(Constants.PATTERN_PASSWORD);
        edit2.apply();
        SharedPreferences.Editor edit3 = getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit();
        edit3.remove(Constants.PIN_PASSWORD);
        edit3.apply();
        SharedPreferences.Editor edit4 = getSharedPreferences("CurrentTime", 0).edit();
        edit4.clear();
        edit4.apply();
    }

    private void setPin() {
        SharedPreferences.Editor edit = getApplicationContext().getSharedPreferences("MyPref", 0).edit();
        edit.putInt("checkPin", 0);
        edit.apply();
        if (getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "").equals("")) {
            return;
        }
        if (Build.VERSION.SDK_INT < 26) {
            this.flagpinLock = 2002;
        } else {
            this.flagpinLock = 2038;
        }

        this.windowManagerPinLock = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        this.layoutParamsPinLock = new WindowManager.LayoutParams(-1, -1, this.flagpinLock, 1024, -3);
        View pinThemePos = setPinThemePos();
        this.viewPinLock = pinThemePos;
        if (pinThemePos == null) {
            try {
                this.viewPinLock = LayoutInflater.from(getApplicationContext()).inflate(R.layout.activity_pin_lock, (ViewGroup) null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        try {
            if (this.viewClockLock !=null){
                try {
                    if (this.viewClockLock.getWindowToken() != null || this.overlayView.getWindowToken() != null) {
                        try {
                            this.windowManagerClockLock.removeView(this.viewClockLock);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            if (this.viewPatternLock != null){
                try {
                    if (this.viewPatternLock.getWindowToken() != null || this.overlayView.getWindowToken() != null) {
                        try {
                            this.windowManagerPatternLock.removeView(this.viewPatternLock);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

            }

        } catch (Exception e) {

        }


        this.windowManagerPinLock.addView(this.viewPinLock, this.layoutParamsPinLock);
        isPinLockAdded = true;
        pindesign_pin = (RelativeLayout) this.viewPinLock.findViewById(R.id.pindesign);
        patterndesign_pin = (RelativeLayout) this.viewPinLock.findViewById(R.id.patterndesign);
        timedesign_pin = (RelativeLayout) this.viewPinLock.findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) this.viewPinLock.findViewById(R.id.voicedesign);

        pindesign_pin.setVisibility(View.GONE);
        if (getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "").equals("")) {
            patterndesign_pin.setVisibility(View.GONE);
        } else {
            patterndesign_pin.setVisibility(View.VISIBLE);
        }
        SharedPreferences sharedPreferences = getSharedPreferences("CurrentTime", 0);
        String string = sharedPreferences.getString("24Format", "");
        String string2 = sharedPreferences.getString("12Format", "");
        if (!string.equals("")) {
            timedesign_pin.setVisibility(View.VISIBLE);
        } else if (!string2.equals("")) {
            timedesign_pin.setVisibility(View.VISIBLE);
        } else {
            timedesign_pin.setVisibility(View.GONE);
        }

        patterndesign_pin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LockScreenService.this.SetPattern(v);
            }
        });

        timedesign_pin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LockScreenService.this.SetTimer(v);
            }
        });

        voicedesign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LockScreenService.this.Voice_lock_Screen(v);
            }
        });

        this.textView = (TextView) this.viewPinLock.findViewById(R.id.textView);
        this.mPinLockView = (PinLockView) this.viewPinLock.findViewById(R.id.pin_lock_view);
        this.imageButton = (ImageButton) this.viewPinLock.findViewById(R.id.iv_back);
        IndicatorDots indicatorDots = (IndicatorDots) this.viewPinLock.findViewById(R.id.indicator_dots);
        this.mSetPin = false;

        PinLockListener pinLockListener = new PinLockListener() {
            @Override
            public void onComplete(String str) {
                LockScreenService.this.checkPinLock(str);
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
        this.mPinLockView.attachIndicatorDots(indicatorDots);
        this.mPinLockView.setPinLockListener(pinLockListener);
        this.mPinLockView.setPinLength(4);
        indicatorDots.setIndicatorType(0);

        checkForPinLock();
        imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LockScreenService.this.Voice_lock_Screen(view);
            }
        });
    }

    public void Voice_lock_Screen(View view) {
        if (this.viewPinLock.getWindowToken() == null && this.overlayView.getWindowToken() == null) {
            return;
        }
        try {
            this.windowManagerPinLock.removeView(this.viewPinLock);
            isPinLockAdded = false;
            this.windowManager.addView(this.overlayView, this.layoutParamsPinLock);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getPinLockFromSharedPreferences() {
        return getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "");
    }

    public void checkPinLock(String str) {
        getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        Log.d("checkpass", "checkPinLock: " + str);
        Log.d("checkpass", "checkPinLock: " + getPinLockFromSharedPreferences());
        if (Utils.sha256(str).equals(getPinLockFromSharedPreferences())) {
            if (this.viewPinLock.getWindowToken() != null || this.overlayView.getWindowToken() != null) {
                try {
                    this.windowManagerPinLock.removeView(this.viewPinLock);
                    isPinLockAdded = false;
                    removeOverlay();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            removeOverlay();
            return;
        }
        shakePin();
        this.textView.setText(getString(R.string.pinlock_wrongpin));
        this.mPinLockView.resetPinLockView();
    }

    private void shakePin() {
        ObjectAnimator.ofFloat(this.mPinLockView, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f).setDuration(1000L).start();
    }

    private void setPattern() {
        SharedPreferences.Editor edit = getApplicationContext().getSharedPreferences("MyPref", 0).edit();
        edit.putInt("checkPin", 0);
        edit.apply();
        if (getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "").equals("")) {
            return;
        }
        if (Build.VERSION.SDK_INT < 26) {
            this.flagpatternLock = 2002;
        } else {
            this.flagpatternLock = 2038;
        }

        this.windowManagerPatternLock = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        this.layoutParamsPatternLock = new WindowManager.LayoutParams(-1, -1, this.flagpatternLock, 1024, -3);
        View patternThemePos = setPatternThemePos();
        this.viewPatternLock = patternThemePos;
        if (patternThemePos == null) {
            try {
                this.viewPatternLock = LayoutInflater.from(getApplicationContext()).inflate(R.layout.activity_pattern_lock, (ViewGroup) null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (this.viewClockLock !=null){
            try {
                if (this.viewClockLock.getWindowToken() != null || this.overlayView.getWindowToken() != null) {
                    try {
                        this.windowManagerClockLock.removeView(this.viewClockLock);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }

        if (this.viewPinLock !=null ){
            try {
                if (this.viewPinLock.getWindowToken() == null && this.overlayView.getWindowToken() == null) {
                    return;
                }
                try {
                    this.windowManagerPinLock.removeView(this.viewPinLock);
                    isPinLockAdded = false;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }

        pindesign_pattern = (RelativeLayout) this.viewPatternLock.findViewById(R.id.pindesign);
        patterndesign_pattern = (RelativeLayout) this.viewPatternLock.findViewById(R.id.patterndesign);
        timedesign_pattern = (RelativeLayout) this.viewPatternLock.findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) this.viewPatternLock.findViewById(R.id.voicedesign);

        if (getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "").equals("")) {
            pindesign_pattern.setVisibility(View.GONE);
        } else {
            pindesign_pattern.setVisibility(View.VISIBLE);
        }
        patterndesign_pattern.setVisibility(View.GONE);

        SharedPreferences sharedPreferences = getSharedPreferences("CurrentTime", 0);
        String string = sharedPreferences.getString("24Format", "");
        String string2 = sharedPreferences.getString("12Format", "");
        if (!string.equals("")) {
            timedesign_pattern.setVisibility(View.VISIBLE);
        } else if (!string2.equals("")) {
            timedesign_pattern.setVisibility(View.VISIBLE);
        } else {
            timedesign_pattern.setVisibility(View.GONE);
        }

        pindesign_pattern.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SetPin(v);
            }
        });

        timedesign_pattern.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LockScreenService.this.SetTimer(v);
            }
        });

        voicedesign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LockScreenService.this.Voice_Pattern(v);

            }
        });

        this.windowManagerPatternLock.addView(this.viewPatternLock, this.layoutParamsPatternLock);
        isPatternLockAdded = true;
        this.mPatternLockView = (Lock9View) this.viewPatternLock.findViewById(R.id.lock_view_circle);
        this.textPassword = (TextView) this.viewPatternLock.findViewById(R.id.textPassword);
        this.imageButton = (ImageButton) this.viewPatternLock.findViewById(R.id.iv_back);
        this.textPassword.setText("Draw Your Pattern");
        this.Pinpassword = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "");
        Log.d("pass", "" + this.Pinpassword);
        this.mPatternLockView.setGestureCallback(new Lock9View.GestureCallback() {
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

                LockScreenService.this.PatternMatch(patternString);
            }
        });
    }

    public void PatternMatch(String str) {
        String string = getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        if (this.Pinpassword.matches(str)) {
            if (string.equals("RecoveryClick")) {
                if (this.viewPatternLock.getWindowToken() != null || this.overlayView.getWindowToken() != null) {
                    try {
                        removeOverlay();
                        this.windowManagerPatternLock.removeView(this.viewPatternLock);
                        isPatternLockAdded = false;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                removeOverlay();
            } else {
                if (this.viewPatternLock.getWindowToken() != null || this.overlayView.getWindowToken() != null) {
                    try {
                        removeOverlay();
                        this.windowManagerPatternLock.removeView(this.viewPatternLock);
                        isPatternLockAdded = false;
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                }
                removeOverlay();
            }
            Toast.makeText(getApplicationContext(), "Success : Pattern Match", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Wrong Password", Toast.LENGTH_SHORT).show();
    }

    public void Voice_Pattern(View view) {
        if (this.viewPatternLock.getWindowToken() != null) {
            try {
                this.windowManagerPatternLock.removeView(this.viewPatternLock);
                isPatternLockAdded = false;
                this.windowManager.addView(this.overlayView, this.layoutParamsPatternLock);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void setCurrentTimePass() {
        SharedPreferences.Editor edit = getSharedPreferences("MyPref", 0).edit();
        edit.putInt("checkPin", 0);
        edit.apply();
        if (Build.VERSION.SDK_INT < 26) {
            this.flagClock = 2002;
        } else {
            this.flagClock = 2038;
        }

        this.windowManagerClockLock = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        this.layoutParamsClockLock = new WindowManager.LayoutParams(-1, -1, this.flagClock, 1024, -3);
        View pinThemePos = setPinThemePos();
        this.viewClockLock = pinThemePos;
        if (pinThemePos == null) {
            try {
                this.viewClockLock = LayoutInflater.from(this).inflate(R.layout.activity_set_current_time_password, (ViewGroup) null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (this.viewPatternLock != null){
            try {
                if (this.viewPatternLock.getWindowToken() != null || this.overlayView.getWindowToken() != null) {
                    try {
                        this.windowManagerPatternLock.removeView(this.viewPatternLock);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        if (this.viewPinLock !=null ){
            try {
                if (this.viewPinLock.getWindowToken() == null && this.overlayView.getWindowToken() == null) {
                    return;
                }
                try {
                    this.windowManagerPinLock.removeView(this.viewPinLock);
                    isPinLockAdded = false;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }

        pindesign_time = (RelativeLayout) this.viewClockLock.findViewById(R.id.pindesign);
        patterndesign_time = (RelativeLayout) this.viewClockLock.findViewById(R.id.patterndesign);
        timedesign_time = (RelativeLayout) this.viewClockLock.findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) this.viewClockLock.findViewById(R.id.voicedesign);

        if (getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "").equals("")) {
            pindesign_time.setVisibility(View.GONE);
        } else {
            pindesign_time.setVisibility(View.VISIBLE);
        }
        if (getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "").equals("")) {
            patterndesign_time.setVisibility(View.GONE);
        } else {
            patterndesign_time.setVisibility(View.VISIBLE);
        }

        timedesign_time.setVisibility(View.GONE);

        pindesign_time.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SetPin(v);
            }
        });
        patterndesign_time.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LockScreenService.this.SetPattern(v);
            }
        });

        voicedesign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (viewClockLock.getWindowToken() != null) {
                    try {
                        windowManagerClockLock.removeView(viewClockLock);
                        isTimeLockAdded = false;

                        windowManager.addView(overlayView, layoutParamsClockLock);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        this.windowManagerClockLock.addView(this.viewClockLock, this.layoutParamsClockLock);
        isTimeLockAdded = true;
        this.textView = (TextView) this.viewClockLock.findViewById(R.id.textView);
        ImageButton imageButton = (ImageButton) this.viewClockLock.findViewById(R.id.iv_back);
        this.mTimeLockView = (PinLockView) this.viewClockLock.findViewById(R.id.pin_lock_view);
        IndicatorDots indicatorDots = (IndicatorDots) this.viewClockLock.findViewById(R.id.indicator_dots);
        PinLockListener pinLockListener = new PinLockListener() {
            @Override
            public void onComplete(String str) {
                LockScreenService.this.checkPin2(str);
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
        this.mTimeLockView.attachIndicatorDots(indicatorDots);
        this.mTimeLockView.setPinLockListener(pinLockListener);
        this.mTimeLockView.setPinLength(4);
        indicatorDots.setIndicatorType(0);
    }

    public void checkPin2(String str) {
        String format = new SimpleDateFormat("HHmm", Locale.getDefault()).format(new Date());
        String format2 = new SimpleDateFormat("hhmm", Locale.getDefault()).format(new Date());
        Log.d("12345679878976132164", "checkPin2:pin " + str);
        Log.d("12345679878976132164", "checkPin2:currentTimes " + format2);
        Log.d("12345679878976132164", "checkPin2:currentTime " + format);
        if (str.equals(format2) || str.equals(format)) {
            removeOverlay();
            this.windowManagerClockLock.removeView(this.viewClockLock);
            isTimeLockAdded = false;

            return;
        }
        shakePin();
        this.textView.setText(getString(R.string.pinlock_wrongpin));
        this.mTimeLockView.resetPinLockView();
    }

    public View setVoiceThemePos() {
        int i = getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1);
        Log.d("position", "" + i);

        Toast.makeText(this, "service", Toast.LENGTH_SHORT).show();

        switch (i) {
            case 0:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.abstract_theme_voice, (ViewGroup) null);
            case 1:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.beach_theme_voice, (ViewGroup) null);
            case 2:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.candy_theme_voice, (ViewGroup) null);
            case 3:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.holloween_theme_voice, (ViewGroup) null);
            case 4:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.honey_theme_voice, (ViewGroup) null);

            default:

                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.activity_set_voice_lock_password, (ViewGroup) null);
        }
    }

    public View setPinThemePos() {

        Toast.makeText(this, "service", Toast.LENGTH_SHORT).show();

        switch (getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1)) {
            case 0:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.abstract_theme_pin, (ViewGroup) null);
            case 1:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.beach_theme_pin, (ViewGroup) null);
            case 2:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.candy_theme_pin, (ViewGroup) null);
            case 3:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.holloween_theme_pin, (ViewGroup) null);
            case 4:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.honey_theme_pin, (ViewGroup) null);

            default:
                return null;
        }
    }

    public View setPatternThemePos() {
        switch (getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1)) {
            case 0:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.abstract_theme_pattern, (ViewGroup) null);
            case 1:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.beach_theme_pattern, (ViewGroup) null);
            case 2:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.candy_theme_pattern, (ViewGroup) null);
            case 3:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.holloween_theme_pattern, (ViewGroup) null);
            case 4:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.honey_theme_pattern, (ViewGroup) null);
            default:
                return null;
        }
    }

    public class speechRecognitionListenerJosh implements RecognitionListener {
        private speechRecognitionListenerJosh() {
        }

        @Override
        public void onBeginningOfSpeech() {
            boolean unused = LockScreenService.mIslistening = true;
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
            boolean unused = LockScreenService.mIslistening = false;
            String num = Integer.toString(i);
            Log.e("checkData", "error" + num);
            Toast.makeText(LockScreenService.this, "Please try again...", Toast.LENGTH_SHORT).show();
            LockScreenService.this.animation_view_plus.setVisibility(View.GONE);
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
                LockScreenService.this.animation_view_plus.setVisibility(View.GONE);
                String string = LockScreenService.this.getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
                LockScreenService.tv_Speech_to_text.setText((CharSequence) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0));
                Log.i("Text:", "" + ((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0)));
                LockScreenService.txtVoice = LockScreenService.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");;
                Log.i("voice", "" + LockScreenService.txtVoice);
                if (LockScreenService.txtVoice.equalsIgnoreCase((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0))) {
                    if (string.equalsIgnoreCase("RecoveryClick")) {
                        LockScreenService.this.animation_view_plus.setVisibility(View.GONE);
                        if (LockScreenService.this.overlayView.getWindowToken() != null) {
                            try {
                                LockScreenService.this.removeOverlay();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        LockScreenService.this.removeOverlay();
                    } else {
                        LockScreenService.this.animation_view_plus.setVisibility(View.GONE);
                        if (LockScreenService.this.overlayView.getWindowToken() != null) {
                            try {
                                LockScreenService.this.removeOverlay();
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }
                        if (LockScreenService.this.checkVoiceLock == 1) {
                            String string2 = LockScreenService.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");

                            Toast.makeText(LockScreenService.this, "strat VoiceLockActivity.class", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(LockScreenService.this.getApplicationContext(), VoiceLockActivity.class);
                            intent.putExtra(Constants.LOCK, Constants.VOICE_LOCK);
                            LockScreenService.this.getApplicationContext().startActivity(intent);
                            LockScreenService.this.removeOverlay();
                        } else {
                            SharedPreferences.Editor edit = LockScreenService.this.getApplicationContext().getSharedPreferences("MyPref", 0).edit();
                            edit.putInt("checkPin", 0);
                            edit.apply();
                        }
                        LockScreenService.this.removeOverlay();
                        Toast.makeText(LockScreenService.this.getApplicationContext(), "Password Match", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    LockScreenService.this.animation_view_plus.setVisibility(View.GONE);
                    Toast.makeText(LockScreenService.this.getApplicationContext(), "No Match Found", Toast.LENGTH_SHORT).show();
                }
            }
            boolean unused = LockScreenService.mIslistening = false;
        }

        @Override
        public void onRmsChanged(float f) {
            Log.e("checkData", "rms");
        }
    }

}
