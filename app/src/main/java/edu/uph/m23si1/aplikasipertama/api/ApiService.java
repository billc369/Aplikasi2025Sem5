package edu.uph.m23si1.aplikasipertama.api;

import edu.uph.m23si1.aplikasipertama.api.ApiResponse;
import edu.uph.m23si1.aplikasipertama.api.ApiResponseKota;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {
    // Ambil semua provinsi
    @GET("api/provinces.json")
    Call<ApiResponse> getProvinces();

    // Ambil kota/kabupaten berdasarkan kode provinsi
    @GET("api/regencies/{provinceCode}.json")
    Call<ApiResponseKota> getCities(@Path("provinceCode") String provinceCode);
}
