package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.PatternLockDemo;

import android.content.Context;
import android.content.SharedPreferences;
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
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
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
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.takwolf.android.lock9view.Lock9View;

public class PatternLockActivity extends AppCompatActivity {

    //    AD Code
//    RelativeLayout rel_ad_layout;
//    AdRequest banner_adRequest;

    InterstitialAd ad_mob_interstitial;
    AdRequest interstitial_adRequest;

    String action_name = "001y1";
    String BACK = "0iue11";
    String NEXT_ACT = "001w11";
    //    AD Code

    String checkVoiceLock;
    Context context;
    SharedPreferences.Editor editor;
    String enteredPassword;
    boolean isEnteringFirstTime = true;
    boolean isEnteringSecondTime = false;
    Lock9View patternLock;
    SharedPreferences sharedPreferences;
    TextView textView;
    Animation animation;

    RelativeLayout voicedesign,pindesign,patterndesign,timedesign;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        requestWindowFeature(1);
        getWindow().setFlags(1024, 1024);
        this.context = getApplicationContext();
        setContentView(R.layout.activity_pattern_lock);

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

        pindesign = (RelativeLayout) findViewById(R.id.pindesign);
        patterndesign = (RelativeLayout) findViewById(R.id.patterndesign);
        timedesign = (RelativeLayout) findViewById(R.id.timedesign);
        voicedesign = (RelativeLayout) findViewById(R.id.voicedesign);
        pindesign.setVisibility(View.GONE);
        patterndesign.setVisibility(View.GONE);
        timedesign.setVisibility(View.GONE);
        voicedesign.setVisibility(View.GONE);

        SharedPreferences sharedPreferences = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        this.checkVoiceLock = getIntent().getStringExtra(Constants.LOCK);
        Log.d("checkIntent", "" + this.checkVoiceLock);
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
        this.patternLock = (Lock9View) findViewById(R.id.lock_view_circle);
        this.textView = (TextView) findViewById(R.id.textPassword);
        getLock9View();
    }

    private void getLock9View() {
        this.patternLock.setGestureCallback(new Lock9View.GestureCallback() {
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

                PatternLockActivity.this.SetMatch(patternString);

            }
        });
    }

    public void SetMatch(String str) {
        if (this.checkVoiceLock.equals(Constants.PATTERN_VOICE_LOCK)) {
            if (this.isEnteringFirstTime) {
                this.enteredPassword = str;
                this.isEnteringFirstTime = false;
                this.isEnteringSecondTime = true;
                this.textView.setText(R.string.re_draw_pattern);
            } else if (this.isEnteringSecondTime) {
                if (this.enteredPassword.matches(str)) {
                    SharedPreferences.Editor edit = getSharedPreferences("PATTERN", 0).edit();
                    edit.putString(Constants.PATTERN_PASSWORD, this.enteredPassword);
                    edit.apply();

                    AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentBackground);
                    View inflate = getLayoutInflater().inflate(R.layout.custom_msg, (ViewGroup) null);

                    ((TextView) inflate.findViewById(R.id.textsuccess)).setText("Set Pattern Successfully");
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

//                    finish();
                    return;
                }
                Toast.makeText(getApplicationContext(), "Both Pattern did not match - Try again", Toast.LENGTH_SHORT).show();
                this.isEnteringFirstTime = true;
                this.isEnteringSecondTime = false;
                this.textView.setText(R.string.draw_pattern);
            }
        } else if (this.checkVoiceLock.equals(Constants.PATTERN_APP_LOCK)) {
            if (this.isEnteringFirstTime) {
                this.enteredPassword = str;
                this.isEnteringFirstTime = false;
                this.isEnteringSecondTime = true;
                this.textView.setText(R.string.re_draw_pattern);
            } else if (this.isEnteringSecondTime) {
                if (this.enteredPassword.matches(str)) {
                    this.editor.putString(Constants.PATTERN_PASSWORD, this.enteredPassword);
                    this.editor.apply();

                    AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentBackground);
                    View inflate = getLayoutInflater().inflate(R.layout.custom_msg, (ViewGroup) null);

                    ((TextView) inflate.findViewById(R.id.textsuccess)).setText("Set Pattern Successfully");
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

//                    finish();
                    return;
                }
                Toast.makeText(getApplicationContext(), "Both Pattern did not match - Try again", Toast.LENGTH_SHORT).show();
                this.isEnteringFirstTime = true;
                this.isEnteringSecondTime = false;
                this.textView.setText(R.string.draw_pattern);
            }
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
        finish();
    }
////    AD Code

}
