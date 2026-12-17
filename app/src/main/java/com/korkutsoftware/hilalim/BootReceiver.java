package com.korkutsoftware.hilalim;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.korkutsoftware.hilalim.util.AlarmHelper;

/**
 * Dedicated receiver for BOOT_COMPLETED and MY_PACKAGE_REPLACED.
 * Only reschedules prayer alarms and updates widgets—never starts any foreground service.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            AlarmHelper.rescheduleAlarmsFromCache(context);
            PrayerWidgetProvider.updateAllWidgets(context);
        }
    }
}
