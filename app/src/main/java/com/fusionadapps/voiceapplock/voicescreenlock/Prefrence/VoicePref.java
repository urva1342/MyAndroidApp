package com.fusionadapps.voiceapplock.voicescreenlock.Prefrence;

import android.content.Context;

public class VoicePref {

    private static final String PREF_NAME = "VOICE_PREF";
    private static final String KEY_LANG = "voice_lang";

    // Save
    public static void save(Context context, String langCode) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANG, langCode)
                .apply();
    }

    // Get
    public static String get(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANG, "en"); // default English
    }

}

