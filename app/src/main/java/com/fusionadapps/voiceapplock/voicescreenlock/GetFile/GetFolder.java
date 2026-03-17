package com.fusionadapps.voiceapplock.voicescreenlock.GetFile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class GetFolder extends BroadcastReceiver {

@Override
public void onReceive(Context context, Intent intent) {

    Noty_Class.set_noty_night(context);

   }
}