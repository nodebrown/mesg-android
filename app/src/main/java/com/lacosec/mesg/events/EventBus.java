package com.lacosec.mesg.events;

import android.content.Context;

import java.util.ArrayList;
import java.util.EventListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventBus {

    public interface EventListener {
        void onEvent(Object event, Context context);
    }

    public interface Event {
    }

//    private static final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    private static final Map<
            EventType,
            CopyOnWriteArrayList<EventListener>
            > listeners =
            new ConcurrentHashMap<>();
    private static final ExecutorService dispatcher = Executors.newSingleThreadExecutor();

    private static final ExecutorService executor =
            Executors.newFixedThreadPool(5);


    public static boolean register(
            EventType type,
            EventListener listener
    ) {

        listeners.computeIfAbsent(
                type,
                k -> new CopyOnWriteArrayList<>()
        );

        return listeners.get(type)
                .add(listener);
    }

    public static boolean deregister(EventType eventType, EventListener listener) {
        List<EventListener> list = listeners.get(eventType);
        if(list == null) {
            return false;
        }
        list.remove(listener);
        return true;
    }

    public static void emit(Object event, EventType eventType, Context context) {
        dispatcher.execute(() -> {
            List<EventListener> list = listeners.get(eventType);
            if(list == null) {
                return;
            }
            for(EventListener listener: list) {
                executor.execute( () -> {
                    try{
                        listener.onEvent(event, context);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        });

    }

}
