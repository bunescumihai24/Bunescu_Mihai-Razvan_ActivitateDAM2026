package com.example.seminar04_1075;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdaugaMobilaActivity_AI extends AppCompatActivity {

    // --- Room + fire de execuție ---
    private MobilaDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adauga_mobila_ai);

        dao = MobilaDatabase.getInstance(this).mobilaDao();

        EditText etNume = findViewById(R.id.etNume);
        Spinner spinner = findViewById(R.id.spCategorie);
        CheckBox cbAsamblata = findViewById(R.id.cbAsamblata);
        RadioGroup rgMaterial = findViewById(R.id.rgMaterial);
        RatingBar ratingBar = findViewById(R.id.rbCalitate);
        Switch switchStoc = findViewById(R.id.swStoc);
        Button btnSalveaza = findViewById(R.id.btnSalveaza);

        String[] categorii = {"Living", "Bucătărie", "Dormitor", "Baie"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorii);
        spinner.setAdapter(adapter);

        btnSalveaza.setOnClickListener(v -> {
            String nume = etNume.getText().toString().trim();

            if (nume.isEmpty()) {
                Toast.makeText(this, "Introdu denumirea produsului!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Preluare Categorie
            String categorie = spinner.getSelectedItem() != null ? spinner.getSelectedItem().toString() : "Nedefinit";

            // Preluare CheckBox
            boolean esteAsamblata = cbAsamblata.isChecked();

            // Preluare RadioButton
            int selectedId = rgMaterial.getCheckedRadioButtonId();
            RadioButton selectedRb = findViewById(selectedId);
            String material = selectedRb != null ? selectedRb.getText().toString() : "Necunoscut";

            // Preluare RatingBar și Switch
            float rating = ratingBar.getRating();
            boolean inStoc = switchStoc.isChecked();

            Mobila mobila = new Mobila(nume, esteAsamblata, material, categorie, rating, inStoc);

            // ---------- Inserare în baza de date (fir secundar) ----------
            executor.execute(() -> {
                long idNou = dao.insert(mobila);
                mobila.setId((int) idNou);

                // ---------- Înapoi pe firul principal (UI) ----------
                handler.post(() -> {
                    Toast.makeText(this, "Salvată în baza de date (id = " + idNou + ")", Toast.LENGTH_SHORT).show();

                    // Transmiterea datelor înapoi către MainActivity
                    Intent intentResult = new Intent();
                    intentResult.putExtra("OBIECT_MOBILA", mobila);
                    setResult(RESULT_OK, intentResult);
                    finish();
                });
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}