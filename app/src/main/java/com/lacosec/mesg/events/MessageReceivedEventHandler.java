package com.lacosec.mesg.events;

import android.content.Context;

import com.lacosec.mesg.daos.ContactDao;
import com.lacosec.mesg.daos.MessageDao;
import com.lacosec.mesg.database.AppDatabase;
import com.lacosec.mesg.database.DatabaseProvider;
import com.lacosec.mesg.models.Contact;
import com.lacosec.mesg.models.Message;
import com.lacosec.mesg.models.crypto.EncryptedMessage;
import com.lacosec.mesg.models.dtos.AESResult;
import com.lacosec.mesg.services.crypto.KeyManager;
import com.lacosec.mesg.services.crypto.MessageDecryptionService;
import com.lacosec.mesg.utils.AESUtil;
import com.lacosec.mesg.utils.IdUtil;

import java.security.PublicKey;
import java.util.Base64;
import java.util.UUID;

public class MessageReceivedEventHandler implements EventBus.EventListener{

    @Override
    public void onEvent(Object event, Context context) {
        MessageReceivedEvent messageReceivedEvent = (MessageReceivedEvent) event;
        MessageDecryptionService messageDecryptionService = new MessageDecryptionService();
        AppDatabase appDatabase = DatabaseProvider.get(context);
        MessageDao messageDao = appDatabase.messageDao();
        ContactDao contactDao = appDatabase.contactDao();

        if(messageReceivedEvent.encryptedMessages == null)
            return;
        for (EncryptedMessage encryptedMessage: messageReceivedEvent.encryptedMessages) {
            try {
//                Message messageExisting = messageDao.getByServerMessageId(encryptedMessage.getMessageId());
//                if(messageExisting != null){
//                    continue;
//                }
                String senderPublicKey =
                        encryptedMessage.getSenderPublicKey();

                String contactId =
                        IdUtil.keyToId(senderPublicKey);
                PublicKey publicKey =
                        KeyManager.INSTANCE.getPublicKey();

                String local =
                        Base64.getEncoder()
                                .encodeToString(
                                        publicKey.getEncoded()
                                );

                System.out.println(
                        "Local receiver key: " + local
                );
                String decryptedMessage = messageDecryptionService
                        .decryptMessage(encryptedMessage,
                                KeyManager.INSTANCE.getPrivateKey(), KeyManager
                                        .INSTANCE.publicKeyFromBase64(senderPublicKey));
                System.out.println("Decrypted message: " + decryptedMessage);
                AESResult aesResult = AESUtil.encrypt(decryptedMessage,
                        KeyManager.INSTANCE.getLocalMasterKey());
                String localEncryptedMessage = aesResult.encryptedData;
                String iv = aesResult.iv;

                String messageId = UUID.randomUUID().toString().replace("-", "");
                Message message = new Message(messageId, contactId, encryptedMessage.getTimestamp(), iv,
                        localEncryptedMessage, false, true,
                        encryptedMessage.getMessageId());
                messageDao.insert(message);
                Contact contact = contactDao.getById(message.contactId);
                if(contact != null) {
                    contact.lastMessageId = messageId;
                    contact.lastUpdatedTime = System.currentTimeMillis();
                    contact.hasUnreadMessages = true;
                    contactDao.insert(contact);
                } else {
                    Contact newContact = new Contact(message.contactId, "UNKNOWN",
                            senderPublicKey);
                    newContact.hasUnreadMessages = true;
                    newContact.lastUpdatedTime = System.currentTimeMillis();
                    newContact.lastMessageId = messageId;
                    contactDao.insert(newContact);
                }
                EventBus.emit(message, EventType.MESSAGE_LOCALLY_STORED, context);
                MessageNotificationEvent notificationEvent = new MessageNotificationEvent();
                notificationEvent.contactId = message.contactId;
                notificationEvent.content = decryptedMessage;
                EventBus.emit(notificationEvent, EventType.MESSAGE_NOTIFICATION, context);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
