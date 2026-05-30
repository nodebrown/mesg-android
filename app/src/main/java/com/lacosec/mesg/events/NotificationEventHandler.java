package com.lacosec.mesg.events;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.pm.PackageManager;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.lacosec.mesg.R;

public class NotificationEventHandler implements EventBus.EventListener {


    private NotificationChannel notificationChannel;
    public NotificationEventHandler() {
        this.notificationChannel = new NotificationChannel("messages", "messages",
                NotificationManager.IMPORTANCE_HIGH);
        notificationChannel.setDescription("Message notifications");
    }

    @Override
    public void onEvent(Object event, Context context) {
        System.out.println("In NotificationEventHandler");
        try {

            NotificationEvent notificationEvent = (NotificationEvent) event;
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);

            notificationManager.createNotificationChannel(notificationChannel);

            if(context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED) {
                System.out.println("No permission granted");
                return;
            }


            PendingIntent pendingIntent = notificationEvent.pendingIntent;



            NotificationCompat.Builder builder = new NotificationCompat.Builder(context,
                    "messages")
                    .setContentTitle(notificationEvent.title)
                    .setSmallIcon(R.drawable.ic_launcher_background)
                    .setContentText(notificationEvent.content)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent);
            NotificationManagerCompat.from(context)
                            .notify(notificationEvent.id, builder.build());


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
