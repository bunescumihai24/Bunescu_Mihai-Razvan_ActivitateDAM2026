package com.example.seminar04_1075;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MobilaDao {

    // 1. Inserare – returnează id-ul generat pentru rândul nou
    @Insert
    long insert(Mobila mobila);

    // 2. Selecția tuturor înregistrărilor
    @Query("SELECT * FROM mobila")
    List<Mobila> getAll();

    // 3. Selecție după un criteriu (categorie)
    @Query("SELECT * FROM mobila WHERE categorie = :categorie")
    List<Mobila> getByCategorie(String categorie);

    // 4. Alte metode
    @Update
    void update(Mobila mobila);

    @Delete
    void delete(Mobila mobila);

    @Query("DELETE FROM mobila")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM mobila")
    int count();

    @Query("SELECT * FROM mobila WHERE calitate >= :minim")
    List<Mobila> getByCalitateMinima(float minim);
}