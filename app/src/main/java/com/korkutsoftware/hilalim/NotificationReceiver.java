package com.korkutsoftware.hilalim;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.korkutsoftware.hilalim.util.AlarmHelper;
import com.korkutsoftware.hilalim.util.DndHelper;

public class NotificationReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "Hilalim_Prayer_Channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            // Re-schedule prayer alarms and ongoing notification after device reboot or app update
            AlarmHelper.rescheduleAlarmsFromCache(context);
            PrayerWidgetProvider.updateAllWidgets(context);
            return;
        }

        String prayerKey = intent.getStringExtra("prayer_key");
        int typeIndex = intent.getIntExtra("type_index", AlarmHelper.TYPE_EXACT);

        if (prayerKey != null) {
            if (typeIndex == AlarmHelper.TYPE_DND_START) {
                DndHelper.enableDndForPrayer(context);
            } else if (typeIndex == AlarmHelper.TYPE_DND_END) {
                DndHelper.restoreDndAfterPrayer(context);
            } else {
                showNotification(context, prayerKey, typeIndex);
            }
            // Ertesi günün alarmlarını yenile ve widget/çubuğu güncelle
            AlarmHelper.rescheduleAlarmsFromCache(context);
            PrayerWidgetProvider.updateAllWidgets(context);
        }
    }

    private void showNotification(Context context, String prayerKey, int typeIndex) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(context.getString(R.string.notification_channel_desc));
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }

        int prayerResId;
        switch (prayerKey) {
            case "fajr":
                prayerResId = R.string.imsak;
                break;
            case "sunrise":
                prayerResId = R.string.gunes;
                break;
            case "dhuhr":
                prayerResId = R.string.ogle;
                break;
            case "asr":
                prayerResId = R.string.ikindi;
                break;
            case "maghrib":
                prayerResId = R.string.aksam;
                break;
            case "isha":
                prayerResId = R.string.yatsi;
                break;
            default:
                prayerResId = R.string.imsak;
                break;
        }

        String prayerName = context.getString(prayerResId);

        SharedPreferences prefs = context.getSharedPreferences("hilalim_prefs", Context.MODE_PRIVATE);
        int customMinutes = prefs.getInt(AlarmHelper.PREF_PRE_CUSTOM_MINUTES, 45);

        String titleText;
        String contentText;
        if (typeIndex == AlarmHelper.TYPE_PRE_45) {
            titleText = context.getString(R.string.notification_pre_custom_title, customMinutes);
            contentText = context.getString(R.string.notification_pre_45_content, prayerName);
        } else if (typeIndex == AlarmHelper.TYPE_PRE_15) {
            titleText = context.getString(R.string.notification_pre_15_title);
            contentText = context.getString(R.string.notification_pre_15_content, prayerName);
        } else {
            titleText = context.getString(R.string.notification_exact_title);
            contentText = context.getString(R.string.notification_exact_content, prayerName);
        }

        boolean ezanEnabled = prefs.getBoolean("notif_ezan_enabled", true);
        int soundIndex = prefs.getInt(EzanPlayerService.PREF_EZAN_SOUND_INDEX, EzanPlayerService.SOUND_CLASSIC);
        boolean willPlayEzan = (typeIndex == AlarmHelper.TYPE_EXACT)
                && ezanEnabled
                && soundIndex != EzanPlayerService.SOUND_SILENT
                && !"sunrise".equals(prayerKey);

        String currentTimeStr = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                .format(new java.util.Date());

        Intent openIntent;
        if (typeIndex == AlarmHelper.TYPE_EXACT) {
            openIntent = new Intent(context, EzanVaktiActivity.class);
            openIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_KEY, prayerKey);
            openIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_NAME, prayerName);
            openIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_TIME, currentTimeStr);
            openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        } else {
            openIntent = new Intent(context, MainActivity.class);
            openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        }

        int contentReqCode = (typeIndex == AlarmHelper.TYPE_EXACT) ? 101 : 100;
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                contentReqCode,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_mosque)
                .setContentTitle(titleText)
                .setContentText(contentText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(typeIndex == AlarmHelper.TYPE_EXACT ? NotificationCompat.CATEGORY_ALARM : NotificationCompat.CATEGORY_REMINDER)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (willPlayEzan) {
            Intent stopIntent = new Intent(context, EzanPlayerService.class);
            stopIntent.setAction(EzanPlayerService.ACTION_STOP_EZAN);
            PendingIntent stopPendingIntent = PendingIntent.getService(
                    context,
                    102,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            builder.addAction(R.drawable.ic_stop, context.getString(R.string.ezan_stop_action), stopPendingIntent);
            builder.setOngoing(true);
            builder.setFullScreenIntent(pendingIntent, true);
        }

        int notificationId = (typeIndex == AlarmHelper.TYPE_EXACT)
                ? EzanPlayerService.EXACT_NOTIFICATION_ID
                : (int) (System.currentTimeMillis() % 100000);
        notificationManager.notify(notificationId, builder.build());

        if (willPlayEzan) {
            Intent ezanIntent = new Intent(context, EzanPlayerService.class);
            ezanIntent.setAction(EzanPlayerService.ACTION_PLAY_EZAN);
            ezanIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_KEY, prayerKey);
            ezanIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_NAME, prayerName);
            ezanIntent.putExtra(EzanPlayerService.EXTRA_PRAYER_TIME, currentTimeStr);
            ContextCompat.startForegroundService(context, ezanIntent);
        }
    }
}
