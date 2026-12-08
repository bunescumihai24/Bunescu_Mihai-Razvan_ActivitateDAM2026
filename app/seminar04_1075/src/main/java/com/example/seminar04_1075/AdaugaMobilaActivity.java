package com.example.seminar04_1075;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

public class AdaugaMobilaActivity extends AppCompatActivity {

    private EditText etNume;
    private CheckBox cbAsamblata;
    private RadioGroup rgMaterial;
    private Spinner spCategorie;
    private RatingBar rbCalitate;
    private Switch swStoc;

    private int pozitieEditare = -1;
    private Mobila mobilaEdit = null;          // obiectul primit pentru editare (are id-ul din DB)

    // --- Room + fire de execuție ---
    private MobilaDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adauga_mobila);

        dao = MobilaDatabase.getInstance(this).mobilaDao();

        etNume = findViewById(R.id.etNume);
        cbAsamblata = findViewById(R.id.cbAsamblata);
        rgMaterial = findViewById(R.id.rgMaterial);
        spCategorie = findViewById(R.id.spCategorie);
        rbCalitate = findViewById(R.id.rbCalitate);
        swStoc = findViewById(R.id.swStoc);
        Button btnSalveaza = findViewById(R.id.btnSalveaza);

        Intent intent = getIntent();
        if (intent.hasExtra("OBIECT_MOBILA_EDIT")) {
            mobilaEdit = intent.getParcelableExtra("OBIECT_MOBILA_EDIT");
            pozitieEditare = intent.getIntExtra("POZITIE_EDIT", -1);
            btnSalveaza.setText("Actualizează Mobila");

            if (mobilaEdit != null) {
                etNume.setText(mobilaEdit.getNume());
                cbAsamblata.setChecked(mobilaEdit.isEsteAsamblata());
                swStoc.setChecked(mobilaEdit.isInStoc());
                rbCalitate.setRating(mobilaEdit.getCalitate());

                if (mobilaEdit.getMaterial().equalsIgnoreCase("Lemn Masiv") || mobilaEdit.getMaterial().equalsIgnoreCase("Lemn")) {
                    rgMaterial.check(R.id.rbLemn);
                } else {
                    rgMaterial.check(R.id.rbMetal);
                }

                for (int i = 0; i < spCategorie.getCount(); i++) {
                    if (spCategorie.getItemAtPosition(i).toString().equalsIgnoreCase(mobilaEdit.getCategorie())) {
                        spCategorie.setSelection(i);
                        break;
                    }
                }
            }
        }

        btnSalveaza.setOnClickListener(v -> {
            String nume = etNume.getText().toString().trim();
            if (nume.isEmpty()) {
                Toast.makeText(this, "Introduceți un nume!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean esteAsamblata = cbAsamblata.isChecked();
            int selectedId = rgMaterial.getCheckedRadioButtonId();
            RadioButton selectedRb = findViewById(selectedId);
            String material = selectedRb != null ? selectedRb.getText().toString() : "Nespecificat";
            String categorie = spCategorie.getSelectedItem().toString();
            float calitate = rbCalitate.getRating();
            boolean inStoc = swStoc.isChecked();

            Mobila mobila = new Mobila(nume, esteAsamblata, material, categorie, calitate, inStoc);

            // ---------- Salvarea în baza de date (pe fir secundar) ----------
            executor.execute(() -> {
                final String mesaj;
                if (mobilaEdit != null) {
                    // EDITARE (bonus): păstrăm id-ul vechi, ca Room să știe ce rând modifică
                    mobila.setId(mobilaEdit.getId());
                    dao.update(mobila);
                    mesaj = "Mobila a fost actualizată în baza de date!";
                } else {
                    // ADĂUGARE: Room generează id-ul și ni-l returnează
                    long idNou = dao.insert(mobila);
                    mobila.setId((int) idNou);
                    mesaj = "Mobila a fost salvată în baza de date (id = " + idNou + ")";
                }

                // ---------- Înapoi pe firul principal (UI) ----------
                handler.post(() -> {
                    Toast.makeText(this, mesaj, Toast.LENGTH_SHORT).show();

                    Intent intentResult = new Intent();
                    intentResult.putExtra("OBIECT_MOBILA", mobila);
                    if (pozitieEditare != -1) {
                        intentResult.putExtra("POZITIE_EDIT", pozitieEditare);
                    }
                    setResult(RESULT_OK, intentResult);
                    finish();
                });
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();   // oprim firul secundar când activitatea se închide
    }
}