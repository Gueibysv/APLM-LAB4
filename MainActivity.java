package com.example.clienteapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.*;

public class MainActivity extends AppCompatActivity {

    private EditText etNome, etEmail;
    private TextView tvResultado;
    private final OkHttpClient client = new OkHttpClient();
    private final String BASE_URL = "http://10.0.2.2:8080/clientes"; // Android Emulator

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNome = findViewById(R.id.etNome);
        etEmail = findViewById(R.id.etEmail);
        tvResultado = findViewById(R.id.tvResultado);

        Button btnAdicionar = findViewById(R.id.btnAdicionar);
        Button btnListar = findViewById(R.id.btnListar);

        btnAdicionar.setOnClickListener(v -> adicionarCliente());
        btnListar.setOnClickListener(v -> listarClientes());
    }

    private void adicionarCliente() {
        String nome = etNome.getText().toString();
        String email = etEmail.getText().toString();

        if (nome.isEmpty() || email.isEmpty()) {
            tvResultado.setText("Preencha nome e email");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("nome", nome);
            json.put("email", email);

            RequestBody body = RequestBody.create(json.toString(), MediaType.get("application/json; charset=utf-8"));
            Request request = new Request.Builder()
                    .url(BASE_URL)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> tvResultado.setText("Erro: " + e.getMessage()));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body().string();
                    runOnUiThread(() -> tvResultado.setText("Cliente adicionado: " + resp));
                }
            });
        } catch (Exception e) {
            tvResultado.setText("Erro: " + e.getMessage());
        }
    }

    private void listarClientes() {
        Request request = new Request.Builder()
                .url(BASE_URL)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> tvResultado.setText("Erro: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = response.body().string();
                try {
                    JSONArray jsonArray = new JSONArray(resp);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        sb.append(obj.getLong("id"))
                                .append(": ").append(obj.getString("nome"))
                                .append(" (").append(obj.getString("email")).append(")\n");
                    }
                    runOnUiThread(() -> tvResultado.setText(sb.toString()));
                } catch (Exception e) {
                    runOnUiThread(() -> tvResultado.setText("Erro parse JSON: " + e.getMessage()));
                }
            }
        });
    }
}
