package com.fusionadapps.voiceapplock.voicescreenlock.Utils;

import android.content.Context;
import android.content.SharedPreferences;

public class MySharedPreference {
    private static SharedPreferences.Editor editor;
    private static MySharedPreference mySharedPreference;
    private static SharedPreferences sharedPreferences;

    private MySharedPreference(Context context, String str) {
        SharedPreferences sharedPreferences2 = context.getSharedPreferences(str, 0);
        sharedPreferences = sharedPreferences2;
        SharedPreferences.Editor edit = sharedPreferences2.edit();
        editor = edit;
        edit.apply();
    }

    public static MySharedPreference getMySharedPreference(Context context, String str) {
        if (mySharedPreference == null) {
            mySharedPreference = new MySharedPreference(context, str);
        }
        return mySharedPreference;
    }

    public void setVoiceLockService(boolean z) {
        editor.putBoolean(Constants.VOICE_LOCK_SERVICE, z);
        editor.apply();
    }

    public boolean getVoiceLockService() {
        return sharedPreferences.getBoolean(Constants.VOICE_LOCK_SERVICE, false);
    }

    public void setVoiceLockPassword(String str) {
        editor.putString(Constants.LT_VOICE_LOCK, str);
        editor.apply();
    }

    public void removeeVoiceLockPassword() {
        editor.clear();
        editor.apply();
    }

    public String getVoiceLockPassword() {
        return sharedPreferences.getString(Constants.LT_VOICE_LOCK, "");
    }

    public void removePreference() {
        editor.remove(Constants.LT_VOICE_LOCK);
        editor.apply();
    }
}
