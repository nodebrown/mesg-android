package com.lacosec.mesg.events;

import android.content.Context;

import androidx.room.Database;

import com.lacosec.mesg.daos.ContactDao;
import com.lacosec.mesg.database.AppDatabase;
import com.lacosec.mesg.database.DatabaseProvider;
import com.lacosec.mesg.models.Contact;
import com.lacosec.mesg.utils.IdUtil;

import java.time.Instant;

public class ContactAddEventHandler implements EventBus.EventListener{
    @Override
    public void onEvent(Object event, Context context) {
        Contact contact = (Contact) event;
        AppDatabase database = DatabaseProvider.get(context);
        ContactDao contactDao = database.contactDao();
        contact.contactId = IdUtil.keyToId(contact.pubKey);
        contact.lastUpdatedTime = Instant.now().toEpochMilli();
        contact.lastMessageId = null;
        Contact contactExist = contactDao.getById(contact.contactId);
        boolean exist = true;
        if(contactExist == null) {
            exist = false;
        } else {
            contact.name = contactExist.name;
            contact.lastMessageId = contactExist.lastMessageId;
        }
        contactDao.insert(contact);
        ContactCreatedEvent createdEvent = new ContactCreatedEvent(exist, contact);
        EventBus.emit(createdEvent, EventType.CONTACT_CREATED, context);
    }
}
