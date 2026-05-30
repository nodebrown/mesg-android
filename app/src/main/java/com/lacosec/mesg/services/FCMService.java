package com.lacosec.mesg.services;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.lacosec.mesg.daos.SettingEntityDao;
import com.lacosec.mesg.database.AppDatabase;
import com.lacosec.mesg.database.DatabaseProvider;
import com.lacosec.mesg.events.EventBus;
import com.lacosec.mesg.events.EventType;
import com.lacosec.mesg.events.MessageReceivedEvent;
import com.lacosec.mesg.models.SettingEntity;
import com.lacosec.mesg.models.crypto.EncryptedMessage;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FCMService
        extends FirebaseMessagingService {

    private static final ExecutorService
            executorService =
            Executors.newFixedThreadPool(2);
    private static final BackendComService backendComService = new BackendComService();

    @Override
    public void onMessageReceived(
            @NonNull RemoteMessage message
    ) {

        super.onMessageReceived(message);
        try {
            List<EncryptedMessage> messages = backendComService.getNewMessages();
            MessageReceivedEvent messageReceivedEvent = new MessageReceivedEvent();
            messageReceivedEvent.encryptedMessages = messages;
            EventBus.emit(messageReceivedEvent, EventType.MESSAGE_RECEIVED, this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onNewToken(
            @NonNull String token
    ) {

        executorService.execute(() -> {

            try {

                BackendComService
                        backendComService =
                        new BackendComService();

                AppDatabase appDatabase =
                        DatabaseProvider.get(
                                getApplicationContext()
                        );

                SettingEntityDao settingEntityDao =
                        appDatabase.settingEntityDao();

                SettingEntity tokenEntity =
                        settingEntityDao.getSetting(
                                "last_synced_fcmtoken"
                        );

                if (
                        tokenEntity == null
                                ||
                                tokenEntity.value == null
                                ||
                                tokenEntity.value.isBlank()
                                ||
                                !tokenEntity.value.equals(
                                        token
                                )
                ) {

                    boolean status =
                            backendComService
                                    .saveNewKeyForDevice(
                                            token
                                    );

                    if (status) {

                        SettingEntity settingEntity =
                                new SettingEntity(
                                        "last_synced_fcmtoken",
                                        token
                                );

                        settingEntityDao.insert(
                                settingEntity
                        );
                    }
                }

            } catch (Exception e) {

                e.printStackTrace();
            }
        });
    }
}