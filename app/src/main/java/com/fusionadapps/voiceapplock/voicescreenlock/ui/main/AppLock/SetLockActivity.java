package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.FusionAdApps_Class;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Service.AppLockService;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.PatternLockDemo.PatternLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.PatternLockDemo.PatternPasswordActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.SecurityQuestion;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.currenttime.CurrentTimeActivity;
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

public class SetLockActivity extends AppCompatActivity {

    //    AD Code
    RelativeLayout rel_ad_layout;
    AdRequest banner_adRequest;

    InterstitialAd ad_mob_interstitial;
    AdRequest interstitial_adRequest;

    String action_name = "001y1";
    String BACK = "0iue11";
    String NEXT_ACT = "001w11";
    //    AD Code

    SwitchCompat CurrentTimeAppLock;
    SwitchCompat PatternAppLock;
    SwitchCompat PinAppLock;
    LinearLayout RecoveryQuestion;
    TextView Text1;
    TextView Text2;
    TextView Text3;
    TextView Text4;
    SwitchCompat VoiceAppLock;
    Animation animation;
    ImageView back;
    LinearLayout currenttimelock;
    LinearLayout patternlock;
    LinearLayout pinlock;
    SharedPreferences sharedPreferences;
    LinearLayout voicelock;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_set_lock);
        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());

        SharedPreferences sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        this.sharedPreferences = sharedPreferences;
        sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
        this.voicelock = (LinearLayout) findViewById(R.id.voicelock);
        this.pinlock = (LinearLayout) findViewById(R.id.pinlock);
        this.patternlock = (LinearLayout) findViewById(R.id.patternlock);
        this.currenttimelock = (LinearLayout) findViewById(R.id.currenttimelock);
        this.RecoveryQuestion = (LinearLayout) findViewById(R.id.RecoveryQuestion);
        this.VoiceAppLock = (SwitchCompat) findViewById(R.id.VoiceLock);
        this.PinAppLock = (SwitchCompat) findViewById(R.id.PinLock);
        this.PatternAppLock = (SwitchCompat) findViewById(R.id.PatternLock);
        this.CurrentTimeAppLock = (SwitchCompat) findViewById(R.id.CurrentTimeLock);
        SwitchCompat switchCompat = (SwitchCompat) findViewById(R.id.VoiceLock);
        this.VoiceAppLock = switchCompat;
        switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                Log.d("checkpass", "VoiceLock: " + z);
                if (z) {
                    SetLockActivity.this.getSharedPreferences("PATTERN", 0).getString(Constants.PATTERN_PASSWORD, "0");
                    SetLockActivity.this.VoiceAppLock.setChecked(true);
                    SetLockActivity.this.VoiceAppLock.setEnabled(true);
                    SetLockActivity.this.voicelock.setBackgroundResource(R.drawable.gradient_onclick);
                    SetLockActivity.this.Text1.setText("On");
                    return;
                }
                SetLockActivity.this.VoiceAppLock.setChecked(false);
                SetLockActivity.this.VoiceAppLock.setEnabled(false);
                SetLockActivity.this.PatternAppLock.setChecked(false);
                SetLockActivity.this.PatternAppLock.setEnabled(false);
                SetLockActivity.this.PinAppLock.setChecked(false);
                SetLockActivity.this.PinAppLock.setEnabled(false);
                SetLockActivity.this.CurrentTimeAppLock.setChecked(false);
                SetLockActivity.this.CurrentTimeAppLock.setEnabled(false);
                SetLockActivity setLockActivity = SetLockActivity.this;
                setLockActivity.sharedPreferences = setLockActivity.getSharedPreferences(Constants.MyPREFERENCES, 0);
                SharedPreferences.Editor edit = SetLockActivity.this.sharedPreferences.edit();
                edit.clear();
                edit.apply();
                SetLockActivity.this.PinAppLock.setChecked(false);
                SetLockActivity.this.PinAppLock.setEnabled(false);
                SharedPreferences.Editor edit2 = SetLockActivity.this.getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit();
                edit2.clear();
                edit2.apply();
//                SetLockActivity.this.pinlock.setBackgroundResource(R.drawable.gradient_lock_type);
                SetLockActivity.this.Text2.setText("Off");
                SetLockActivity.this.PatternAppLock.setChecked(false);
                SetLockActivity.this.PatternAppLock.setEnabled(false);
                SharedPreferences.Editor edit3 = SetLockActivity.this.getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).edit();
                edit3.clear();
                edit3.apply();
//                SetLockActivity.this.patternlock.setBackgroundResource(R.drawable.gradient_lock_type);
                SetLockActivity.this.Text3.setText("Off");
                SetLockActivity.this.CurrentTimeAppLock.setChecked(false);
                SetLockActivity.this.CurrentTimeAppLock.setEnabled(false);
                SharedPreferences.Editor edit4 = SetLockActivity.this.getSharedPreferences(Constants.Current_Time, 0).edit();
                edit4.clear();
                edit4.apply();
                SharedPreferences.Editor edit5 = SetLockActivity.this.getSharedPreferences("mypref", 0).edit();
                edit5.clear();
                edit5.apply();
//                SetLockActivity.this.currenttimelock.setBackgroundResource(R.drawable.gradient_lock_type);
                SetLockActivity.this.Text4.setText("Off");
            }
        });
        SwitchCompat switchCompat2 = (SwitchCompat) findViewById(R.id.PinLock);
        this.PinAppLock = switchCompat2;
        switchCompat2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                Log.d("checkpass", "PinLock: " + z);
                if (z) {
                    SetLockActivity.this.getSharedPreferences(Constants.PIN_PREFERENCE, 0);
                    SetLockActivity.this.sharedPreferences.getString(Constants.PATTERN_PASSWORD, "0");
                    SetLockActivity.this.PinAppLock.setChecked(true);
                    SetLockActivity.this.PinAppLock.setEnabled(true);
                    SetLockActivity.this.pinlock.setBackgroundResource(R.drawable.gradient_onclick);
                    SetLockActivity.this.Text2.setText("On");
                    return;
                }
                SetLockActivity.this.PinAppLock.setChecked(false);
                SetLockActivity.this.PinAppLock.setEnabled(false);
                SharedPreferences.Editor edit = SetLockActivity.this.getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit();
                edit.clear();
                edit.apply();
//                SetLockActivity.this.pinlock.setBackgroundResource(R.drawable.gradient_lock_type);
                SetLockActivity.this.Text2.setText("Off");
            }
        });
        SwitchCompat switchCompat3 = (SwitchCompat) findViewById(R.id.PatternLock);
        this.PatternAppLock = switchCompat3;
        switchCompat3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                Log.d("checkpass", "PatternLock: " + z);
                if (z) {
                    SetLockActivity.this.getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "0");
                    SetLockActivity.this.PatternAppLock.setChecked(true);
                    SetLockActivity.this.PatternAppLock.setEnabled(true);
                    SetLockActivity.this.patternlock.setBackgroundResource(R.drawable.gradient_onclick);
                    SetLockActivity.this.Text3.setText("On");
                    return;
                }
                SetLockActivity.this.PatternAppLock.setChecked(false);
                SetLockActivity.this.PatternAppLock.setEnabled(false);
                SharedPreferences.Editor edit = SetLockActivity.this.getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).edit();
                edit.clear();
                edit.apply();
//                SetLockActivity.this.patternlock.setBackgroundResource(R.drawable.gradient_lock_type);
                SetLockActivity.this.Text3.setText("Off");
            }
        });
        SwitchCompat switchCompat4 = (SwitchCompat) findViewById(R.id.CurrentTimeLock);
        this.CurrentTimeAppLock = switchCompat4;
        switchCompat4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                Log.d("checkpass", "CurrentTimeLock: " + z);
                if (z) {
                    SetLockActivity.this.getSharedPreferences(Constants.Current_Time, 0);
                    SetLockActivity.this.sharedPreferences.getString(Constants.PATTERN_PASSWORD, "0");
                    SetLockActivity.this.CurrentTimeAppLock.setChecked(true);
                    SetLockActivity.this.CurrentTimeAppLock.setEnabled(true);
                    SetLockActivity.this.currenttimelock.setBackgroundResource(R.drawable.gradient_onclick);
                    SetLockActivity.this.Text4.setText("On");
                    return;
                }
                SetLockActivity.this.CurrentTimeAppLock.setChecked(false);
                SetLockActivity.this.CurrentTimeAppLock.setEnabled(false);
                SharedPreferences.Editor edit = SetLockActivity.this.getSharedPreferences(Constants.Current_Time, 0).edit();
                edit.clear();
                edit.apply();
//                SetLockActivity.this.currenttimelock.setBackgroundResource(R.drawable.gradient_lock_type);
                SetLockActivity.this.Text4.setText("Off");
            }
        });
        this.Text1 = (TextView) findViewById(R.id.text1);
        this.Text2 = (TextView) findViewById(R.id.text2);
        this.Text3 = (TextView) findViewById(R.id.text3);
        this.Text4 = (TextView) findViewById(R.id.text4);
        ImageView imageView = (ImageView) findViewById(R.id.back);
        this.back = imageView;
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(SetLockActivity.this.animation);
                SetLockActivity.this.onBackPressed();
            }
        });
        this.voicelock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(SetLockActivity.this.animation);
                int i = SetLockActivity.this.getSharedPreferences("mypref", 0).getInt("checkclick1", 0);
                Log.i("check_click:", "" + i);
                if (i == 1) {
                    SetLockActivity.this.setVoice();
                    return;
                }
                Intent intent = new Intent(SetLockActivity.this.getApplicationContext(), SecurityQuestion.class);
                intent.putExtra("buttonevent", Constants.APP_LOCK);
                SetLockActivity.this.startActivity(intent);
            }
        });
        this.pinlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(SetLockActivity.this.animation);
                if (!SetLockActivity.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "").equals("")) {
                    SetLockActivity.this.setPin();
                } else {
                    Toast.makeText(SetLockActivity.this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                }
            }
        });
        this.patternlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!SetLockActivity.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "").equals("")) {
                    SetLockActivity.this.setPattern();
                } else {
                    Toast.makeText(SetLockActivity.this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                }
            }
        });
        this.currenttimelock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(SetLockActivity.this.animation);
                if (!SetLockActivity.this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "").equals("")) {
                    SetLockActivity.this.setCurrentTime();
                } else {
                    Toast.makeText(SetLockActivity.this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                }
            }
        });
        this.RecoveryQuestion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(SetLockActivity.this.animation);
                SetLockActivity.this.setRecoveryQuestion();
            }
        });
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

    public void setRecoveryQuestion() {
        Intent intent;
        int i = getSharedPreferences("mypref", 0).getInt("checkclick", 0);
        Log.i("check_click:", "" + i);
            Intent intent2 = new Intent(getApplicationContext(), SecurityQuestion.class);
            intent2.putExtra("buttonevent", Constants.APP_LOCK);
            startActivity(intent2);
            finish();
//        }
        SharedPreferences.Editor edit = getSharedPreferences("PREFSS", 0).edit();
        edit.putString("RecoveryClick", "RecoveryClick");
        edit.apply();
    }

    public void setCurrentTime() {
        Intent intent;
        SharedPreferences.Editor edit = getSharedPreferences("PREFSS", 0).edit();
        edit.clear();
        edit.apply();
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.Current_Time, 0);
        String string = sharedPreferences.getString(Constants.Format_24, "");
        String string2 = sharedPreferences.getString(Constants.Format_12, "");
        if (!string.equals("")) {
            intent = new Intent(getApplicationContext(), SetCurrentTimeActivity.class);
            intent.putExtra(Constants.LOCK, Constants.CT_APP_LOCK);
            intent.putExtra("from", "SetLockActivity");
        } else if (!string2.equals("")) {
            intent = new Intent(getApplicationContext(), SetCurrentTimeActivity.class);
            intent.putExtra(Constants.LOCK, Constants.CT_APP_LOCK);
            intent.putExtra("from", "SetLockActivity");
        } else {
            intent = new Intent(getApplicationContext(), CurrentTimeActivity.class);
            intent.putExtra(Constants.LOCK, Constants.CT_APP_LOCK);
            intent.putExtra("from", "SetLockActivity");
        }
        startActivity(intent);
    }

    public void setPattern() {
        Intent intent;
        SharedPreferences.Editor edit = getSharedPreferences("PREFSS", 0).edit();
        edit.clear();
        edit.apply();
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0);
        SharedPreferences.Editor edit2 = this.sharedPreferences.edit();
        edit2.putString(Constants.PATTERN_PASSWORD, "");
        edit2.apply();
        if (!sharedPreferences.getString(Constants.PATTERN_PASSWORD, " ").equals("")) {
            Log.d("cceckcheck", "setPattern: if");
            intent = new Intent(getApplicationContext(), PatternLockActivity.class);
        } else {
            Log.d("cceckcheck", "setPattern: else");
            intent = new Intent(getApplicationContext(), PatternPasswordActivity.class);
            intent.putExtra("from", "SetLockActivity");
        }
        intent.putExtra(Constants.LOCK, Constants.PATTERN_APP_LOCK);
        startActivity(intent);
    }

    public void setPin() {
        SharedPreferences.Editor edit = getSharedPreferences("PREFSS", 0).edit();
        edit.clear();
        edit.apply();
        Intent intent = new Intent(getApplicationContext(), App_Lock_Pin_Activity22.class);
        intent.putExtra(Constants.LOCK, Constants.PIN_APP_LOCK);
        intent.putExtra("from", "pinlockk");
        intent.putExtra("from2", "oo");
        startActivity(intent);
    }

    public void setVoice() {
        Intent intent;
        SharedPreferences.Editor edit = getSharedPreferences("PREFSS", 0).edit();
        edit.clear();
        edit.apply();
        String string = this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
        Log.d("checkpass", "setVoicess: " + string);
        if (string.equals("")) {
            intent = new Intent(getApplicationContext(), VoiceLockActivity.class);
            intent.putExtra(Constants.LOCK, Constants.APP_LOCK);
        } else {
            intent = new Intent(getApplicationContext(), SetVoiceAppLockActivity.class);
            intent.putExtra(Constants.LOCK, Constants.APP_LOCK);
            intent.putExtra("setVoiceLockCheck", 1);
        }
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).getString(Constants.PATTERN_PASSWORD, "").equals("")) {
            this.PatternAppLock.setChecked(false);
            this.PatternAppLock.setEnabled(false);
//            this.patternlock.setBackgroundResource(R.drawable.gradient_lock_type);
            this.Text3.setText(R.string.off);
        } else {
            this.PatternAppLock.setChecked(true);
            this.PatternAppLock.setEnabled(true);
            this.patternlock.setBackgroundResource(R.drawable.gradient_onclick);
            this.Text3.setText(R.string.on);
        }
        if (getSharedPreferences(Constants.PIN_PREFERENCE, 0).getString(Constants.PIN_PASSWORD, "").equals("")) {
            this.PinAppLock.setChecked(false);
            this.PinAppLock.setEnabled(false);
//            this.pinlock.setBackgroundResource(R.drawable.gradient_lock_type);
            this.Text2.setText(R.string.off);
        } else {
            this.PinAppLock.setChecked(true);
            this.PinAppLock.setEnabled(true);
            this.pinlock.setBackgroundResource(R.drawable.gradient_onclick);
            this.Text2.setText(R.string.on);
        }
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.Current_Time, 0);
        String string = sharedPreferences.getString(Constants.Format_24, "");
        Log.d("24", "24Format" + string);
        String string2 = sharedPreferences.getString(Constants.Format_12, "");
        Log.d("24", "12Format" + string2);
        if (!string2.equals("")) {
            this.CurrentTimeAppLock.setChecked(true);
            this.CurrentTimeAppLock.setEnabled(true);
            this.currenttimelock.setBackgroundResource(R.drawable.gradient_onclick);
            this.Text4.setText(R.string.on);
        } else if (!string.equals("")) {
            this.CurrentTimeAppLock.setChecked(true);
            this.CurrentTimeAppLock.setEnabled(true);
            this.currenttimelock.setBackgroundResource(R.drawable.gradient_onclick);
            this.Text4.setText(R.string.on);
        } else {
            this.CurrentTimeAppLock.setChecked(false);
            this.CurrentTimeAppLock.setEnabled(false);
//            this.currenttimelock.setBackgroundResource(R.drawable.gradient_lock_type);
            this.Text4.setText(R.string.off);
        }
        String string3 = this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
        Log.d(Constants.APP_LOCK, "" + string3);
        if (string3.equals("")) {
            this.VoiceAppLock.setChecked(false);
            this.VoiceAppLock.setEnabled(false);
            this.PinAppLock.setChecked(false);
            this.PinAppLock.setEnabled(false);
            this.PatternAppLock.setChecked(false);
            this.PatternAppLock.setEnabled(false);
            this.CurrentTimeAppLock.setChecked(false);
            this.CurrentTimeAppLock.setEnabled(false);
            stopService(new Intent(this, AppLockService.class));
            this.Text1.setText(R.string.off);
            this.Text2.setText(R.string.off);
            this.Text3.setText(R.string.off);
            this.Text4.setText(R.string.off);
        } else {
            this.VoiceAppLock.setChecked(true);
            this.VoiceAppLock.setEnabled(true);
            this.voicelock.setBackgroundResource(R.drawable.gradient_onclick);
            this.Text1.setText(R.string.on);
        }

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
            LoadAdMobBannerAd();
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
        rel_ad_layout = (RelativeLayout)findViewById(R.id.ad_view);
        rel_ad_layout.setVisibility(View.GONE);
    }

    private void LoadAdMobBannerAd()
    {
        // TODO Auto-generated method stub
        banner_adRequest = new AdRequest.Builder().build();
        rel_ad_layout = (RelativeLayout) findViewById(R.id.ad_view);
        rel_ad_layout.setVisibility(View.VISIBLE);

        AdView adView = new AdView(this);
        AdSize adSize = getAdSize();
        adView.setAdSize(adSize);
        adView.setAdUnitId(FusionAdApps_Class.ad_mob_banner_id);
        adView.loadAd(banner_adRequest);

        //Banner Ad Start //
        rel_ad_layout.addView(adView);
    }

    private AdSize getAdSize()
    {
        int windowWidth = getResources().getConfiguration().screenWidthDp;
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, windowWidth);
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
            ShowInterstitialAd();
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
        finish();
    }
////    AD Code

}
