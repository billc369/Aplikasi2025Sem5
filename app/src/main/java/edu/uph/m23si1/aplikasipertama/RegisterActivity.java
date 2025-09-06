package edu.uph.m23si1.aplikasipertama;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

import edu.uph.m23si1.aplikasipertama.api.ApiResponse;
import edu.uph.m23si1.aplikasipertama.api.ApiResponseKota;
import edu.uph.m23si1.aplikasipertama.api.ApiService;
import edu.uph.m23si1.aplikasipertama.model.Kota;
import edu.uph.m23si1.aplikasipertama.model.Provinsi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegisterActivity extends AppCompatActivity {
    Button btnRegister;
    EditText edtName;
    Spinner sprProvinsi, sprKota;
    SharedPreferences sharedPref;
    SharedPreferences.Editor editor;

    // List provinsi
    List<Provinsi> provinsiList = new ArrayList<>();
    ArrayAdapter<String> provinsiAdapter;
    List<String> namaProvinsi = new ArrayList<>();

    // List kota
    List<Kota> kotaList = new ArrayList<>();
    ArrayAdapter<String> kotaAdapter;
    List<String> namaKota = new ArrayList<>();

    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inisialisasi view
        sprProvinsi = findViewById(R.id.sprProvinsi);
        sprKota = findViewById(R.id.sprKota);
        edtName = findViewById(R.id.edtName);
        btnRegister = findViewById(R.id.btnRegister);

        // Adapter provinsi
        provinsiAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, namaProvinsi);
        provinsiAdapter.setDropDownViewResource(android.R.layout.simple_spinner_item);
        sprProvinsi.setAdapter(provinsiAdapter);

        // Adapter kota
        kotaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, namaKota);
        kotaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_item);
        sprKota.setAdapter(kotaAdapter);

        // Setup retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://wilayah.id")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        // Panggil API Provinsi
        loadProvinces();

        btnRegister.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                toDashboard();
            }
        });

        // SharedPreference
        sharedPref = this.getPreferences(Context.MODE_PRIVATE);
        editor = sharedPref.edit();
    }

    private void loadProvinces() {
        apiService.getProvinces().enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    provinsiList = response.body().getData();
                    namaProvinsi.clear();
                    for (Provinsi p : provinsiList) {
                        namaProvinsi.add(p.getName());
                    }
                    provinsiAdapter.notifyDataSetChanged();

                    sprProvinsi.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            Provinsi selected = provinsiList.get(position);
                            loadCities(selected.getCode());
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) { }
                    });
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Gagal load provinsi: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadCities(String provinceCode) {
        apiService.getCities(provinceCode).enqueue(new Callback<ApiResponseKota>() {
            @Override
            public void onResponse(Call<ApiResponseKota> call, Response<ApiResponseKota> response) {
                if (response.isSuccessful() && response.body() != null) {
                    kotaList = response.body().getData();
                    namaKota.clear();
                    for (Kota k : kotaList) {
                        namaKota.add(k.getName());
                    }
                    kotaAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ApiResponseKota> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Gagal load kota: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    public void toDashboard() {
        String nama = edtName.getText().toString();

        editor.putString(getString(R.string.username_key), nama);
        editor.apply();

        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra("nama", nama);
        startActivity(intent);
    }
}
