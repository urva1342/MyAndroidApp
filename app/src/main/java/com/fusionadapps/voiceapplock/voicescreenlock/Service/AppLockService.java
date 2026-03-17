package com.fusionadapps.voiceapplock.voicescreenlock.Service;

import android.animation.ObjectAnimator;
import android.app.ActivityManager;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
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

import bot.box.appusage.contract.UsageContracts;
import bot.box.appusage.handler.Monitor;
import bot.box.appusage.model.AppData;
import bot.box.appusage.utils.DurationRange;

import com.airbnb.lottie.LottieAnimationView;
import com.fusionadapps.voiceapplock.voicescreenlock.LockReceiver;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.VoicePref;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.NotificationUtil;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.IndicatorDots;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockListener;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockView;

import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.Applockscreen.app_lock_voice;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.DBHelper;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.DB_Model;

import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.pinlock.Utils;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock.VoiceLockActivity;
import com.takwolf.android.lock9view.Lock9View;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.TreeMap;

public class AppLockService extends Service implements UsageContracts.View, AdapterView.OnItemSelectedListener {

    public static final String TAG = "EnterPinActivity";
    public static AppStartWatchThread mAppStartWatchThread = null;
    private static boolean mIslistening = false;
    private static SpeechRecognizer mSpeechRecognizer;
    private static speechRecognitionListenerJosh speechReconListener;
    String Pinpasswordpettern;
    Spinner RecoveryPasscode;
    LinearLayout Save;
    LottieAnimationView animation_view_plus;
    String checkVoice;
    Context context;
    DBHelper db;
    EditText editPassword;
    SharedPreferences.Editor editor;
    SharedPreferences.Editor editorpin;
    public TextView forgetPassword;
    FrameLayout frameLayout;
    LayoutInflater inflater;
    public ImageView iv_mic;
    private Handler mHandler;
    private PinLockView mPinLockView;
    private PinLockView mPinLockViewpin;
    private UsageStatsManager mUsageStatsManager;
    private View overlayView;
    public ImageButton pattern;
    Lock9View patternLockpettern;
    public RelativeLayout patterndesign;
    public ImageButton pin;
    public RelativeLayout pindesign;
    public String q;
    public TextView setDate;
    public TextView setTime;
    MySharedPreference sharedPreference;
    SharedPreferences sharedPreferences;
    SharedPreferences sharedPreferencespettern;
    SharedPreferences sharedPreferencespin;
    private TextView textView;
    private TextView textViewpin;
    public RelativeLayout timedesign;
    public ImageButton timer;
    String topPackageName;
    public TextView tv_Speech_to_text;
    public String txtData;
    String txtDataforgotpass;
    public String txtVoice;
    private UsageStatsManager usm;
    private WindowManager windowManager;
    long time = System.currentTimeMillis();
    int checkVoiceLock = 0;
    boolean checks = false;
    String[] question = {"Where were you born?", "What is the name of your BFF?", "What is name of your first school?", "What was your childhood nickname?"};
    private List<AppData> appDataList = new ArrayList();
    private int flagForgot = 0;
    private boolean mSetPin = false;
    private String mFirstPin = "";
    private final Runnable lockerService = new Runnable() {
        @Override
        public void run() {
            ArrayList<DB_Model> data = AppLockService.this.db.getData();
            UsageEvents queryEvents = AppLockService.this.usm.queryEvents(System.currentTimeMillis() - 500, System.currentTimeMillis());
            UsageEvents.Event event = new UsageEvents.Event();
            while (queryEvents.hasNextEvent()) {
                queryEvents.getNextEvent(event);
                Log.e("USM", event.getPackageName());
                if (event.getEventType() == 1 && !event.getClassName().equals("com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.Applockscreen")) {
                    Log.e("USM", event.getPackageName() + " Resumed.");
                    for (int i = 0; i < data.size(); i++) {
                        if (data.get(i).getP_name().contains(event.getPackageName())) {
                            if (!data.get(i).getCheck().equals("1")) {

                                Toast.makeText(getApplicationContext(), ""+event.getPackageName(), Toast.LENGTH_SHORT).show();

                                AppLockService.this.db.updateData(data.get(i).getId().intValue(), "1");
                                Intent intent = new Intent(AppLockService.this.getApplicationContext(), app_lock_voice.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                                intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
                                intent.putExtra("voiceapplock", Constants.LOCK);
                                AppLockService.this.startActivity(intent);
                            }
                        } else {
                            Log.d("USM ", AppLockService.this.checks + " else   " + i + "     " + event.getPackageName());

                            if (!event.getPackageName().equals("com.fusionadapps.voiceapplock.voicescreenlock")) {
                                AppLockService.this.checks = false;
                                AppLockService.this.db.updateData(data.get(i).getId().intValue(), "0");
                            }
                        }
                    }
                }
            }
            AppLockService.this.mHandler.postDelayed(AppLockService.this.lockerService, 500L);
        }
    };

    private void checkForFontpin() {
    }

    @Override
    public void hideProgress() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {
    }

    @Override
    public void showProgress() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        this.context = getApplicationContext();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationUtil.createNotification(this, "VOICE-AppLock", "AppLock Service running in background");
        }
        this.frameLayout = new FrameLayout(this) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent keyEvent) {
                if (keyEvent.getKeyCode() == 4) {
                    Log.d("checkcheck", "dispatchKeyEvent: " + keyEvent.getKeyCode());
                    return true;
                }
                return super.dispatchKeyEvent(keyEvent);
            }
        };
        this.usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        this.db = new DBHelper(this.context);
        this.sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        this.mUsageStatsManager = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        Log.d("service:", "onCreate: Service");
        AppStartWatchThread appStartWatchThread = new AppStartWatchThread();
        mAppStartWatchThread = appStartWatchThread;
        appStartWatchThread.start();
        Handler handler = new Handler(Looper.getMainLooper());
        this.mHandler = handler;
        handler.post(this.lockerService);
    }

    @Override
    public void getUsageData(List<AppData> list, long j, int i) {
        this.appDataList = list;
        Log.e("checkMethod", "running");
        if (Build.VERSION.SDK_INT >= 24) {
            checkIfNeedProtection();
        }
    }

    private void checkIfNeedProtection() {
        UsageStatsManager usageStatsManager = this.mUsageStatsManager;
        long j = this.time;
        List<UsageStats> queryUsageStats = usageStatsManager.queryUsageStats(4, j - 200000, j);
        TreeMap treeMap = new TreeMap();
        for (UsageStats usageStats : queryUsageStats) {
            treeMap.put(Long.valueOf(usageStats.getLastTimeUsed()), usageStats);
        }
        Intent intent = new Intent("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.HOME");
        String str = getPackageManager().resolveActivity(intent, 65536).activityInfo.packageName;
        Log.e("checkData1", "checkData1" + str);
        if (str.contains("oneplus")) {
            this.topPackageName = ((ActivityManager) getSystemService(Context.ACTIVITY_SERVICE)).getRunningTasks(1).get(0).topActivity.getPackageName();
        }
        this.topPackageName = ((UsageStats) treeMap.get(treeMap.lastKey())).getPackageName();
        if (getSharedPreferences("applockservice", 0).getString("pkg", "No").equals(this.topPackageName)) {
            return;
        }
        SharedPreferences.Editor edit = getSharedPreferences("applockservice", 0).edit();
        edit.putString("pkg", this.topPackageName);
        edit.apply();
    }

    public void appLock() {
        MySharedPreference mySharedPreference = new MySharedPreference();
        this.sharedPreference = mySharedPreference;
        String.valueOf(mySharedPreference.getLocked(getApplicationContext()));
        new ArrayList();
        this.db.getData();
    }

    private void showOverlay() {
        Log.d("check", "showOverlay: ");
        if (Build.VERSION.SDK_INT < 26) {
            this.flagForgot = 2002;
        } else {
            this.flagForgot = 2038;
        }
        this.windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, this.flagForgot, 1032, -3);
        layoutParams.gravity = Gravity.CENTER;
        this.inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.overlayView = setVoiceThemePos();
        setThemePos();
        initDefine();
        this.windowManager.addView(this.overlayView, layoutParams);
    }

    private void initDefine() {
        this.animation_view_plus = (LottieAnimationView) this.overlayView.findViewById(R.id.animation_view_plus);
        this.iv_mic = (ImageView) this.overlayView.findViewById(R.id.iv_mic);
        this.tv_Speech_to_text = (TextView) this.overlayView.findViewById(R.id.tv_speech_to_text);
        this.pin = (ImageButton) this.overlayView.findViewById(R.id.pin);
        this.pattern = (ImageButton) this.overlayView.findViewById(R.id.pattern);
        this.timer = (ImageButton) this.overlayView.findViewById(R.id.time);
        this.forgetPassword = (TextView) this.overlayView.findViewById(R.id.ForgetPassword);
        this.pindesign = (RelativeLayout) this.overlayView.findViewById(R.id.pindesign);
        this.patterndesign = (RelativeLayout) this.overlayView.findViewById(R.id.patterndesign);
        this.timedesign = (RelativeLayout) this.overlayView.findViewById(R.id.timedesign);
        this.setDate = (TextView) this.overlayView.findViewById(R.id.setDate);
        this.setDate.setText(new SimpleDateFormat("E, dd LLL").format(new Date()));
        this.setTime = (TextView) this.overlayView.findViewById(R.id.setTime);
        this.setTime.setText(new SimpleDateFormat("hh:mm aaa").format(new Date()));
        this.iv_mic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AppLockService.this.MicClick(view);
            }
        });
        ((ImageView) this.overlayView.findViewById(R.id.close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });
        this.timer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AppLockService.this.TimerClick(view);
            }
        });
        this.pin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AppLockService.this.SetPin(view);
            }
        });
        this.pattern.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AppLockService.this.SetPattern(view);
            }
        });
        this.forgetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AppLockService.this.SetForgotPass(view);
            }
        });
        buttonVisibility();
    }

    public void MicClick(View view) {
        setIv_mic();
    }

    public void TimerClick(View view) {
        showtimepassword();
    }

    public void SetPin(View view) {
        showpinpassword();
    }

    public void SetPattern(View view) {
        showpettern();
    }

    public void SetForgotPass(View view) {
        forgotpass();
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
        intent.putExtra("android.speech.extra.LANGUAGE_PREFERENCE", lang);
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("calling_package", getPackageName());
        intent.putExtra("android.speech.extra.MAX_RESULTS", 1);
        mSpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognitionListenerJosh speechrecognitionlistenerjosh = new speechRecognitionListenerJosh();
        speechReconListener = speechrecognitionlistenerjosh;
        mSpeechRecognizer.setRecognitionListener(speechrecognitionlistenerjosh);
        mSpeechRecognizer.startListening(intent);
    }

    public void removeOverlay() {
        WindowManager windowManager;
        View view = this.overlayView;
        if (view == null || (windowManager = this.windowManager) == null) {
            return;
        }
        try {
            windowManager.removeView(view);
            this.checks = false;
            Log.d("checklogs", "removeOverlay: ");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            Log.d("checklogs", "removeOverlay: " + e);
        } catch (Exception e2) {
            e2.printStackTrace();
            Log.d("checklogs", "removeOverlay: " + e2);
        }
    }

    @Override
    public void onTaskRemoved(Intent intent) {
        Log.e("Service_started", "Service again started....");
        startService(new Intent(this, AppLockService.class));
    }

    @Override
    public void onDestroy() {
        Log.d("rb", "onDestroy: service");
        super.onDestroy();
        mAppStartWatchThread.interrupt();
        stopSelf();
    }

    private void showtimepassword() {
        final RelativeLayout relativeLayout = (RelativeLayout) this.overlayView.findViewById(R.id.mainlayout);
        final RelativeLayout relativeLayout2 = (RelativeLayout) this.overlayView.findViewById(R.id.timelayout);
        relativeLayout.setVisibility(View.GONE);
        relativeLayout2.setVisibility(View.VISIBLE);
        ((ImageView) this.overlayView.findViewById(R.id.iv_back)).setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                relativeLayout.setVisibility(View.VISIBLE);
                relativeLayout2.setVisibility(View.GONE);
            }
        });
        setThemePos2();
        initDefine2();
        PinLockListener pinLockListener = new PinLockListener() {
            @Override
            public void onComplete(String str) {
                AppLockService.this.checkPin(str);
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
        this.mPinLockView = (PinLockView) this.overlayView.findViewById(R.id.pin_lock_view);
        IndicatorDots indicatorDots = (IndicatorDots) this.overlayView.findViewById(R.id.indicator_dots);
        this.mPinLockView.attachIndicatorDots(indicatorDots);
        this.mPinLockView.setPinLockListener(pinLockListener);
        this.mPinLockView.setPinLength(4);
        indicatorDots.setIndicatorType(0);
    }

    private void initDefine2() {
        this.textView = (TextView) this.overlayView.findViewById(R.id.textView);
    }

    public void checkPin(String str) {
        getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        Object format = new SimpleDateFormat("HHmm", Locale.getDefault()).format(new Date());
        String format2 = new SimpleDateFormat("hhmm", Locale.getDefault()).format(new Date());
        Log.d("checkpass", "checkPin pin time: " + str);
        Log.d("checkpass", "checkPin pin: time " + format2);
        if (str.equals(format2) || str.equals(format)) {
            removeOverlay();
            return;
        }
        shake();
        this.textView.setText(getString(R.string.pinlock_wrongpin));
        this.mPinLockView.resetPinLockView();
    }

    private void shake() {
        ObjectAnimator.ofFloat(this.mPinLockView, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f).setDuration(1000L).start();
    }

    private void showpinpassword() {
        final RelativeLayout relativeLayout = (RelativeLayout) this.overlayView.findViewById(R.id.mainlayout);
        final RelativeLayout relativeLayout2 = (RelativeLayout) this.overlayView.findViewById(R.id.pinlayout);
        relativeLayout.setVisibility(View.GONE);
        relativeLayout2.setVisibility(View.VISIBLE);
        ((ImageView) this.overlayView.findViewById(R.id.iv_backpin)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                relativeLayout.setVisibility(View.VISIBLE);
                relativeLayout2.setVisibility(View.GONE);
            }
        });
        setThemePos();
        Log.d("checkIntent", "1" + this.checkVoice);
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PIN_PREFERENCE, 0);
        this.sharedPreferencespin = sharedPreferences;
        this.editorpin = sharedPreferences.edit();
        Log.d(NotificationCompat.CATEGORY_CALL, "Call Activity");
        this.textViewpin = (TextView) this.overlayView.findViewById(R.id.textViewpin);
        if (this.mSetPin) {
            changeLayoutForSetPin();
        } else if (getPinFromSharedPreferences().equals("")) {
            changeLayoutForSetPin();
            this.mSetPin = true;
        }
        PinLockListener pinLockListener = new PinLockListener() {
            @Override
            public void onComplete(String str) {
                AppLockService.this.checkPinpin(str);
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
        this.mPinLockViewpin = (PinLockView) this.overlayView.findViewById(R.id.pin_lock_viewpin);
        IndicatorDots indicatorDots = (IndicatorDots) this.overlayView.findViewById(R.id.indicator_dotspin);
        this.mPinLockViewpin.attachIndicatorDots(indicatorDots);
        this.mPinLockViewpin.setPinLockListener(pinLockListener);
        this.mPinLockViewpin.setPinLength(4);
        indicatorDots.setIndicatorType(0);
        checkForFontpin();
    }

    private void setTextFontpin(String str) {
        try {
            this.textViewpin.setTypeface(Typeface.createFromAsset(getAssets(), str));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void writePinToSharedPreferences(String str) {
        getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit().putString(Constants.PIN_PASSWORD, Utils.sha256(str)).apply();
    }

    private String getPinFromSharedPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PIN_PREFERENCE, 0);
        Log.d("checkpass", "getPinFromSharedPreferences: " + sharedPreferences.getString("pin", ""));
        return sharedPreferences.getString(Constants.PIN_PASSWORD, "");
    }

    private void setPinpin(String str) {
        if (this.mFirstPin.equals("")) {
            this.mFirstPin = str;
            Log.d("pass", "" + this.mFirstPin);
            this.textViewpin.setText(getString(R.string.pinlock_secondPin));
            this.mPinLockViewpin.resetPinLockView();
        } else if (str.equals(this.mFirstPin)) {
            writePinToSharedPreferences(str);
            removeOverlay();
        } else {
            shakepin();
            this.textViewpin.setText(getString(R.string.pinlock_tryagain));
            this.mPinLockViewpin.resetPinLockView();
            this.mFirstPin = "";
        }
    }

    public void checkPinpin(String str) {
        getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        Log.d("checkpass", "checkPin pin: " + Utils.sha256(str));
        Log.d("checkpass", "checkPin pin: " + getPinFromSharedPreferences());
        if (Utils.sha256(str).equals(getPinFromSharedPreferences())) {
            removeOverlay();
            return;
        }
        shakepin();
        this.textViewpin.setText(getString(R.string.pinlock_wrongpin));
        this.mPinLockViewpin.resetPinLockView();
    }

    private void shakepin() {
        ObjectAnimator.ofFloat(this.mPinLockViewpin, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f).setDuration(1000L).start();
    }

    private void changeLayoutForSetPin() {
        this.textViewpin.setText(getString(R.string.pinlock_settitle));
    }

    public void showpettern() {
        final RelativeLayout relativeLayout = (RelativeLayout) this.overlayView.findViewById(R.id.mainlayout);
        final RelativeLayout relativeLayout2 = (RelativeLayout) this.overlayView.findViewById(R.id.petternlauout);
        relativeLayout.setVisibility(View.GONE);
        relativeLayout2.setVisibility(View.VISIBLE);
        ((ImageView) this.overlayView.findViewById(R.id.iv_backpetternlauout)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                relativeLayout.setVisibility(View.VISIBLE);
                relativeLayout2.setVisibility(View.GONE);
            }
        });
        setThemePos();
        initDefinepettern();
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0);
        this.sharedPreferencespettern = sharedPreferences;
        this.Pinpasswordpettern = sharedPreferences.getString(Constants.PATTERN_PASSWORD, "");
        Log.d(Constants.PATTERN_PASSWORD, "" + this.Pinpasswordpettern);
        Log.d("checkIntent", "" + this.checkVoice);
    }

    private void initDefinepettern() {
        Lock9View lock9View = (Lock9View) this.overlayView.findViewById(R.id.lock_view_circlepetternlauout);
        this.patternLockpettern = lock9View;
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
                AppLockService.this.SetPatternMatch(patternString);

            }

        });
    }

    public void SetPatternMatch(String str) {
        getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0);
        this.sharedPreferencespettern = sharedPreferences;
        this.Pinpasswordpettern = sharedPreferences.getString(Constants.PATTERN_PASSWORD, "");
        Log.d("checkpass", "Pinpasswordpettern" + this.Pinpasswordpettern);
        Log.d("checkpass", Constants.PATTERN_PASSWORD + str);
        Log.d("checkpass", "Pinpasswordpettern.matches(password)" + this.Pinpasswordpettern.matches(str));
        if (this.Pinpasswordpettern.matches(str)) {
            removeOverlay();
        } else {
            Toast.makeText(getApplicationContext(), "Wrong Pattern Try Again", Toast.LENGTH_SHORT).show();
        }
    }

    public void forgotpass() {
        final RelativeLayout relativeLayout = (RelativeLayout) this.overlayView.findViewById(R.id.mainlayout);
        final RelativeLayout relativeLayout2 = (RelativeLayout) this.overlayView.findViewById(R.id.forgetlauout);
        relativeLayout.setVisibility(View.GONE);
        relativeLayout2.setVisibility(View.VISIBLE);
        ((ImageView) this.overlayView.findViewById(R.id.back)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                relativeLayout.setVisibility(View.VISIBLE);
                relativeLayout2.setVisibility(View.GONE);
                AppLockService.this.editPassword.setText("");
                ((InputMethodManager) AppLockService.this.getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(AppLockService.this.editPassword.getWindowToken(), 0);
            }
        });
        initDefineforgotpass();
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        this.txtDataforgotpass = getSharedPreferences("mypref", 0).getString("passwordapp", "");
        Log.d("GetPassword:", "" + this.txtDataforgotpass);
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, (int) R.layout.simple_spinner_item, this.question);
        arrayAdapter.setDropDownViewResource(17367049);
        this.RecoveryPasscode.setAdapter((SpinnerAdapter) arrayAdapter);
    }

    private void initDefineforgotpass() {
        this.editPassword = (EditText) this.overlayView.findViewById(R.id.editPassword);
        LinearLayout linearLayout = (LinearLayout) this.overlayView.findViewById(R.id.save);
        this.Save = linearLayout;
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AppLockService.this.SavePass(view);
            }
        });
        Spinner spinner = (Spinner) this.overlayView.findViewById(R.id.RecoveryPassword);
        this.RecoveryPasscode = spinner;
        spinner.setOnItemSelectedListener(this);
    }

    public void SavePass(View view) {
        String obj = this.editPassword.getText().toString();
        SharedPreferences sharedPreferences = getSharedPreferences("mypref", 0);
        this.txtData = sharedPreferences.getString("passwordapp", "");
        int i = sharedPreferences.getInt("qindexapp", 0);
        Log.d("checkpass:", "forgot" + this.txtData);
        Log.d("checkpass:", "fotgot" + sharedPreferences.getString(Constants.PATTERN_PASSWORD, ""));
        if (this.question[i].equalsIgnoreCase(this.q)) {
            if (this.txtData.equals(obj)) {
                this.editor.putString(Constants.VOICE_PASSWORD, "");
                this.editor.commit();
                SharedPreferences.Editor edit = getSharedPreferences("mypref", 0).edit();
                edit.remove("checkclick1");
                edit.remove("passwordapp");
                edit.apply();
                SharedPreferences.Editor edit2 = getSharedPreferences(Constants.PREFS, 0).edit();
                edit2.putBoolean("AppLockService", false);
                edit2.apply();
                Intent intent = new Intent(getApplicationContext(), AppLockActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra("forgot", true);
                startActivity(intent);
                clearSharedPreferences();
                removeOverlay();
                return;
            }
            this.editPassword.setError("No Match Found");
            Toast.makeText(getApplicationContext(), "No Match Found", Toast.LENGTH_SHORT).show();
            return;
        }
        this.editPassword.setError("Question No Match,Please select valid question");
        Toast.makeText(getApplicationContext(), "Question No Match,Please select valid question", Toast.LENGTH_SHORT).show();
    }

    private void clearSharedPreferences() {
        stopService(new Intent(this, AppLockService.class));
        SharedPreferences.Editor edit = getSharedPreferences(Constants.PREFS, 0).edit();
        edit.remove("AppLockService");
        edit.apply();
        SharedPreferences.Editor edit2 = getSharedPreferences(Constants.MyPREFERENCES, 0).edit();
        edit2.clear();
        edit2.apply();
        SharedPreferences.Editor edit3 = getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit();
        edit3.clear();
        edit3.apply();
        SharedPreferences.Editor edit4 = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).edit();
        edit4.clear();
        edit4.apply();
        SharedPreferences.Editor edit5 = getSharedPreferences(Constants.Current_Time, 0).edit();
        edit5.clear();
        edit5.apply();
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
        this.q = this.question[i];
        Toast.makeText(getApplicationContext(), this.question[i], Toast.LENGTH_LONG).show();
    }

    public void setThemePos() {
        switch (getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1)) {
            case 0:
                this.inflater.inflate(R.layout.abstract_theme_voice, (ViewGroup) null);
                return;
            case 1:
                this.inflater.inflate(R.layout.beach_theme_voice, (ViewGroup) null);
                return;
            case 2:
                this.inflater.inflate(R.layout.candy_theme_voice, (ViewGroup) null);
                return;
            case 3:
                this.inflater.inflate(R.layout.holloween_theme_voice, (ViewGroup) null);
                return;
            case 4:
                this.inflater.inflate(R.layout.honey_theme_voice, (ViewGroup) null);
                return;
            default:
                return;
        }
    }

    public View setThemePos2() {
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

    public View setVoiceThemePos() {
        int i = getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1);
        Log.d("position", "" + i);
        switch (i) {
            case 0:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.abstract_theme_service_remote, this.frameLayout);
            case 1:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.beach_theme_service_remote, this.frameLayout);
            case 2:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.candy_theme_service_remote, this.frameLayout);
            case 3:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.holloween_theme_service_remote, this.frameLayout);
            case 4:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.honey_theme_service_remote, this.frameLayout);
            default:
                return ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.service_remote_layout, this.frameLayout);
        }
    }

    public class speechRecognitionListenerJosh implements RecognitionListener {
        private speechRecognitionListenerJosh() {
        }

        @Override
        public void onBeginningOfSpeech() {
            boolean unused = AppLockService.mIslistening = true;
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
            boolean unused = AppLockService.mIslistening = false;
            Integer.toString(i);
            Log.e("checkData11", "error " + i);
            AppLockService.this.animation_view_plus.setVisibility(View.GONE);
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
                AppLockService.this.animation_view_plus.setVisibility(View.GONE);
                String string = AppLockService.this.getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
                AppLockService.this.tv_Speech_to_text.setText((CharSequence) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0));
                Log.i("Text:", "" + ((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0)));
                AppLockService appLockService = AppLockService.this;
                appLockService.txtVoice = appLockService.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
                Log.i("voice", "" + AppLockService.this.txtVoice);
                if (AppLockService.this.txtVoice.equalsIgnoreCase((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0))) {
                    if (string.equals("RecoveryClick")) {
                        AppLockService.this.animation_view_plus.setVisibility(View.GONE);
                        AppLockService.this.removeOverlay();
                    } else {
                        AppLockService.this.animation_view_plus.setVisibility(View.GONE);
                        if (AppLockService.this.checkVoiceLock == 1) {
                            String string2 = AppLockService.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
                            Log.d(Constants.APP_LOCK, "" + string2);
                            if (string2.equals("")) {
                                AppLockService.this.stopService(new Intent(AppLockService.this.context, AppLockService.class));
                            } else if (Build.VERSION.SDK_INT >= 26) {
                                AppLockService.this.startForegroundService(new Intent(AppLockService.this.context, AppLockService.class));
                            } else {
                                AppLockService.this.startService(new Intent(AppLockService.this.context, AppLockService.class));
                            }
                            Intent intent = new Intent(AppLockService.this.getApplicationContext(), VoiceLockActivity.class);
                            intent.putExtra(Constants.LOCK, Constants.APP_LOCK);
                            AppLockService.this.startActivity(intent);
                            AppLockService.this.removeOverlay();
                        } else {
                            SharedPreferences.Editor edit = AppLockService.this.context.getSharedPreferences("MyPref", 0).edit();
                            edit.putInt("checkPin", 0);
                            edit.apply();
                            LockReceiver lockReceiver = new LockReceiver();
                            IntentFilter intentFilter = new IntentFilter();
                            intentFilter.addAction("android.intent.action.SCREEN_ON");
                            intentFilter.addAction("android.intent.action.SCREEN_OFF");
                            AppLockService.this.registerReceiver(lockReceiver, intentFilter);
                            AppLockService.this.removeOverlay();
                        }
                        Toast.makeText(AppLockService.this.context, "Password Match", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    AppLockService.this.animation_view_plus.setVisibility(View.GONE);
                    Toast.makeText(AppLockService.this.context, "No Match Found", Toast.LENGTH_SHORT).show();
                }
            }
            boolean unused = AppLockService.mIslistening = false;
        }

        @Override
        public void onRmsChanged(float f) {
            Log.e("checkData", "rms");
        }
    }

    private class AppStartWatchThread extends Thread {
        private AppStartWatchThread() {
        }

        @Override
        public void run() {
            super.run();
            while (true) {
                try {
                    Thread.sleep(1000L);
                    if (Monitor.hasUsagePermission()) {
                        Monitor.scan().getAppLists(AppLockService.this).fetchFor(DurationRange.TODAY);
                    } else {
                        Monitor.requestUsagePermission();
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
