package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MovieResponse {

    // OMDb API arama sonucunda filmleri "Search" isimli liste içinde gönderir.
    @SerializedName("Search")
    private List<Movie> movies;

    // API başarılıysa "True", hata varsa "False" döner.
    @SerializedName("Response")
    private String response;

    // Hata durumunda OMDb API bu alana açıklama yazar.
    @SerializedName("Error")
    private String error;

    public List<Movie> getMovies() {
        return movies;
    }

    public String getResponse() {
        return response;
    }

    public String getError() {
        return error;
    }
}
