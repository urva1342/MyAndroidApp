package com.fusionadapps.voiceapplock.voicescreenlock.GetFile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class GetInnerFile extends BroadcastReceiver {

@Override
public void onReceive(Context context, Intent intent) {

    Noty_Class.set_noty(context);

   }
}