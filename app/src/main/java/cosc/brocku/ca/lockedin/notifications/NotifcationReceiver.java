package cosc.brocku.ca.lockedin.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent != null ? intent.getStringExtra("title") : "Locked In";
        String message = intent != null ? intent.getStringExtra("message") : "Time to Focus";
        if (title == null) title = "Locked In";
        if (message == null) message = "Time to Focus";
        NotificationHelper.showInstantNotification(context, title, message);
    }
}
