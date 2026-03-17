package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.pinlock;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.FusionAdApps_Class;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.IndicatorDots;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockListener;
import com.fusionadapps.voiceapplock.voicescreenlock.pinlockview.PinLockView;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.PinAppLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.SecurityQuestion;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class PinLockActivity extends AppCompatActivity {

    //    AD Code
//    RelativeLayout rel_ad_layout;
//    AdRequest banner_adRequest;

    InterstitialAd ad_mob_interstitial;
    AdRequest interstitial_adRequest;

    String action_name = "001y1";
    String BACK = "0iue11";
    String NEXT_ACT = "001w11";
    //    AD Code

    private static final String KEY_PIN = "pin";
    private static final String PREFERENCES = "pinLock";
    public static final String TAG = "EnterPinActivity";
    String checkVoiceLock;
    private PinLockView mPinLockView;
    private TextView textView;
    private boolean mSetPin = false;
    private String mFirstPin = "";
    Animation animation;

    RelativeLayout voicedesign,pindesign,patterndesign,timedesign;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_pin_lock);

        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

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

        this.textView = (TextView) findViewById(R.id.textView);
        this.checkVoiceLock = getIntent().getStringExtra(Constants.LOCK);
        boolean booleanExtra = getIntent().getBooleanExtra("set_pin", false);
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
                if (PinLockActivity.this.mSetPin) {
                    PinLockActivity.this.setPin(str);
                } else {
                    PinLockActivity.this.checkPin(str);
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
        if (intent.hasExtra("textFont")) {
            setTextFont(intent.getStringExtra("textFont"));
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
        getSharedPreferences(PREFERENCES, 0).edit().putString(KEY_PIN, Utils.sha256(str)).apply();
    }

    private String getPinFromSharedPreferences() {
        return getSharedPreferences(PREFERENCES, 0).getString(KEY_PIN, "");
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
                    view.startAnimation(animation);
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
            this.textView.setText(getString(R.string.pinlock_tryagain));
            this.mPinLockView.resetPinLockView();
            this.mFirstPin = "";
        }
    }

    public void checkPin(String str) {
        if (getSharedPreferences("PREFSS", 0).getString("RecoveryClick", "").equals("RecoveryClick")) {
            Intent intent = new Intent(getApplicationContext(), SecurityQuestion.class);
            intent.putExtra("buttonevent", Constants.VOICE_LOCK);
            startActivity(intent);
            finish();
        } else if (Utils.sha256(str).equals(getPinFromSharedPreferences())) {
            setResult(-1);
            if (this.checkVoiceLock.equals(Constants.PIN_APP_LOCK) || this.checkVoiceLock.equals(Constants.PATTERN_APP_LOCK) || this.checkVoiceLock.equals(Constants.CT_APP_LOCK) || this.checkVoiceLock.equals(Constants.APP_LOCK)) {
                SharedPreferences.Editor edit = getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit();
                edit.clear();
                edit.apply();
                startActivity(new Intent(this, PinAppLockActivity.class));
            } else {
                SharedPreferences.Editor edit2 = getSharedPreferences(PREFERENCES, 0).edit();
                edit2.clear();
                edit2.apply();
                startActivity(new Intent(this, PinLockActivity.class));
            }
            finishAndRemoveTask();
        } else {
            shake();
            this.textView.setText(getString(R.string.pinlock_wrongpin));
            this.mPinLockView.resetPinLockView();
        }
    }

    private void shake() {
        ObjectAnimator.ofFloat(this.mPinLockView, "translationX", 0.0f, 25.0f, -25.0f, 25.0f, -25.0f, 15.0f, -15.0f, 6.0f, -6.0f, 0.0f).setDuration(1000L).start();
    }

    private void changeLayoutForSetPin() {
        this.textView.setText(getString(R.string.pinlock_settitle));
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
        setResult(1);
        finish();
    }
////    AD Code

}
