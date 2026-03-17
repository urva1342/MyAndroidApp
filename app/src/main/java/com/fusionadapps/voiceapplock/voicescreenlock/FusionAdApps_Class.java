package com.fusionadapps.voiceapplock.voicescreenlock;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

public class FusionAdApps_Class {

//    public static String ad_mob_pub_id = "pub-4685135607309655";
//    public static String ad_mob_banner_id = "ca-app-pub-4685135607309655/3880304290";
//    public static String ad_mob_interstitial_id = "ca-app-pub-4685135607309655/2734743585";
//
    public static String ad_mob_pub_id = "";
    public static String ad_mob_banner_id = "ca-app-pub-3940256099942544/6300978111";
    public static String ad_mob_interstitial_id = "ca-app-pub-3940256099942544/1033173712";
    public static String ad_mob_native_ad_id = "ca-app-pub-3940256099942544/2247696110";

    public static final String European_Users = "00w";
    public static final String Full_Ad_Hide = "01q";
    public static final String Check_Ad_Type = "00e";
    public static final String Check_Ad_Consent = "00g";

    public static final String rate_us_link = "http://play.google.com/store/apps/details?id=";
    public static final String share_link = "http://play.google.com/store/apps/details?id=";

    public static final String ADS_CONSENT_SET_KEY = "00wq";
    public static final String Check_Google_Play_Store = "00i";

    public static boolean is_online;
    public static boolean isOnline(Context mContext)
    {
        ConnectivityManager cm = (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()
                && cm.getActiveNetworkInfo().isAvailable()
                && cm.getActiveNetworkInfo().isConnected())
        {
            is_online = true;
            return is_online;
        }
        else
        {
            is_online = false;
            return is_online;
        }
    }

}
