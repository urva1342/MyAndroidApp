package com.fusionadapps.voiceapplock.voicescreenlock;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppLockActivity;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class SplashActivity extends AppCompatActivity {

    MySharedPreference mySharedPreference;

    String TAG = "SplashActivity :";
    int waiting_second = 3;
    boolean check_play_store_user = true;

    InterstitialAd ad_mob_interstitial;
    AdRequest interstitial_adRequest;
    boolean Ad_Show = false;

    ConsentInformation mConsentInformation;
    ConsentForm mConsentForm;
    private final AtomicBoolean isMobileAdsInitializeCalled = new AtomicBoolean(false);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }
        FastSave.init(getApplicationContext());

        mySharedPreference = MySharedPreference.getMySharedPreference(this, Constants.PREFS);

        check_play_store_user = verifyInstallerId(getApplicationContext());
        check_play_store_user = true;
        FastSave.getInstance().saveBoolean(FusionAdApps_Class.Check_Google_Play_Store, check_play_store_user);

        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
            }
        });

        DoConsentProcess();
        applyDisplayCutouts();
    }

    private void applyDisplayCutouts() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());

            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    public static boolean verifyInstallerId(Context context) {
        // A list with valid installers package name
        List<String> validInstallers = new ArrayList<>(Arrays.asList("com.android.vending", "com.google.android.feedback"));
        // The package name of the app that has installed your app
        final String installer = context.getPackageManager().getInstallerPackageName(context.getPackageName());
        // true if your app has been downloaded from Play Store
        return installer != null && validInstallers.contains(installer);
    }

    private void DoConsentProcess() {
        // For Testing Start //
        /*String android_id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        String deviceId = md5(android_id).toUpperCase();

        ConsentDebugSettings debugSettings = new ConsentDebugSettings.Builder(this)
                .setDebugGeography(ConsentDebugSettings
                        .DebugGeography
                        .DEBUG_GEOGRAPHY_EEA)
                .addTestDeviceHashedId(deviceId)
                .build();*/
        // For Testing End //

        // Set tag for underage of consent. Here false means users are not underage.
        ConsentRequestParameters params = new ConsentRequestParameters.Builder()
                //.setConsentDebugSettings(debugSettings)
                .setTagForUnderAgeOfConsent(false)
                .build();

        mConsentInformation = UserMessagingPlatform.getConsentInformation(this);
        mConsentInformation.requestConsentInfoUpdate(
                this,
                params,
                new ConsentInformation.OnConsentInfoUpdateSuccessListener() {
                    @Override
                    public void onConsentInfoUpdateSuccess() {
                        if (mConsentInformation.getConsentStatus() == ConsentInformation.ConsentStatus.NOT_REQUIRED) {
                            FastSave.getInstance().saveBoolean(FusionAdApps_Class.European_Users, false);
                            Log.e(TAG, "User Consent not required!");
                        } else {
                            FastSave.getInstance().saveBoolean(FusionAdApps_Class.European_Users, true);
                            Log.e(TAG, "User Consent required!");
                        }

                        // The consent information state was updated.
                        // You are now ready to check if a form is available.
                        if (mConsentInformation.isConsentFormAvailable()) {
                            Log.e(TAG, "Consent Form needed!");
                            FastSave.getInstance().saveBoolean(FusionAdApps_Class.European_Users, true);
                            LoadConsentForm();
                        } else {
                            Log.e(TAG, "Consent From not needed!");
                            ContinueAdsProcess();
                        }

                        if (mConsentInformation.canRequestAds()) {
                            initializeMobileAdsSdk();
                        }
                    }
                },
                new ConsentInformation.OnConsentInfoUpdateFailureListener() {
                    @Override
                    public void onConsentInfoUpdateFailure(FormError formError) {
                        // Handle the error.
                        ErrorProcess();
                    }
                });
    }

    public void LoadConsentForm() {
        UserMessagingPlatform.loadConsentForm(
                this, new UserMessagingPlatform.OnConsentFormLoadSuccessListener() {
                    @Override
                    public void onConsentFormLoadSuccess(ConsentForm consentForm) {
                        mConsentForm = consentForm;
                        if (mConsentInformation.getConsentStatus() == ConsentInformation.ConsentStatus.REQUIRED) {
                            consentForm.show(SplashActivity.this,
                                    new ConsentForm.OnConsentFormDismissedListener() {
                                        @Override
                                        public void onConsentFormDismissed(FormError formError) {
                                            // Handle dismissal by reloading form.
                                            LoadConsentForm();


                                            FastSave.getInstance().saveBoolean(FusionAdApps_Class.ADS_CONSENT_SET_KEY, true);
                                            ContinueAdsProcess();
                                        }
                                    });
                        }
                    }
                },
                new UserMessagingPlatform.OnConsentFormLoadFailureListener() {
                    @Override
                    public void onConsentFormLoadFailure(FormError formError) {
                        // Handle the error.
                        ErrorProcess();
                    }
                });
    }

    private void initializeMobileAdsSdk() {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            Log.e(TAG, "Mobile Ads already initialized!");
            return;
        }

        // Initialize the Google Mobile Ads SDK.
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
                Log.e("Mobile Ads :", "Mobile Ads initialize complete!");
            }
        });

        // Request an ad.

        ContinueAdsProcess();
    }

    private void ErrorProcess() {
        boolean is_hide_ads = FastSave.getInstance().getBoolean(FusionAdApps_Class.Full_Ad_Hide, false);
        if (!is_hide_ads) {
            ContinueAdsProcess();
        } else {
            ContinueWithoutAdsProcess();
        }
    }

    public static final String md5(final String s) {
        try {
            // Create MD5 Hash
            MessageDigest digest = MessageDigest
                    .getInstance("MD5");
            digest.update(s.getBytes());
            byte messageDigest[] = digest.digest();

            // Create Hex String
            StringBuffer hexString = new StringBuffer();
            for (int i = 0; i < messageDigest.length; i++) {
                String h = Integer.toHexString(0xFF & messageDigest[i]);
                while (h.length() < 2)
                    h = "0" + h;
                hexString.append(h);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }

    private void ContinueAdsProcess() {
        Log.e("SplashScreen", "Continue Ads process call!");
        boolean is_g_user = FastSave.getInstance().getBoolean(FusionAdApps_Class.Check_Google_Play_Store, false);
        if (is_g_user) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                // Using handler with postDelayed called runnable run method
                @Override
                public void run() {
                    if (Ad_Show) {
                        HomeScreen();
                    }
                }
            }, 15 * 1000); // wait for 5 seconds

            LoadAdMobInterstitialAd();
        } else {
            ContinueWithoutAdsProcess();
        }
    }

    private void ContinueWithoutAdsProcess() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            // Using handler with postDelayed called runnable run method
            @Override
            public void run() {
                HomeScreen();
            }
        }, waiting_second * 1000); // wait for 3 seconds
    }

    private void LoadAdMobInterstitialAd() {
        interstitial_adRequest = new AdRequest.Builder().build();
        Ad_Show = true;

        //Interstitial Ad Start //
        InterstitialAd.load(this, FusionAdApps_Class.ad_mob_interstitial_id, interstitial_adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(InterstitialAd interstitialAd) {
                ad_mob_interstitial = interstitialAd;
                if (Ad_Show) {
                    if (ProcessLifecycleOwner.get().getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED)) {
                        HomeScreenWithoutFinish();
                        Ad_Show = false;
                        DisplayInterstitialAd();
                        overridePendingTransition(0, 0);
                    }
                }
            }

            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                // Handle the error
                ad_mob_interstitial = null;
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    // Using handler with postDelayed called runnable run method
                    @Override
                    public void run() {
                        if (Ad_Show) {
                            HomeScreen();
                        }
                    }
                }, 3 * 1000); // wait for 5 seconds
            }
        });
        //Interstitial Ad End //
    }

    private void DisplayInterstitialAd() {
        if (ad_mob_interstitial != null) {
            ad_mob_interstitial.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    Log.e("TAG", "The ad was dismissed.");
                    finish();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(AdError adError) {
                    Log.e("TAG", "The ad failed to show.");
                }

                @Override
                public void onAdShowedFullScreenContent() {
                    ad_mob_interstitial = null;
                    Log.e("TAG", "The ad was shown.");
                }
            });
        }
        ad_mob_interstitial.show(SplashActivity.this);
    }

    private void HomeScreenWithoutFinish() {
        Ad_Show = false;

        AppHelper.Check =  "Splash";

        boolean isOn = mySharedPreference.getVoiceLockService();
        if (isOn) {
            Intent intent = new Intent(this, app_lock_voice2.class);
            intent.putExtra("voiceapplock", Constants.LOCK);
            startActivity(intent);
        } else {
            startActivity(new Intent(this, AppLockActivity.class));

        }

        finish();
    }

    private void HomeScreen() {
        Ad_Show = false;

        AppHelper.Check =  "Splash";

        boolean isOn = mySharedPreference.getVoiceLockService();
        if (isOn) {
            Intent intent = new Intent(this, app_lock_voice2.class);
            intent.putExtra("voiceapplock", Constants.LOCK);
            startActivity(intent);
        } else {
            startActivity(new Intent(this, AppLockActivity.class));

        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
//        ExitApp();
    }

    private void ExitApp() {
        moveTaskToBack(true);
        finish();
        int pid = android.os.Process.myPid();
        android.os.Process.killProcess(pid);
        System.exit(0);
    }
}