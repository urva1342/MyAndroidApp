package com.fusionadapps.voiceapplock.voicescreenlock.GetFile;

import static android.content.Context.NOTIFICATION_SERVICE;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.provider.Settings;

import androidx.core.app.NotificationCompat;

import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.SplashActivity;


class NotificationHelper2 {

    private Context mContext;
    private static String NOTIFICATION_CHANNEL_ID = "2580";
    private static String NAME_IDS = "com_fusionadapps_voiceapplock_voicescreenlock_n";

    NotificationHelper2(Context context) {
        mContext = context;
    }

    void createNotification(String title, String desc, String ida, String nams_ids) {


        NOTIFICATION_CHANNEL_ID=ida;
        NAME_IDS=nams_ids;

        Intent intent = new Intent(mContext, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP );
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK );

//        PendingIntent resultPendingIntent = PendingIntent.getActivity(mContext,
//                0, intent,
//                PendingIntent.FLAG_ONE_SHOT);
        PendingIntent resultPendingIntent = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        {
            resultPendingIntent = PendingIntent.getActivity(mContext, 0,
                    intent, PendingIntent.FLAG_MUTABLE);
        }
        else
        {
            resultPendingIntent = PendingIntent.getActivity(mContext, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);
        }


        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(mContext, NOTIFICATION_CHANNEL_ID);
        mBuilder.setSmallIcon(R.mipmap.ic_launcher);
        mBuilder.setContentTitle(""+title)
                .setContentText(""+desc)
                .setAutoCancel(true)
                .setColor(mContext.getResources().getColor(R.color.colorAccent))
                .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .setContentIntent(resultPendingIntent);

        NotificationManager mNotificationManager = (NotificationManager) mContext.getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel notificationChannel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, NAME_IDS, importance);
            notificationChannel.enableLights(true);
            notificationChannel.setLightColor(Color.RED);
            notificationChannel.enableVibration(true);
            notificationChannel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});
            assert mNotificationManager != null;
            mBuilder.setChannelId(NOTIFICATION_CHANNEL_ID);
            mNotificationManager.createNotificationChannel(notificationChannel);
        }
        assert mNotificationManager != null;
        mNotificationManager.notify(0, mBuilder.build());
    }



}