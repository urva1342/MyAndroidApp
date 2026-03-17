package com.fusionadapps.voiceapplock.voicescreenlock.Utils;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppLockActivity;

public class NotificationUtil {
    private static final String NOTIFICATION_CHANNEL_ID = "25465546545";

    public static void createNotification(Service service, String str, String str2) {
        Intent intent = new Intent(service, AppLockActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent activity = PendingIntent.getActivity(service, 545, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728);
        NotificationManager notificationManager = (NotificationManager) service.getSystemService(Context.NOTIFICATION_SERVICE);
        Notification build = new NotificationCompat.Builder(service, NOTIFICATION_CHANNEL_ID).setContentTitle(str).setSmallIcon(R.drawable.title_ic).setAutoCancel(false).setContentIntent(activity).setWhen(System.currentTimeMillis()).setPriority(1).build();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, str, NotificationManager.IMPORTANCE_DEFAULT);
            notificationChannel.setSound(null, null);
            notificationChannel.enableLights(false);
            notificationChannel.setLightColor(-16776961);
            notificationChannel.enableVibration(true);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        if (Build.VERSION.SDK_INT > 29) {
            service.startForeground(2323, build, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
        } else {
            service.startForeground(2323, build);
        }
    }

    public static void cancelNotification(Service service) {
        ((NotificationManager) service.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(145);
    }
}
