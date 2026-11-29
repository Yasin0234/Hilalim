package com.korkutsoftware.hilalim.api;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface OverpassApiService {
    @FormUrlEncoded
    @POST("interpreter")
    Call<OverpassResponse> searchMosques(@Field("data") String overpassQuery);

    static OverpassApiService create() {
        return new Retrofit.Builder()
                .baseUrl("https://overpass-api.de/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OverpassApiService.class);
    }
}
