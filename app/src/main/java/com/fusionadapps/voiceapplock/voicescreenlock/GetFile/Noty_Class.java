package com.fusionadapps.voiceapplock.voicescreenlock.GetFile;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;
import java.util.Date;

public class Noty_Class {

    public static void myAlarmDAY(Activity act) {

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 9);
        calendar.set(Calendar.MINUTE, 16 );
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTime().compareTo(new Date()) < 0)
            calendar.add(Calendar.DAY_OF_MONTH, 1);

        Intent intent = new Intent(act, GetInnerFile.class);
      //  PendingIntent pendingIntent = PendingIntent.getBroadcast(act, 2070, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        PendingIntent pendingIntent = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        {
            pendingIntent = PendingIntent.getBroadcast(act, 8025,
                    intent, PendingIntent.FLAG_MUTABLE);
        }
        else
        {
            pendingIntent = PendingIntent.getBroadcast(act, 8025,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);
        }

        AlarmManager alarmManager = (AlarmManager) act.getSystemService(act.ALARM_SERVICE);

        if (alarmManager != null) {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent);
        }
    }

    public static void myAlarmNight(Activity ctx) {

        Calendar calendar_n = Calendar.getInstance();
        calendar_n.set(Calendar.HOUR_OF_DAY, 20);
        calendar_n.set(Calendar.MINUTE, 23);
        calendar_n.set(Calendar.SECOND, 0);
        calendar_n.set(Calendar.MILLISECOND, 0);


        if (calendar_n.getTime().compareTo(new Date()) < 0)
        {
            calendar_n.add(Calendar.DAY_OF_MONTH, 1);
        }


        Intent intent_n = new Intent(ctx, GetFolder.class);
      //  PendingIntent pendingIntent_n = PendingIntent.getBroadcast(ctx, 7020, intent_n, PendingIntent.FLAG_UPDATE_CURRENT);

        PendingIntent pendingIntent_n = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        {
            pendingIntent_n = PendingIntent.getBroadcast(ctx, 2580,
                    intent_n, PendingIntent.FLAG_MUTABLE);
        }
        else
        {
            pendingIntent_n = PendingIntent.getBroadcast(ctx, 2580,
                    intent_n, PendingIntent.FLAG_UPDATE_CURRENT);
        }
        

        AlarmManager alarmManager_n = (AlarmManager) ctx.getSystemService(ctx.ALARM_SERVICE);

        if (alarmManager_n != null) {
            alarmManager_n.setRepeating(AlarmManager.RTC_WAKEUP, calendar_n.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent_n);

        }
    }

    public static void set_noty(Context context){
        NotificationHelper notificationHelper = new NotificationHelper(context);
        notificationHelper.createNotification("Lock your App Now","Click here to set Lock on Your Apps..","8025","com_fusionadapps_voiceapplock_voicescreenlock_d");

    }
    public static void set_noty_night(Context context){
        NotificationHelper2 notificationHelper22 = new NotificationHelper2(context);
        notificationHelper22.createNotification("Change Voice Lock Password","Set your new password for voice lock Screen.","2580","com_fusionadapps_voiceapplock_voicescreenlock_n");
    }

}
