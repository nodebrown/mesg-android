package com.lacosec.mesg.events;

public class SendMessageEvent implements EventBus.Event {
    public String receiverPublicKey;
    public String content;
    public String contactId;

    public SendMessageEvent(String receiverPublicKey, String content, String contactId) {
        this.receiverPublicKey = receiverPublicKey;
        this.content = content;
        this.contactId = contactId;
    }
}
