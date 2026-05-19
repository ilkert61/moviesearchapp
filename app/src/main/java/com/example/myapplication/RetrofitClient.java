package com.example.myapplication;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://www.omdbapi.com/";
    private static Retrofit retrofit;

    public static Retrofit getRetrofit() {
        // Retrofit nesnesini bir kere oluşturup tekrar tekrar kullanıyoruz.
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}
