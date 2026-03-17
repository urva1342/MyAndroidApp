package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock;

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
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.FusionAdApps_Class;
import com.fusionadapps.voiceapplock.voicescreenlock.LockReceiver;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.VoicePref;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Service.AppLockService;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.ForgetPassword;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.PatternLockDemo.PatternPasswordActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.SecurityQuestion;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.currenttime.SetCurrentTimeActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock.VoiceLockActivity;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

public class SetVoiceAppLockActivity extends AppCompatActivity {

    //    AD Code
//    RelativeLayout rel_ad_layout;
//    AdRequest banner_adRequest;

    InterstitialAd ad_mob_interstitial;
    AdRequest interstitial_adRequest;

    String action_name = "001y1";
    String BACK = "0iue11";
    String NEXT_ACT = "001w11";
    //    AD Code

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
    public String txtData;
    public String txtVoice;
    Animation animation;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_set_voice_app_lock);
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

        if (checkVoiceLock == 0){
            pindesign.setVisibility(View.VISIBLE);
            patterndesign.setVisibility(View.VISIBLE);
            timedesign.setVisibility(View.VISIBLE);
            forgetPassword.setVisibility(View.VISIBLE);
        }else {
            patterndesign.setVisibility(View.GONE);
            pindesign.setVisibility(View.GONE);
            timedesign.setVisibility(View.GONE);
            forgetPassword.setVisibility(View.GONE);
        }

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
                SetVoiceAppLockActivity.this.SetMic(view);
            }
        });
        this.time.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                SetVoiceAppLockActivity.this.SetTime(view);
            }
        });
        this.pin.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                SetVoiceAppLockActivity.this.SetPin(view);
            }
        });
        this.pattern.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                SetVoiceAppLockActivity.this.SetPattern(view);
            }
        });
        this.forgetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                SetVoiceAppLockActivity.this.SetForPass(view);
            }
        });
        buttonVisibility();
    }

    public void SetMic(View view) {
        setIv_mic();
    }

    public void SetTime(View view) {
        Intent intent = new Intent(getApplicationContext(), SetCurrentTimeActivity.class);
        intent.putExtra(Constants.LOCK, Constants.CT_VOICE_LOCK);
        intent.putExtra("from", "timelockk");
        startActivity(intent);
        finish();
    }

    public void SetPin(View view) {
        Intent intent = new Intent(getApplicationContext(), PinAppLockActivity.class);
        intent.putExtra("from", "pinlockk");
        startActivity(intent);
        finish();
    }

    public void SetPattern(View view) {
        Intent intent = new Intent(getApplicationContext(), PatternPasswordActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(Constants.LOCK, Constants.PATTERN_APP_LOCK);
        intent.putExtra("from", "lockk");
        startActivity(intent);
        finish();
    }

    public void SetForPass(View view) {
        startActivity(new Intent(getApplicationContext(), ForgetPassword.class));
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

    public class speechRecognitionListenerJosh implements RecognitionListener {
        private speechRecognitionListenerJosh() {
        }

        @Override
        public void onBeginningOfSpeech() {
            boolean unused = SetVoiceAppLockActivity.mIslistening = true;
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
            boolean unused = SetVoiceAppLockActivity.mIslistening = false;
            Integer.toString(i);
            Log.e("checkData", "error");
            SetVoiceAppLockActivity.this.animation_view_plus.setVisibility(View.GONE);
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
                SetVoiceAppLockActivity.this.animation_view_plus.setVisibility(View.GONE);
                String string = SetVoiceAppLockActivity.this.getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "");
                SetVoiceAppLockActivity.this.tv_Speech_to_text.setText((CharSequence) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0));
                Log.i("Text:", "" + ((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0)));
                SetVoiceAppLockActivity setVoiceAppLockActivity = SetVoiceAppLockActivity.this;
                setVoiceAppLockActivity.txtVoice = setVoiceAppLockActivity.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
                Log.i("voice", "" + SetVoiceAppLockActivity.this.txtVoice);
                if (SetVoiceAppLockActivity.this.txtVoice.equalsIgnoreCase((String) ((ArrayList) Objects.requireNonNull(stringArrayList)).get(0))) {
                    if (string.equals("RecoveryClick")) {
                        SetVoiceAppLockActivity.this.animation_view_plus.setVisibility(View.GONE);
                        Intent intent = new Intent(SetVoiceAppLockActivity.this.getApplicationContext(), SecurityQuestion.class);
                        intent.putExtra("buttonevent", Constants.APP_LOCK);
                        SetVoiceAppLockActivity.this.startActivity(intent);
                        SetVoiceAppLockActivity.this.finish();
                    } else {
                        SetVoiceAppLockActivity.this.animation_view_plus.setVisibility(View.GONE);
                        if (SetVoiceAppLockActivity.this.checkVoiceLock == 1) {
                            String string2 = SetVoiceAppLockActivity.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
                            Log.d(Constants.APP_LOCK, "" + string2);
                            if (string2.equals("")) {
                                SetVoiceAppLockActivity.this.stopService(new Intent(SetVoiceAppLockActivity.this, AppLockService.class));
                            } else if (Build.VERSION.SDK_INT >= 26) {
                                SetVoiceAppLockActivity.this.startForegroundService(new Intent(SetVoiceAppLockActivity.this, AppLockService.class));
                            } else {
                                SetVoiceAppLockActivity.this.startService(new Intent(SetVoiceAppLockActivity.this, AppLockService.class));
                            }
                            Intent intent2 = new Intent(SetVoiceAppLockActivity.this.getApplicationContext(), VoiceLockActivity.class);
                            intent2.putExtra(Constants.LOCK, Constants.APP_LOCK);
                            SetVoiceAppLockActivity.this.startActivity(intent2);
                            AlertDialog.Builder builder = new AlertDialog.Builder(SetVoiceAppLockActivity.this, R.style.TransparentBackground);
                            View inflate = getLayoutInflater().inflate(R.layout.custom_msg, (ViewGroup) null);

                            ((TextView) inflate.findViewById(R.id.textsuccess)).setText("Set Voice Successfully");
                            final AlertDialog create = builder.create();
                            create.setCancelable(false);
                            create.setView(inflate);
                            create.setCanceledOnTouchOutside(false);

                            ((LinearLayout) inflate.findViewById(R.id.btn_okay)).setOnClickListener(new View.OnClickListener() {
                                @Override
                                public final void onClick(View view) {
                                    view.startAnimation(animation);
                                    this.ButtonDone(create, view);
                                }

                                private void ButtonDone(AlertDialog create, View view) {
                                    finish();
                                }
                            });
                            create.show();
//                            SetVoiceAppLockActivity.this.finish();
                        } else {
                            SharedPreferences.Editor edit = SetVoiceAppLockActivity.this.context.getSharedPreferences("MyPref", 0).edit();
                            edit.putInt("checkPin", 0);
                            edit.apply();
                            LockReceiver lockReceiver = new LockReceiver();
                            IntentFilter intentFilter = new IntentFilter();
                            intentFilter.addAction("android.intent.action.SCREEN_ON");
                            intentFilter.addAction("android.intent.action.SCREEN_OFF");
                            SetVoiceAppLockActivity.this.registerReceiver(lockReceiver, intentFilter);
                            SetVoiceAppLockActivity.this.finishAffinity();
                        }
                        Toast.makeText(SetVoiceAppLockActivity.this.context, "Password Match", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    SetVoiceAppLockActivity.this.animation_view_plus.setVisibility(View.GONE);
                    Toast.makeText(SetVoiceAppLockActivity.this.context, "No Match Found", Toast.LENGTH_SHORT).show();
                }
            }
            boolean unused = SetVoiceAppLockActivity.mIslistening = false;
        }

        @Override
        public void onRmsChanged(float f) {
            Log.e("checkData", "rms");
        }
    }

    //    AD Code
    @Override
    protected void onResume() {
        super.onResume();
        AdMobConsent();
    }

    private void AdMobConsent()
    {
        boolean is_hide_ads = FastSave.getInstance().getBoolean(FusionAdApps_Class.Full_Ad_Hide,false);
        if(!is_hide_ads)
        {
            boolean is_online = FusionAdApps_Class.isOnline(this);
            if(is_online)
            {
                AdsProcess();
            }
            else
            {
                HideViews();
            }
        }
        else
        {
            HideViews();
        }
    }

    private void AdsProcess()
    {
        boolean check_google_user = true;
        try {
            check_google_user = FastSave.getInstance().getBoolean(FusionAdApps_Class.Check_Google_Play_Store, true);
        }catch (Exception e){
            check_google_user = true;
        }

        if (check_google_user)
        {
//            LoadAdMobBannerAd();
            LoadAdMobInterstitialAd();
        }
        else
        {
            // Hide Ads
            HideViews();
        }
    }

    private void HideViews()
    {
//        rel_ad_layout = (RelativeLayout)findViewById(R.id.ad_view);
//        rel_ad_layout.setVisibility(View.GONE);
    }

    private void LoadAdMobInterstitialAd()
    {
        // TODO Auto-generated method stub
        try
        {
            interstitial_adRequest = new AdRequest.Builder().build();
            //Interstitial Ad Start //
            InterstitialAd.load(this, FusionAdApps_Class.ad_mob_interstitial_id,interstitial_adRequest, new InterstitialAdLoadCallback()
            {
                @Override
                public void onAdLoaded(InterstitialAd interstitialAd)
                {
                    // The mInterstitialAd reference will be null until
                    // an ad is loaded.
                    ad_mob_interstitial = interstitialAd;
                }

                @Override
                public void onAdFailedToLoad(LoadAdError loadAdError)
                {
                    // Handle the error
                    ad_mob_interstitial = null;
                }
            });
            //Interstitial Ad End //
        }
        catch (Exception e)
        {
            // TODO: handle exception
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed()
    {
        super.onBackPressed();

        action_name=BACK;

        boolean check_ad_visibility=false;
        try {
            check_ad_visibility = FastSave.getInstance().getBoolean(FusionAdApps_Class.Full_Ad_Hide,false);
        }catch (Exception e){
            check_ad_visibility=false;
        }


        if(!check_ad_visibility)
        {
//            ShowInterstitialAd();
        }
        else
        {
            BackScreen();
        }
    }

    private void ShowInterstitialAd()
    {
        // TODO Auto-generated method stub
        if(ad_mob_interstitial != null)
        {
            DisplayInterstitialAd();
        }
        else
        {
            NextScreen();
        }
    }

    private void DisplayInterstitialAd()
    {
        if(ad_mob_interstitial != null)
        {
            ad_mob_interstitial.setFullScreenContentCallback(new FullScreenContentCallback()
            {
                @Override
                public void onAdDismissedFullScreenContent()
                {
                    // Called when fullscreen content is dismissed.
                    //     Toast.makeText(mContext, "onAdDismissedFullScreenContent", Toast.LENGTH_SHORT).show();
                    NextScreen();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(AdError adError)
                {
                    // Called when fullscreen content failed to show.
                }

                @Override
                public void onAdShowedFullScreenContent()
                {
                    // Called when fullscreen content is shown.
                    // Make sure to set your reference to null so you don't
                    // show it a second time.
                    ad_mob_interstitial = null;
                }
            });
        }
        ad_mob_interstitial.show(this);
//        EUGeneralHelper.is_show_open_ad = false;
    }

    private void NextScreen()
    {
        if (action_name.equalsIgnoreCase(BACK))
        {
            BackScreen();
        }
        else
        {
            next_act();
        }
    }

    public void loadonbuttonclick()
    {

        boolean check_ad_visibility=false;
        try {
            check_ad_visibility = FastSave.getInstance().getBoolean(FusionAdApps_Class.Full_Ad_Hide, false);
        }catch (Exception e){
            check_ad_visibility=false;
        }

        if (!check_ad_visibility)
        {
            ShowInterstitialAd();
        }
        else
        {
            next_act();
        }
    }

    public void next_act(){
        if (action_name.equalsIgnoreCase(NEXT_ACT)){
            finish();
        }else {
            BackScreen();
        }
    }

    private void BackScreen()
    {
        finishAndRemoveTask();
        finish();
    }
////    AD Code
}
