package com.example.seminar04_1075;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.widget.Spinner;

public class ListaMobilaActivity extends AppCompatActivity {

    private final ArrayList<Mobila> listaMobila = new ArrayList<>();
    private MobilaAdapter adapter;

    // --- Room + fire de execuție ---
    private MobilaDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    // După editare (update făcut deja în AdaugaMobilaActivity), reîncărcăm lista din DB
    private final ActivityResultLauncher<Intent> editMobilaLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    incarcaToateDinDb();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_mobila);

        dao = MobilaDatabase.getInstance(this).mobilaDao();

        ListView lvMobila = findViewById(R.id.lvMobila);
        Spinner spFiltru = findViewById(R.id.spFiltruCategorie);
        Button btnFiltreaza = findViewById(R.id.btnFiltreaza);
        Button btnToate = findViewById(R.id.btnToate);
        Button btnCalitate = findViewById(R.id.btnCalitate);
        Button btnStergeTot = findViewById(R.id.btnStergeTot);

        adapter = new MobilaAdapter(this, listaMobila);
        lvMobila.setAdapter(adapter);

        // 2. SELECT * – la deschiderea ecranului
        incarcaToateDinDb();

        btnToate.setOnClickListener(v -> incarcaToateDinDb());

        // 3. SELECT cu criteriu – după categorie
        // 3. SELECT cu criteriu – după categorie (aleasă din Spinner)
        btnFiltreaza.setOnClickListener(v -> {
            String categorie = spFiltru.getSelectedItem().toString();
            executor.execute(() -> {
                List<Mobila> rezultat = dao.getByCategorie(categorie);
                handler.post(() -> {
                    actualizeazaLista(rezultat);
                    Toast.makeText(this, rezultat.size() + " obiecte în categoria " + categorie, Toast.LENGTH_SHORT).show();
                });
            });
        });

        // 4a. Alt SELECT – calitate minimă
        btnCalitate.setOnClickListener(v -> executor.execute(() -> {
            List<Mobila> rezultat = dao.getByCalitateMinima(4f);
            handler.post(() -> {
                actualizeazaLista(rezultat);
                Toast.makeText(this, rezultat.size() + " obiecte cu calitate ≥ 4", Toast.LENGTH_SHORT).show();
            });
        }));

        // 4b. DELETE ALL
        btnStergeTot.setOnClickListener(v -> executor.execute(() -> {
            dao.deleteAll();
            handler.post(() -> {
                listaMobila.clear();
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Toate obiectele au fost șterse din DB", Toast.LENGTH_SHORT).show();
            });
        }));

        // BONUS – ItemClick: deschidem formularul; acolo se face dao.update()
        lvMobila.setOnItemClickListener((parent, view, position, id) -> {
            Mobila mobilaSelectata = listaMobila.get(position);
            Intent intent = new Intent(ListaMobilaActivity.this, AdaugaMobilaActivity.class);
            intent.putExtra("OBIECT_MOBILA_EDIT", mobilaSelectata);   // conține și id-ul din DB
            intent.putExtra("POZITIE_EDIT", position);
            editMobilaLauncher.launch(intent);
        });

        // 4c. DELETE – LongClick pe un element
        lvMobila.setOnItemLongClickListener((parent, view, position, id) -> {
            Mobila mobilaDeSters = listaMobila.get(position);
            executor.execute(() -> {
                dao.delete(mobilaDeSters);
                handler.post(() -> {
                    listaMobila.remove(mobilaDeSters);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Obiect șters din DB!", Toast.LENGTH_SHORT).show();
                });
            });
            return true;
        });
    }

    // SELECT * + COUNT(*)
    private void incarcaToateDinDb() {
        executor.execute(() -> {
            List<Mobila> toate = dao.getAll();
            int numar = dao.count();
            handler.post(() -> {
                actualizeazaLista(toate);
                Toast.makeText(this, "În baza de date sunt " + numar + " obiecte", Toast.LENGTH_SHORT).show();
            });
        });
    }

    // Înlocuim conținutul listei și anunțăm adapterul (doar pe UI thread!)
    private void actualizeazaLista(List<Mobila> noi) {
        listaMobila.clear();
        listaMobila.addAll(noi);
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}