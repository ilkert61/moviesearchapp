package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {

    // Örnek istek: https://www.omdbapi.com/?s=batman&apikey=YOUR_API_KEY
    @GET("/")
    Call<MovieResponse> searchMovies(
            @Query("s") String movieName,
            @Query("apikey") String apiKey
    );

    // Ornek detay istegi: https://www.omdbapi.com/?i=tt0372784&apikey=YOUR_API_KEY
    @GET("/")
    Call<MovieDetail> getMovieDetail(
            @Query("i") String imdbID,
            @Query("apikey") String apiKey
    );
}
