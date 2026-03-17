package com.fusionadapps.voiceapplock.voicescreenlock.ui.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.FusionAdApps_Class;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.SetLockActivity;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class SecurityQuestion extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    //    AD Code
    RelativeLayout rel_ad_layout;
    AdRequest banner_adRequest;

    InterstitialAd ad_mob_interstitial;
    AdRequest interstitial_adRequest;

    String action_name = "001y1";
    String BACK = "0iue11";
    String NEXT_ACT = "001w11";
    //    AD Code

    String ButtonEvent;
    Spinner RecoveryPasscode;
    LinearLayout Save;
    ImageView back;
    EditText editPassword;
    String[] question = {"Where were you born?", "What is the name of your BFF?", "What is name of your first school?", "What was your childhood nickname?"};
    Animation animation;

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_security_question);

        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());


        initDefine();
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, (int) R.layout.simple_spinner_item, this.question);
        arrayAdapter.setDropDownViewResource(17367049);
        this.RecoveryPasscode.setAdapter((SpinnerAdapter) arrayAdapter);
        this.ButtonEvent = getIntent().getStringExtra("buttonevent");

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
        ImageView imageView = (ImageView) findViewById(R.id.back);
        this.back = imageView;
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                SecurityQuestion.this.Back(view);
            }
        });
        this.editPassword = (EditText) findViewById(R.id.editPassword);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.save);
        this.Save = linearLayout;
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);
                if (!SecurityQuestion.this.editPassword.getText().toString().equals("")) {
                    if (SecurityQuestion.this.ButtonEvent.equals(Constants.APP_LOCK)) {
                        SharedPreferences.Editor edit = SecurityQuestion.this.getSharedPreferences("mypref", 0).edit();
                        edit.putInt("checkclick1", 1);
                        edit.apply();
                        String obj = SecurityQuestion.this.editPassword.getText().toString();
                        Log.d("pass", "" + obj);
                        edit.putString("passwordapp", obj);
                        edit.apply();
                        Intent intent = new Intent(SecurityQuestion.this.getApplicationContext(), SetLockActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
                        SecurityQuestion.this.startActivity(intent);
                        SecurityQuestion.this.finish();
                        finish();
                    } else {
                        SharedPreferences.Editor edit2 = SecurityQuestion.this.getSharedPreferences("mypref", 0).edit();
                        edit2.putInt("checkclick", 1);
                        edit2.apply();
                        String obj2 = SecurityQuestion.this.editPassword.getText().toString();
                        Log.d("pass", "" + obj2);
                        edit2.putString(Constants.PATTERN_PASSWORD, obj2);
                        edit2.apply();
                        Intent intent = new Intent(SecurityQuestion.this.getApplicationContext(), SetLockActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
                        SecurityQuestion.this.startActivity(intent);
                        SecurityQuestion.this.finish();
                        finish();
                    }
                    finish();
                    return;
                }
                SecurityQuestion.this.editPassword.setError("Please Enter Answer");
            }
        });
        Spinner spinner = (Spinner) findViewById(R.id.RecoveryPassword);
        this.RecoveryPasscode = spinner;
        spinner.setOnItemSelectedListener(this);
    }

    public void Back(View view) {
        onBackPressed();
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
        if (this.ButtonEvent.equals(Constants.APP_LOCK)) {
            SharedPreferences.Editor edit = getSharedPreferences("mypref", 0).edit();
            edit.putInt("qindexapp", i);
            edit.apply();
        } else {
            SharedPreferences.Editor edit2 = getSharedPreferences("mypref", 0).edit();
            edit2.putInt("qindex", i);
            edit2.apply();
        }
        Toast.makeText(this, this.question[i], Toast.LENGTH_SHORT).show();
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
