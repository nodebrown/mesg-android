package com.lacosec.mesg.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.lacosec.mesg.models.Contact;

import java.util.List;

@Dao
public interface ContactDao {

    @Query("SELECT * FROM contacts ORDER BY last_updated_time DESC")
    List<Contact> getAll();

    @Query("SELECT * FROM contacts WHERE contact_id=:id LIMIT 1")
    Contact getById(String id);

    @Query("SELECT * FROM contacts WHERE name LIKE :name")
    List<Contact> searchByName(String name);

    @Query("DELETE FROM contacts WHERE contact_id=:contactId")
    void deleteById(String contactId);

    @Insert(onConflict=OnConflictStrategy.REPLACE)
    void insert(Contact contact);

    @Delete
    void delete(Contact contact);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(Contact... contacts);
}
