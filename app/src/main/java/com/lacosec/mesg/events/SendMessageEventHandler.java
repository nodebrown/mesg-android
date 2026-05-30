package com.lacosec.mesg.events;

import android.content.Context;

import com.lacosec.mesg.daos.MessageDao;
import com.lacosec.mesg.database.AppDatabase;
import com.lacosec.mesg.database.DatabaseProvider;
import com.lacosec.mesg.models.Message;
import com.lacosec.mesg.models.crypto.EncryptedMessage;
import com.lacosec.mesg.models.dtos.AESResult;
import com.lacosec.mesg.services.BackendComService;
import com.lacosec.mesg.services.crypto.KeyManager;
import com.lacosec.mesg.services.crypto.MessageEncryptionService;
import com.lacosec.mesg.utils.AESUtil;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.UUID;

import javax.crypto.SecretKey;

public class SendMessageEventHandler implements EventBus.EventListener {
    @Override
    public void onEvent(Object event, Context context) {
        SendMessageEvent sendMessageEvent = (SendMessageEvent) event;

        String messageId = UUID.randomUUID().toString().replace("-", "");

        SecretKey localMasterKey = KeyManager.INSTANCE.getLocalMasterKey();

        AESResult aesResult = AESUtil.encrypt(sendMessageEvent.content, localMasterKey);
        String encrypted = aesResult.encryptedData;
        String iv = aesResult.iv;

        Message message = new Message(messageId, sendMessageEvent.contactId,
                System.currentTimeMillis(), iv, encrypted, true, false,
                "");

        AppDatabase appDatabase = DatabaseProvider.get(context);
        MessageDao messageDao = appDatabase.messageDao();
        messageDao.insert(message);

        EventBus.emit(message, EventType.MESSAGE_LOCALLY_STORED, context);

        MessageEncryptionService messageEncryptionService = new MessageEncryptionService();
        PublicKey receiverPubKey = KeyManager.INSTANCE.publicKeyFromBase64(sendMessageEvent.receiverPublicKey);
        PrivateKey senderPrivateKey = KeyManager.INSTANCE.getPrivateKey();
        try {
            System.out.println(
                    "Encrypting with receiver key: "
                            + sendMessageEvent.receiverPublicKey
            );
            EncryptedMessage encryptedMessage = messageEncryptionService
                    .createEncryptedMessage(sendMessageEvent.content, receiverPubKey,
                            senderPrivateKey);
            if(encryptedMessage != null) {
                BackendComService backendComService = new BackendComService();
                String id = backendComService.sendMessage(encryptedMessage,
                        sendMessageEvent.receiverPublicKey);
                if(id != null) {
                    message.serverId = id;
                    message.isDelivered = true;
                    messageDao.insert(message);
                    EventBus.emit(message, EventType.MESSAGE_DELIVERED, context);
                } else {
                    for(int times = 1; times <= 3; times++) {

                        id = backendComService.sendMessage(
                                encryptedMessage,
                                sendMessageEvent.receiverPublicKey
                        );

                        if(id != null) {

                            message.serverId = id;

                            message.isDelivered = true;

                            messageDao.insert(message);

                            EventBus.emit(
                                    message,
                                    EventType.MESSAGE_DELIVERED,
                                    context
                            );

                            break;
                        }

                        Thread.sleep(3000L * times);
                    }
                    if(id == null) {
                        EventBus.emit(message, EventType.MESSAGE_SENDING_FAILED, context);
                    }
                }
            }
        } catch (Exception e) {
            EventBus.emit(message, EventType.MESSAGE_SENDING_FAILED, context);
            e.printStackTrace();
        }
    }
}
