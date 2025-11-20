package com.example.actividadsignificativa;


import androidx.appcompat.app.AppCompatActivity;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;

public class ListaActivity extends AppCompatActivity {

    ListView listChistes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);

        listChistes = findViewById(R.id.listChistes);

        cargarChistes();
    }

    private void cargarChistes() {
        ArrayList<String> datos = new ArrayList<>();

        DBHelper helper = new DBHelper(this);
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT texto FROM chistes", null);

        while (cursor.moveToNext()) {
            datos.add(cursor.getString(0));
        }

        cursor.close();

        ArrayAdapter<String> adp = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                datos
        );

        listChistes.setAdapter(adp);
    }
}