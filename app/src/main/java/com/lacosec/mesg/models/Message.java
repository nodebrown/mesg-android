package com.lacosec.mesg.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class Message {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "message_id")
    public String messageId;

    public String iv;

    @ColumnInfo(name = "contact_id")
    public String contactId;

    @ColumnInfo(name = "time_stamp")
    public long timeStamp;

    public String content;

    @ColumnInfo(name = "is_mine")
    public boolean isMine;


    @ColumnInfo(name = "is_delivered")
    public boolean isDelivered;

    @ColumnInfo(name = "server_id")
    public String serverId;


    public Message(@NonNull String messageId, String contactId,
                   long timeStamp, String iv, String content, boolean isMine, boolean isDelivered,
                   String serverId) {
        this.messageId = messageId;
        this.contactId = contactId;
        this.timeStamp = timeStamp;
        this.iv = iv;
        this.content = content;
        this.isMine = isMine;
        this.isDelivered = isDelivered;
        this.serverId = serverId;
    }
}
