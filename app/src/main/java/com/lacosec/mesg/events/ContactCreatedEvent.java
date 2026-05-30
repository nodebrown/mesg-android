package com.lacosec.mesg.events;

import com.lacosec.mesg.models.Contact;

public class ContactCreatedEvent {
    public boolean isExist;
    public Contact contact;

    public ContactCreatedEvent(boolean isExist, Contact contact) {
        this.contact = contact;
        this.isExist = isExist;
    }
}
