package com.example.myapplication;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    private static final String API_KEY = "5722940e";

    private ImageView imageViewDetailPoster;
    private TextView textViewDetailTitle;
    private TextView textViewDetailYear;
    private TextView textViewDetailGenre;
    private TextView textViewDetailDirector;
    private TextView textViewDetailActors;
    private TextView textViewDetailRating;
    private TextView textViewDetailPlot;
    private ProgressBar progressBarDetail;
    private Button buttonAddFavoriteDetail;
    private Button buttonAddWatchlistDetail;

    private ApiService apiService;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private MovieDetail currentMovieDetail;
    private String imdbID;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        databaseHelper = new DatabaseHelper(this);
        apiService = RetrofitClient.getRetrofit().create(ApiService.class);

        imageViewDetailPoster = findViewById(R.id.imageViewDetailPoster);
        textViewDetailTitle = findViewById(R.id.textViewDetailTitle);
        textViewDetailYear = findViewById(R.id.textViewDetailYear);
        textViewDetailGenre = findViewById(R.id.textViewDetailGenre);
        textViewDetailDirector = findViewById(R.id.textViewDetailDirector);
        textViewDetailActors = findViewById(R.id.textViewDetailActors);
        textViewDetailRating = findViewById(R.id.textViewDetailRating);
        textViewDetailPlot = findViewById(R.id.textViewDetailPlot);
        progressBarDetail = findViewById(R.id.progressBarDetail);
        buttonAddFavoriteDetail = findViewById(R.id.buttonAddFavoriteDetail);
        buttonAddWatchlistDetail = findViewById(R.id.buttonAddWatchlistDetail);

        imdbID = getIntent().getStringExtra("imdbID");
        if (imdbID == null || imdbID.isEmpty()) {
            Toast.makeText(this, "Film detayı açılamadı", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        updateFavoriteButton();
        updateWatchlistButton();

        buttonAddFavoriteDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleCurrentMovieFavorite();
            }
        });

        buttonAddWatchlistDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleCurrentMovieWatchlist();
            }
        });

        getMovieDetail(imdbID);
    }

    private void getMovieDetail(String imdbID) {
        progressBarDetail.setVisibility(View.VISIBLE);

        Call<MovieDetail> call = apiService.getMovieDetail(imdbID, API_KEY);
        call.enqueue(new Callback<MovieDetail>() {
            @Override
            public void onResponse(Call<MovieDetail> call, Response<MovieDetail> response) {
                progressBarDetail.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    MovieDetail movieDetail = response.body();

                    if ("True".equals(movieDetail.getResponse())) {
                        currentMovieDetail = movieDetail;
                        showMovieDetail(movieDetail);
                    } else {
                        Toast.makeText(DetailActivity.this, movieDetail.getError(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(DetailActivity.this, "Detay cevabı okunamadı", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MovieDetail> call, Throwable t) {
                progressBarDetail.setVisibility(View.GONE);
                Toast.makeText(DetailActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showMovieDetail(MovieDetail movieDetail) {
        textViewDetailTitle.setText(movieDetail.getTitle());
        textViewDetailYear.setText("Yıl: " + movieDetail.getYear());
        textViewDetailGenre.setText("Tür: " + movieDetail.getGenre());
        textViewDetailDirector.setText("Yönetmen: " + movieDetail.getDirector());
        textViewDetailActors.setText("Oyuncular: " + movieDetail.getActors());
        textViewDetailRating.setText("IMDb: " + movieDetail.getImdbRating());
        textViewDetailPlot.setText(movieDetail.getPlot());

        if (movieDetail.getPoster() != null && !movieDetail.getPoster().equals("N/A")) {
            Glide.with(this)
                    .load(movieDetail.getPoster())
                    .into(imageViewDetailPoster);
        } else {
            imageViewDetailPoster.setImageResource(R.mipmap.ic_launcher);
        }

        updateFavoriteButton();
        updateWatchlistButton();
    }

    private void toggleCurrentMovieFavorite() {
        if (!canSaveMovie()) {
            return;
        }

        if (databaseHelper.isFavorite(userId, imdbID)) {
            databaseHelper.removeFavorite(userId, imdbID);
            Toast.makeText(this, "Favoriden çıkarıldı", Toast.LENGTH_SHORT).show();
        } else {
            boolean isSaved = databaseHelper.addFavorite(
                    userId,
                    imdbID,
                    currentMovieDetail.getTitle(),
                    currentMovieDetail.getYear(),
                    currentMovieDetail.getPoster()
            );
            Toast.makeText(this, isSaved ? "Favorilere eklendi" : "Favoriye eklenemedi", Toast.LENGTH_SHORT).show();
        }

        updateFavoriteButton();
    }

    private void toggleCurrentMovieWatchlist() {
        if (!canSaveMovie()) {
            return;
        }

        if (databaseHelper.isWatchlist(userId, imdbID)) {
            databaseHelper.removeWatchlist(userId, imdbID);
            Toast.makeText(this, "İzleme listesinden çıkarıldı", Toast.LENGTH_SHORT).show();
        } else {
            boolean isSaved = databaseHelper.addWatchlist(
                    userId,
                    imdbID,
                    currentMovieDetail.getTitle(),
                    currentMovieDetail.getYear(),
                    currentMovieDetail.getPoster()
            );
            Toast.makeText(this, isSaved ? "İzleme listesine eklendi" : "İzleme listesine eklenemedi", Toast.LENGTH_SHORT).show();
        }

        updateWatchlistButton();
    }

    private boolean canSaveMovie() {
        if (userId == -1) {
            Toast.makeText(this, "Bu işlem için giriş yapmalısınız", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (currentMovieDetail == null) {
            Toast.makeText(this, "Film detayı henüz yüklenmedi", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void updateFavoriteButton() {
        if (buttonAddFavoriteDetail == null || userId == -1 || imdbID == null) {
            return;
        }

        if (databaseHelper.isFavorite(userId, imdbID)) {
            buttonAddFavoriteDetail.setText("Favoriden Çıkar");
            buttonAddFavoriteDetail.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DC2626")));
            buttonAddFavoriteDetail.setTextColor(Color.WHITE);
        } else {
            buttonAddFavoriteDetail.setText("Favorilere Ekle");
            buttonAddFavoriteDetail.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F59E0B")));
            buttonAddFavoriteDetail.setTextColor(Color.parseColor("#111827"));
        }
    }

    private void updateWatchlistButton() {
        if (buttonAddWatchlistDetail == null || userId == -1 || imdbID == null) {
            return;
        }

        if (databaseHelper.isWatchlist(userId, imdbID)) {
            buttonAddWatchlistDetail.setText("Listeden Çıkar");
            buttonAddWatchlistDetail.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0F766E")));
        } else {
            buttonAddWatchlistDetail.setText("İzleme Listesine Ekle");
            buttonAddWatchlistDetail.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2563EB")));
        }
        buttonAddWatchlistDetail.setTextColor(Color.WHITE);
    }
}
