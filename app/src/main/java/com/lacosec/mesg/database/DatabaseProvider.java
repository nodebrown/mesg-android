package com.lacosec.mesg.database;

import android.content.Context;

import androidx.room.Room;
import androidx.room.migration.AutoMigrationSpec;

public class DatabaseProvider {
    private static volatile AppDatabase instance;

    private DatabaseProvider() {
    }

    public static AppDatabase get(Context context) {

        if (instance == null) {

            synchronized (DatabaseProvider.class) {

                if (instance == null) {



                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "mesg-db"
                            )
                            .build();
                }
            }
        }

        return instance;
    }
}
