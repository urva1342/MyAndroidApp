package com.fusionadapps.voiceapplock.voicescreenlock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import com.fusionadapps.voiceapplock.voicescreenlock.Service.LockScreenService;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.MySharedPreference;

public class newLockReceiver extends BroadcastReceiver {
    public static boolean checks = false;

    public void lock(Context context) {

        AppHelper.Check = "reciver";
        Toast.makeText(context, "reciver", Toast.LENGTH_SHORT).show();
        context.startService(new Intent(context, LockScreenService.class));
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!MySharedPreference.getMySharedPreference(context, Constants.PREFS).getVoiceLockService() || checks) {
            return;
        }
        Log.i("checkitent", "Screen went SCREEN_ON" + checks);
        lock(context);
        checks = true;
    }
}
