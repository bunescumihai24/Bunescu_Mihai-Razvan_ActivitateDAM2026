package com.example.seminar04_1075;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Mobila.class}, version = 1, exportSchema = false)
public abstract class MobilaDatabase extends RoomDatabase {

    private static volatile MobilaDatabase instanta;

    // Room implementează această metodă (în MobilaDatabase_Impl)
    public abstract MobilaDao mobilaDao();

    // Singleton: o singură conexiune la baza de date în toată aplicația
    public static MobilaDatabase getInstance(Context context) {
        if (instanta == null) {
            synchronized (MobilaDatabase.class) {
                if (instanta == null) {
                    instanta = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MobilaDatabase.class,
                            "mobila_db"          // numele fișierului SQLite de pe telefon
                    ).build();
                }
            }
        }
        return instanta;
    }
}