package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class Movie {

    // OMDb API'den gelen "Title" alanı film adını tutar.
    @SerializedName("Title")
    private String title;

    // OMDb API'den gelen "Year" alanı film yılını tutar.
    @SerializedName("Year")
    private String year;

    // OMDb API'den gelen "Poster" alanı poster resminin URL bilgisidir.
    @SerializedName("Poster")
    private String poster;

    @SerializedName("imdbID")
    private String imdbID;

    public Movie() {
    }

    public Movie(String title, String year, String poster, String imdbID) {
        this.title = title;
        this.year = year;
        this.poster = poster;
        this.imdbID = imdbID;
    }

    public String getTitle() {
        return title;
    }

    public String getYear() {
        return year;
    }

    public String getPoster() {
        return poster;
    }

    public String getImdbID() {
        return imdbID;
    }
}
