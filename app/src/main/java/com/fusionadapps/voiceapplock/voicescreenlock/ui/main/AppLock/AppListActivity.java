package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock;

import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.Adapter.ApplicationListAdapter;
import com.fusionadapps.voiceapplock.voicescreenlock.Adapter.GetListOfAppsAsyncTask;
import com.fusionadapps.voiceapplock.voicescreenlock.Data.AppInfo;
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

import java.util.ArrayList;
import java.util.List;


public class AppListActivity extends AppCompatActivity {

    //    AD Code
    RelativeLayout rel_ad_layout;
    AdRequest banner_adRequest;

    InterstitialAd ad_mob_interstitial;
    AdRequest interstitial_adRequest;

    String action_name = "001y1";
    String BACK = "0iue11";
    String NEXT_ACT = "001w11";
    //    AD Code

    static String requiredAppsType;
    Animation animation;
    ImageView back;
    DBHelper db;
    SharedPreferences.Editor editor;
    List<AppInfo> list;
    private ApplicationListAdapter mAdapter;
    private RecyclerView mRecyclerView;
    ProgressDialog progressDialog;
    SharedPreferences sharedPreferences;
    TextView txtNotFound;

    public static AppListActivity newInstance(String str) {
        requiredAppsType = str;
        return new AppListActivity();
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_app_list);
        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());

        this.db = new DBHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        ProgressDialog progressDialog = new ProgressDialog(this);
        this.progressDialog = progressDialog;
        progressDialog.setMessage("Loading Apps ...");
        this.progressDialog.setCancelable(false);
        this.mRecyclerView = (RecyclerView) findViewById(R.id.my_recycler_view);
        this.txtNotFound = (TextView) findViewById(R.id.txtNotFound);
        this.mRecyclerView.setHasFixedSize(true);
        this.list = new ArrayList();
        this.mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        GetListOfAppsAsyncTask getListOfAppsAsyncTask = new GetListOfAppsAsyncTask(this);
        Log.d("requiredAppsType", "" + requiredAppsType);
        getListOfAppsAsyncTask.execute(requiredAppsType);
        ApplicationListAdapter applicationListAdapter = new ApplicationListAdapter(this.list, this, requiredAppsType);
        this.mAdapter = applicationListAdapter;
        this.mRecyclerView.setAdapter(applicationListAdapter);
        this.back = (ImageView) findViewById(R.id.back);
        this.back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(AppListActivity.this.animation);
                AppListActivity.this.onBackPressed();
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

    public void showProgressBar() {
        this.mRecyclerView.setVisibility(View.INVISIBLE);
        this.progressDialog.show();
    }

    public void hideProgressBar() {
        try {
            ProgressDialog progressDialog = this.progressDialog;
            if (progressDialog != null && progressDialog.isShowing()) {
                this.progressDialog.dismiss();
                this.mRecyclerView.setVisibility(View.VISIBLE);
            }
        } catch (Exception unused) {
        } catch (Throwable th) {
            this.progressDialog = null;
            throw th;
        }
        this.progressDialog = null;
    }

    public void updateData(List<AppInfo> list) {
        this.list.clear();
        this.list.addAll(list);
        if (!list.isEmpty()) {
            this.txtNotFound.setVisibility(View.GONE);
        } else {
            this.txtNotFound.setVisibility(View.VISIBLE);
        }
        this.mAdapter.notifyDataSetChanged();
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
