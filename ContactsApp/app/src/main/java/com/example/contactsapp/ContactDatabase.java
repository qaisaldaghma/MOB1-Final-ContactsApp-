package com.example.contactsapp;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Contact.class}, version = 1, exportSchema = false)
public abstract class ContactDatabase extends RoomDatabase {

    public abstract ContactDao contactDao();

    private static volatile ContactDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public static ContactDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (ContactDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    ContactDatabase.class,
                                    "contacts_database"
                            )
                            .addCallback(sRoomDatabaseCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            databaseWriteExecutor.execute(() -> {
                ContactDao dao = INSTANCE.contactDao();
                if (dao.getAnyContact().length < 1) {
                    dao.insert(new Contact("Ahmad Al-Masri", "0599123456", "ahmad@example.com", "University friend"));
                    dao.insert(new Contact("Sara Khalil", "0598234567", "sara@example.com", "Mobile App teammate"));
                    dao.insert(new Contact("Omar Hassan", "0597345678", "omar@example.com", "Software Engineer"));
                    dao.insert(new Contact("Lina Nassar", "0596456789", "lina@example.com", "Project Coordinator"));
                    dao.insert(new Contact("Yousef Salem", "0595567890", "yousef@example.com", "Lab Instructor"));
                }
            });
        }
    };
}