package com.lacosec.mesg.utils;

public class ChatStateHolder {
    private static volatile String contactId;

    public void onChatOpen(String id) {
        ChatStateHolder.contactId = id;
    }

    public String getContactId() {
        return ChatStateHolder.contactId;
    }

    public void onChatExit() {
        ChatStateHolder.contactId = null;
    }
}
