package com.example.contactsapp;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

public class ContactRepository {

    private final ContactDao contactDao;
    private final LiveData<List<Contact>> allContacts;

    public ContactRepository(Application application) {
        ContactDatabase db = ContactDatabase.getDatabase(application);
        contactDao = db.contactDao();
        allContacts = contactDao.getAllContacts();
    }

    public LiveData<List<Contact>> getAllContacts() {
        return allContacts;
    }

    public LiveData<Contact> getContactById(int id) {
        return contactDao.getContactById(id);
    }

    public void insert(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.insert(contact));
    }

    public void update(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.update(contact));
    }

    public void delete(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.delete(contact));
    }
}