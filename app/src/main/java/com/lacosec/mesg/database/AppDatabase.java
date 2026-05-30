package com.lacosec.mesg.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.lacosec.mesg.daos.ContactDao;
import com.lacosec.mesg.daos.MessageDao;
import com.lacosec.mesg.daos.SettingEntityDao;
import com.lacosec.mesg.models.Contact;
import com.lacosec.mesg.models.Message;
import com.lacosec.mesg.models.SettingEntity;

@Database(entities = {Contact.class, Message.class, SettingEntity.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ContactDao contactDao();

    public abstract MessageDao messageDao();

    public abstract SettingEntityDao settingEntityDao();
}
