package com.lacosec.mesg.daos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.lacosec.mesg.models.Message;

import java.util.List;

@Dao
public interface MessageDao {

    @Query("SELECT * FROM messages WHERE message_id=:messageId")
    Message getMessageById(String messageId);

    @Query("SELECT * FROM messages WHERE contact_id=:contactId ORDER BY time_stamp ASC")
    List<Message> getMessagesOfContact(String contactId);

    @Query("SELECT * FROM messages WHERE server_id=:remoteId LIMIT 1")
    Message getByServerMessageId(String remoteId);

    @Query("DELETE FROM messages WHERE message_id=:messageId")
    void deleteMessage(String messageId);

    @Query("DELETE FROM messages WHERE contact_id=:contact_id")
    void deleteMessagesOfContact(String contact_id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Message message);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(Message... messages);
}
