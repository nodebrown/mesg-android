package com.lacosec.mesg.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.time.Instant;

@Entity(tableName = "contacts")
public class Contact {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "contact_id")
    public String contactId;
    @ColumnInfo(name = "name")
    public String name;
    @ColumnInfo(name = "pub_key")
    public String pubKey;

    @ColumnInfo(name = "last_message_id")
    public String lastMessageId;

    @ColumnInfo(name = "last_updated_time")
    public Long lastUpdatedTime;

    @ColumnInfo(name = "has_unread_messages")
    public boolean hasUnreadMessages;

    public Contact(@NonNull  String contactId, String name, String pubKey) {
        this.name = name;
        this.pubKey = pubKey;
        this.contactId = contactId;
    }
}
