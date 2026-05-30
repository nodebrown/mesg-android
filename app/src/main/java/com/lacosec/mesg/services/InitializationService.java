package com.lacosec.mesg.services;

import android.content.Context;

import com.google.firebase.messaging.FirebaseMessaging;
import com.lacosec.mesg.daos.MessageDao;
import com.lacosec.mesg.daos.SettingEntityDao;
import com.lacosec.mesg.database.AppDatabase;
import com.lacosec.mesg.database.DatabaseProvider;
import com.lacosec.mesg.events.ContactAddEventHandler;
import com.lacosec.mesg.events.EventBus;
import com.lacosec.mesg.events.EventType;
import com.lacosec.mesg.events.MessageReceivedEvent;
import com.lacosec.mesg.events.MessageReceivedEventHandler;
import com.lacosec.mesg.events.NotificationEventHandler;
import com.lacosec.mesg.events.SendMessageEventHandler;
import com.lacosec.mesg.models.Message;
import com.lacosec.mesg.models.SettingEntity;
import com.lacosec.mesg.models.crypto.EncryptedMessage;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class InitializationService {

    private final Context context;

    public InitializationService(Context context) {
        this.context = context;
    }

    private static final ExecutorService executorService = Executors.newFixedThreadPool(2);

    public void initialize() {

        NotificationEventHandler notificationEventHandler = new NotificationEventHandler();
        EventBus.register(EventType.DEVICE_NOTIFICATION, notificationEventHandler);

        ContactAddEventHandler contactAddEventHandler = new ContactAddEventHandler();
        EventBus.register(EventType.ADD_CONTACT, contactAddEventHandler);

        SendMessageEventHandler sendMessageEventHandler = new SendMessageEventHandler();
        EventBus.register(EventType.SEND_MESSAGE, sendMessageEventHandler);

        MessageReceivedEventHandler messageReceivedEventHandler = new MessageReceivedEventHandler();
        EventBus.register(EventType.MESSAGE_RECEIVED, messageReceivedEventHandler);

        executorService.execute(()->{
            AppDatabase database = DatabaseProvider.get(context.getApplicationContext());
            initializeFCM(database);
            refreshMessages(database);
            System.out.println("Database initialized");
        });
    }

    private void refreshMessages(AppDatabase database) {
        executorService.execute(()->{
            BackendComService backendComService = new BackendComService();
            try {
                List<EncryptedMessage> messages = backendComService.getNewMessages();
                MessageReceivedEvent messageReceivedEvent = new MessageReceivedEvent();
                messageReceivedEvent.encryptedMessages = messages;
                EventBus.emit(messageReceivedEvent, EventType.MESSAGE_RECEIVED, context);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void initializeFCM(AppDatabase appDatabase) {

        SettingEntityDao settingEntityDao =
                appDatabase.settingEntityDao();

        FirebaseMessaging.getInstance()
                .getToken()
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        return;
                    }

                    String token =
                            task.getResult();

                    executorService.execute(() -> {
                        SettingEntity lastSyncedFcmtoken =
                                settingEntityDao.getSetting(
                                        "last_synced_fcmtoken"
                                );
                        if(lastSyncedFcmtoken == null ||
                                lastSyncedFcmtoken.value == null ||
                                lastSyncedFcmtoken.value.isBlank() ||
                                !lastSyncedFcmtoken.value.equals(token)) {

                            try {

                                BackendComService
                                        backendComService =
                                        new BackendComService();

                                boolean status = backendComService
                                        .saveNewKeyForDevice(
                                                token
                                        );

                                if(status) {
                                    settingEntityDao.insert(
                                            new SettingEntity(
                                                    "last_synced_fcmtoken",
                                                    token
                                            )
                                    );
                                }

                            } catch (Exception e) {

                                e.printStackTrace();
                            }
                        }
                    });


                });
    }
}