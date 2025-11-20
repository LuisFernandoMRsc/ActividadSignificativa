package com.example.actividadsignificativa;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    TextView txtJoke;
    Button btnNuevo, btnGuardar, btnVer;
    String currentJoke = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtJoke = findViewById(R.id.txtJoke);
        btnNuevo = findViewById(R.id.btnNuevo);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVer = findViewById(R.id.btnVer);

        // cargar un chiste al inicio
        new GetJokeTask().execute();

        btnNuevo.setOnClickListener(v -> new GetJokeTask().execute());

        btnGuardar.setOnClickListener(v -> guardarChiste());

        btnVer.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ListaActivity.class))
        );
    }
    
    private class GetJokeTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://api.chucknorris.io/jokes/random");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(7000);
                conn.setReadTimeout(7000);

                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                if (code != 200) {
                    return "ERROR: Code " + code;
                }

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }

                br.close();
                conn.disconnect();

                // Intentar parsear JSON
                JSONObject json = new JSONObject(sb.toString());
                return json.getString("value");

            } catch (Exception e) {
                return "ERROR: " + e.toString();
            }
        }

        @Override
        protected void onPostExecute(String joke) {
            if (joke.startsWith("ERROR")) {
                txtJoke.setText("Error al obtener chiste:\n" + joke);
                return;
            }

            currentJoke = joke;
            txtJoke.setText(joke);
        }
    }




    private void guardarChiste() {
        if (currentJoke.isEmpty()) {
            Toast.makeText(this, "No hay chiste para guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        DBHelper helper = new DBHelper(this);
        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("texto", currentJoke);

        long res = db.insert("chistes", null, cv);

        if (res > 0)
            Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show();
        else
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
    }
}
