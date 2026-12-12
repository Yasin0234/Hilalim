package com.korkutsoftware.hilalim.api;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface OverpassApiService {

    String[] MIRRORS = {
            "https://overpass-api.de/api/",
            "https://overpass.kumi.systems/api/",
            "https://maps.mail.ru/osm/tools/overpass/api/"
    };

    @FormUrlEncoded
    @POST("interpreter")
    Call<OverpassResponse> searchMosques(@Field("data") String overpassQuery);

    static OverpassApiService create() {
        return create(MIRRORS[0]);
    }

    static OverpassApiService create(String baseUrl) {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();

        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OverpassApiService.class);
    }
}
