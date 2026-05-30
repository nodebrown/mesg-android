package com.lacosec.mesg.events;

import com.lacosec.mesg.models.crypto.EncryptedMessage;

import java.util.List;

public class MessageReceivedEvent implements EventBus.Event {
    public List<EncryptedMessage> encryptedMessages;
}
