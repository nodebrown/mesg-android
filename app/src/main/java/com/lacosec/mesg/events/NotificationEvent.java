package com.lacosec.mesg.events;

import android.app.PendingIntent;
import android.content.Context;

public class NotificationEvent implements EventBus.Event {
    public NotificationEvent(Context context, int id, String title, String content, PendingIntent pIntent) {
        this.id = id;
        this.androidContext = context;
        this.content = content;
        this.title = title;
        this.pendingIntent = pIntent;
    }

    public int id;
    public String title;
    public String content;
    public Context androidContext;

    public PendingIntent pendingIntent;
}
