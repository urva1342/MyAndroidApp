package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock;

import android.Manifest;
import android.app.AppOpsManager;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;
import android.provider.Settings;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.FusionAdApps_Class;
import com.fusionadapps.voiceapplock.voicescreenlock.GetFile.Noty_Class;
import com.fusionadapps.voiceapplock.voicescreenlock.LockReceiver;
import com.fusionadapps.voiceapplock.voicescreenlock.PrivacyPolicyActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.RequireClass;
import com.fusionadapps.voiceapplock.voicescreenlock.Service.LockScreenService;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.SecurityQuestion;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.ThemesActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock.VoiceLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Service.AppLockService;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.VideoOptions;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.google.android.ump.UserMessagingPlatform;
import com.google.android.ump.ConsentInformation;

public class AppLockActivity extends AppCompatActivity {

    //Ad
    RelativeLayout rel_native_ad;
    AdRequest native_ad_request;
    NativeAd unified_native_ad;

    ConsentInformation mConsentInformation;
    //Ad

    ImageView menu_btn, setting_btn;
    RequireClass requireclass;

    SwitchCompat LockService;
    Animation animation;
    ImageView back;
    LinearLayout btnAllApplication, btnLockedApplication, SetTheme;
    LinearLayout btnLockActivity;
    private String checkVoicePass;

    SharedPreferences sharedPreferences;

    SwitchCompat switch_lockService;

    MySharedPreference mySharedPreference_VL;
    String str_voiceLock;

    private static final int REQ_PERM = 201;

    private boolean checkAndRequestPermissions() {

        // Overlay
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            startActivity(new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return false;
        }

        // Record Audio
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO}, REQ_PERM);
            return false;
        }

        // Notification (Android 13+)
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_PERM);
                return false;
            }
        }

        // Usage Access
        if (!isUsageGranted()) {
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
            return false;
        }

        return true;
    }

    private boolean isUsageGranted() {
        try {
            ApplicationInfo appInfo = getPackageManager()
                    .getApplicationInfo(getPackageName(), 0);
            AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
            int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                    appInfo.uid, appInfo.packageName);
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) {
            return false;
        }
    }


    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_app_lock);
        animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());

        requireclass = new RequireClass(this);

        Noty_Class.myAlarmDAY(AppLockActivity.this);
        Noty_Class.myAlarmNight(this);

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());

        menu_btn=findViewById(R.id.menu_btn);
        setting_btn=findViewById(R.id.setting_btn);

        mConsentInformation = UserMessagingPlatform.getConsentInformation(this);

        boolean check_european_user = FastSave.getInstance().getBoolean(FusionAdApps_Class.European_Users,false);

        if (check_european_user){
            setting_btn.setVisibility(View.VISIBLE);
        }else {
            setting_btn.setVisibility(View.GONE);
        }

        setting_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);

                boolean is_online = FusionAdApps_Class.isOnline(AppLockActivity.this);
                if(is_online)
                {
                    ConformResetDialog();
                }
                else
                {
                    Toast.makeText(AppLockActivity.this, "Please Turn on your internet connection.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        menu_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);

                PopupMenu popup = new PopupMenu(AppLockActivity.this, view);
                popup.getMenuInflater().inflate(R.menu.menu_main, popup.getMenu());
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    public boolean onMenuItemClick(MenuItem item) {

                        int id = item.getItemId();
                        if (id == R.id.privacy) {

                            Intent intent=new Intent(AppLockActivity.this, PrivacyPolicyActivity.class);
                            startActivity(intent);

                        }
                        else if (id == R.id.Share) {
                            shareTextUrl();
                        }

                        return true;
                    }
                });

                popup.show();//showing popup menu

            }
        });

        initDefine();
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

        btnAllApplication = findViewById(R.id.btnAllApplication);
        btnAllApplication.setOnClickListener(v -> BtnAppLockService(v));

        btnLockActivity = findViewById(R.id.btnLockActivity);
        btnLockActivity.setOnClickListener(v -> BtnLock(v));

        btnLockedApplication = findViewById(R.id.btnLockedApplication);
        btnLockedApplication.setOnClickListener(v -> BtnAppLock(v));

        SetTheme = findViewById(R.id.SetTheme);
        SetTheme.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), ThemesActivity.class)));

        this.switch_lockService = findViewById(R.id.LockService);      // Voice Lock switch
        this.LockService = findViewById(R.id.AppLockService);         // App Lock switch

        final MySharedPreference mySharedPreference =
                MySharedPreference.getMySharedPreference(this, Constants.PREFS);
        this.mySharedPreference_VL = mySharedPreference;

        SharedPreferences pref = getSharedPreferences(Constants.PREFS, MODE_PRIVATE);

// Restore saved states
        switch_lockService.setChecked(mySharedPreference.getVoiceLockService());
        LockService.setChecked(pref.getBoolean("AppLockService", false));

        /* -------- Voice Lock Switch -------- */
        switch_lockService.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (!isVoicePasswordSet()) {
                Toast.makeText(this, "Please Set Password First", Toast.LENGTH_SHORT).show();
                switch_lockService.setChecked(false);
                return;
            }

            if (!checkAndRequestPermissions()) {
                switch_lockService.setChecked(false);
                return;
            }

            mySharedPreference_VL.setVoiceLockService(isChecked);

            if (isChecked) {
                if (Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(new Intent(this, LockScreenService.class));
                } else {
                    startService(new Intent(this, LockScreenService.class));
                }
                Toast.makeText(this, "Voice Lock On", Toast.LENGTH_SHORT).show();
            } else {
                stopService(new Intent(this, LockScreenService.class));
                Toast.makeText(this, "Voice Lock Off", Toast.LENGTH_SHORT).show();
            }
        });

        /* -------- App Lock Switch -------- */
        LockService.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (!isVoicePasswordSet()) {
                Toast.makeText(this, "Please Set Password First", Toast.LENGTH_SHORT).show();
                LockService.setChecked(false);
                return;
            }

            if (!checkAndRequestPermissions()) {
                switch_lockService.setChecked(false);
                return;
            }

            pref.edit().putBoolean("AppLockService", isChecked).apply();

            if (isChecked) {

                mySharedPreference.setVoiceLockService(true);
                SharedPreferences.Editor edit = AppLockActivity.this.getSharedPreferences("MyPref", 0).edit();
                edit.putInt("checkPin", 0);
                edit.apply();
                LockReceiver lockReceiver = new LockReceiver();
                IntentFilter intentFilter = new IntentFilter();
                intentFilter.addAction("android.intent.action.SCREEN_ON");
                intentFilter.addAction("android.intent.action.SCREEN_OFF");
                AppLockActivity.this.registerReceiver(lockReceiver, intentFilter);
                if (Build.VERSION.SDK_INT >= 30) {
                    startForegroundService(new Intent(this, AppLockService.class));
                } else {
                    startService(new Intent(this, AppLockService.class));
                }
                Toast.makeText(this, "App Lock On", Toast.LENGTH_SHORT).show();
            } else {
                stopService(new Intent(this, AppLockService.class));
                Toast.makeText(this, "App Lock Off", Toast.LENGTH_SHORT).show();
            }
        });

//        back = findViewById(R.id.back);
//        back.setOnClickListener(v -> {
//            v.startAnimation(animation);
//            onBackPressed();
//        });
    }

    private boolean isVoicePasswordSet() {
        String pass = getSharedPreferences(Constants.MyPREFERENCES, MODE_PRIVATE)
                .getString(Constants.VOICE_PASSWORD, "");
        return !pass.equals("");
    }


    public void BtnAppLockService(View view) {
        view.startAnimation(animation);
        startActivity(new Intent(this, AppListActivity.newInstance(Constants.ALL_APPS).getClass()));
    }

    public void BtnLock(View view) {
        view.startAnimation(animation);
//        startActivity(new Intent(this, SetLockActivity.class));

        if (!checkAndRequestPermissions()) return;

        int i = AppLockActivity.this.getSharedPreferences("mypref", 0).getInt("checkclick1", 0);
        Log.i("check_click:", "" + i);
        if (i == 1) {
            startActivity(new Intent(this, SetLockActivity.class));
            return;
        }
        Intent intent = new Intent(AppLockActivity.this.getApplicationContext(), SecurityQuestion.class);
        intent.putExtra("buttonevent", Constants.APP_LOCK);
        AppLockActivity.this.startActivity(intent);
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
            intent.putExtra("setVoiceLockCheck", 1);
        }
        startActivity(intent);
    }

    public void BtnAppLock(View view) {
        view.startAnimation(animation);
        startActivity(new Intent(this, AppListActivity.newInstance(Constants.LOCKED).getClass()));
    }

    public void SwitchOnOff(SharedPreferences.Editor editor, CompoundButton compoundButton, boolean isChecked) {
        String voicePass = getSharedPreferences(Constants.MyPREFERENCES, MODE_PRIVATE)
                .getString(Constants.VOICE_PASSWORD, "");
        this.checkVoicePass = voicePass;

        // Check if password is set
        if (voicePass.equals("")) {
            LockService.setChecked(false);
            Toast.makeText(getApplicationContext(), "Please Set the Password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isChecked) {
            // Turn ON service
            editor.putBoolean("AppLockService", true);
            editor.apply();

            SharedPreferences.Editor edit = getSharedPreferences("MyPref", MODE_PRIVATE).edit();
            edit.putInt("checkPin", 0);
            edit.apply();

            if (Build.VERSION.SDK_INT >= 30) {
                startForegroundService(new Intent(this, AppLockService.class));
            } else {
                startService(new Intent(this, AppLockService.class));
            }

            Toast.makeText(getApplicationContext(), "AppService On", Toast.LENGTH_SHORT).show();

        } else {
            // Turn OFF service (THIS WAS MISSING)
            editor.putBoolean("AppLockService", false);
            editor.apply();

            stopService(new Intent(getApplicationContext(), AppLockService.class));

            Toast.makeText(getApplicationContext(), "AppService Off", Toast.LENGTH_SHORT).show();
        }
    }

    ///New settiings code
    public void ConformResetDialog() {
        final Dialog dialog = new Dialog(AppLockActivity.this, R.style.TransparentBackground);
        dialog.setContentView(R.layout.gdpr_dialog);

        RelativeLayout reset_btn = (RelativeLayout) dialog.findViewById(R.id.reset_btn);
        RelativeLayout cancel_btn = (RelativeLayout) dialog.findViewById(R.id.cancel_btn);

        cancel_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);

                if (mConsentInformation != null) {
                    mConsentInformation.reset();
                    Toast.makeText(AppLockActivity.this, "GDPR Consent reset successfully!", Toast.LENGTH_SHORT).show();
                }

                dialog.dismiss();
            }
        });

        reset_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);

                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void shareTextUrl() {
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);

        share.putExtra(Intent.EXTRA_SUBJECT, "" + getResources().getString(R.string.app_name));
        share.putExtra(Intent.EXTRA_TEXT, "" + FusionAdApps_Class.share_link + getPackageName());

        startActivity(Intent.createChooser(share, "" + getResources().getString(R.string.app_name)));
    }

    @Override
    public void onBackPressed() {
        Exitdialog();
    }

    public void Exitdialog() {
        final Dialog dialog = new Dialog(AppLockActivity.this, R.style.TransparentBackground);
        dialog.setContentView(R.layout.exit_dialog);

        RelativeLayout exit = (RelativeLayout) dialog.findViewById(R.id.exit);
        RelativeLayout rateus = (RelativeLayout) dialog.findViewById(R.id.rateus);
        RelativeLayout cancel = (RelativeLayout) dialog.findViewById(R.id.cancel);

        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);
                dialog.dismiss();
                finishAffinity();
            }
        });

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);
                dialog.dismiss();
                finishAffinity();

            }
        });

        rateus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);
                Uri uri = Uri.parse("market://details?id=" + getPackageName());
                Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);

                goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                        Intent.FLAG_ACTIVITY_NEW_DOCUMENT |
                        Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                try {
                    startActivity(goToMarket);
                } catch (ActivityNotFoundException e) {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("" + FusionAdApps_Class.rate_us_link + getPackageName())));
                }

                dialog.dismiss();
            }
        });

        dialog.show();
    }

    //    AD
    @Override
    protected void onResume()
    {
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
            LoadUnifiedNativeAd();

        }
        else
        {
            // Hide Ads
            HideViews();
        }
    }

    private void HideViews()
    {
        rel_native_ad = (RelativeLayout) findViewById(R.id.ad_view);
        rel_native_ad.setVisibility(View.GONE);
    }

    private void LoadUnifiedNativeAd()
    {
        AdLoader.Builder builder = new AdLoader.Builder(this, FusionAdApps_Class.ad_mob_native_ad_id);
        builder.forNativeAd(new NativeAd.OnNativeAdLoadedListener()
        {
            @Override
            public void onNativeAdLoaded(NativeAd nativeAd)
            {
                FrameLayout frameLayout = (FrameLayout) findViewById(R.id.native_ad_layout);
                NativeAdView adView = (NativeAdView) getLayoutInflater().inflate(R.layout.native_ad_layout, null);
                PopulateAdMobNativeAdView(nativeAd, adView);
                frameLayout.removeAllViews();
                frameLayout.addView(adView);
            }
        });
        VideoOptions videoOptions = new VideoOptions.Builder()
                .setStartMuted(true)
                .build();
        com.google.android.gms.ads.nativead.NativeAdOptions adOptions = new com.google.android.gms.ads.nativead.NativeAdOptions.Builder()
                .setVideoOptions(videoOptions)
                .build();
        builder.withNativeAdOptions(adOptions);
        AdLoader adLoader = builder.withAdListener(new AdListener()
        {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError)
            {
                super.onAdFailedToLoad(loadAdError);
                Log.e("Unified Native:", "Failed to load native ad!");
            }
        }).build();

//        Bundle non_personalize_bundle = new Bundle();
//        non_personalize_bundle.putString("npa", "1");
//        boolean is_show_non_personalize = FastSave.getInstance().getBoolean(DSProductWork_Class.Check_Ad_Type,false);
//        if(is_show_non_personalize)
//        {
//            native_ad_request = new AdRequest.Builder().addNetworkExtrasBundle(AdMobAdapter.class, non_personalize_bundle).build();
//        }
//        else
//        {
//
//        }
        native_ad_request = new AdRequest.Builder().build();
        adLoader.loadAd(native_ad_request);
    }

    private void PopulateAdMobNativeAdView(NativeAd nativeAd, NativeAdView adView)
    {
        unified_native_ad = nativeAd;


        adView.setHeadlineView(adView.findViewById(R.id.main_title_txt));
        adView.setBodyView(adView.findViewById(R.id.body_txt));
        adView.setCallToActionView(adView.findViewById(R.id.actionle_btn));
        adView.setIconView(adView.findViewById(R.id.app_icon_img));
        adView.setPriceView(adView.findViewById(R.id.price_txt));
        adView.setStarRatingView(adView.findViewById(R.id.rating_stars));
        adView.setStoreView(adView.findViewById(R.id.store_txt));
        adView.setAdvertiserView(adView.findViewById(R.id.advertiser_txt));

        MediaView mediaView = adView.findViewById(R.id.media_view_layout);
        adView.setMediaView(mediaView);


        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
        ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());


        if (nativeAd.getBody() == null) {
            adView.getBodyView().setVisibility(View.INVISIBLE);
        } else {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (nativeAd.getIcon() == null) {
            adView.getIconView().setVisibility(View.GONE);
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(
                    nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getPrice() == null) {
            adView.getPriceView().setVisibility(View.INVISIBLE);
        } else {
            adView.getPriceView().setVisibility(View.VISIBLE);
            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
        }

        if (nativeAd.getStore() == null) {
            adView.getStoreView().setVisibility(View.INVISIBLE);
        } else {
            adView.getStoreView().setVisibility(View.VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }

        if (nativeAd.getStarRating() == null) {
            adView.getStarRatingView().setVisibility(View.INVISIBLE);
        } else {
            ((RatingBar) adView.getStarRatingView())
                    .setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getAdvertiser() == null) {
            adView.getAdvertiserView().setVisibility(View.INVISIBLE);
        } else {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(View.VISIBLE);
        }


        adView.getBodyView().setVisibility(View.GONE);
        adView.getStarRatingView().setVisibility(View.GONE);
        adView.getAdvertiserView().setVisibility(View.VISIBLE);
        adView.getStoreView().setVisibility(View.GONE);
        adView.getPriceView().setVisibility(View.GONE);

        adView.setNativeAd(nativeAd);
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();

        if(unified_native_ad != null)
        {
            //   Log.e("Destroy :","Native Ad destroyed...");
            unified_native_ad.destroy();
        }
    }

    @Override
    protected void onPause()
    {
        super.onPause();

        if(unified_native_ad != null)
        {
            //  Log.e("Pause :","Native Ad paused...");
            unified_native_ad.destroy();
        }
    }
    //////Ads

}
