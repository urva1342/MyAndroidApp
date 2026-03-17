package com.fusionadapps.voiceapplock.voicescreenlock.Prefrence;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MySharedPreference {
    public static final String LOCKED_APP = "locked_app";

    public void saveLocked(Context context, List<String> list) {
        SharedPreferences.Editor edit = context.getSharedPreferences(Constants.MyPREFERENCES, 0).edit();
        edit.putString(LOCKED_APP, new Gson().toJson(list));
        edit.commit();
    }

    public void setcheckservicelock(Context context, boolean z) {
        SharedPreferences.Editor edit = context.getSharedPreferences(Constants.MyPREFERENCES, 0).edit();
        edit.putBoolean("checkservice", z);
        edit.commit();
    }

    public boolean getcheckservicelock(Context context) {
        return context.getSharedPreferences(Constants.MyPREFERENCES, 0).getBoolean("checkservice", false);
    }

    public void addLocked(Context context, String str) {
        ArrayList<String> locked = getLocked(context);
        if (locked == null) {
            locked = new ArrayList<>();
        }
        locked.add(str);
        saveLocked(context, locked);
    }

    public void removeLocked(Context context, String str) {
        ArrayList<String> locked = getLocked(context);
        if (locked != null) {
            locked.remove(str);
            saveLocked(context, locked);
        }
    }

    public ArrayList<String> getLocked(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Constants.MyPREFERENCES, 0);
        if (sharedPreferences.contains(LOCKED_APP)) {
            return new ArrayList<>(Arrays.asList((String[]) new Gson().fromJson(sharedPreferences.getString(LOCKED_APP, null), String[].class)));
        }
        return null;
    }

    public String getPassword(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Constants.MyPREFERENCES, 0);
        return sharedPreferences.contains(Constants.PATTERN_PASSWORD) ? sharedPreferences.getString(Constants.PATTERN_PASSWORD, "") : "";
    }
}
