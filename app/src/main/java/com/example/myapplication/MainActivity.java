package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "5722940e";

    private View pageHome;
    private View pageSearch;
    private View pageFavorites;
    private View pageWatchlist;
    private View pageProfile;

    private EditText editTextMovieName;
    private ProgressBar progressBar;
    private TextView textViewWelcome;
    private TextView textHomeFavoriteCount;
    private TextView textHomeWatchlistCount;
    private TextView textViewEmptyFavoritesMain;
    private TextView textViewEmptyWatchlistMain;
    private TextView textViewProfileNameMain;
    private TextView textViewProfileEmailMain;
    private TextView textViewProfileFavoriteCountMain;
    private TextView textViewProfileWatchlistCountMain;
    private RecyclerView recyclerViewMovies;
    private RecyclerView recyclerViewFavoritesMain;
    private RecyclerView recyclerViewWatchlistMain;
    private MovieAdapter movieAdapter;
    private FavoriteAdapter favoriteAdapter;
    private FavoriteAdapter watchlistAdapter;
    private ApiService apiService;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private BottomNavigationView bottomNavigation;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        if (userId == -1) {
            openAuthActivity();
            return;
        }

        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);
        apiService = RetrofitClient.getRetrofit().create(ApiService.class);

        connectViews();
        setupNavigation();
        setupHomeButtons();
        setupSearchPage();
        setupFavoritesPage();
        setupWatchlistPage();
        setupProfilePage();

        loadUserInfo();
        loadFavorites();
        loadWatchlist();
        showPage(R.id.nav_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && userId != -1) {
            loadUserInfo();
            loadFavorites();
            loadWatchlist();
            if (movieAdapter != null) {
                movieAdapter.notifyDataSetChanged();
            }
        }
    }

    private void connectViews() {
        pageHome = findViewById(R.id.pageHome);
        pageSearch = findViewById(R.id.pageSearch);
        pageFavorites = findViewById(R.id.pageFavorites);
        pageWatchlist = findViewById(R.id.pageWatchlist);
        pageProfile = findViewById(R.id.pageProfile);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        editTextMovieName = findViewById(R.id.editTextMovieName);
        progressBar = findViewById(R.id.progressBar);
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textHomeFavoriteCount = findViewById(R.id.textHomeFavoriteCount);
        textHomeWatchlistCount = findViewById(R.id.textHomeWatchlistCount);
        textViewEmptyFavoritesMain = findViewById(R.id.textViewEmptyFavoritesMain);
        textViewEmptyWatchlistMain = findViewById(R.id.textViewEmptyWatchlistMain);
        textViewProfileNameMain = findViewById(R.id.textViewProfileNameMain);
        textViewProfileEmailMain = findViewById(R.id.textViewProfileEmailMain);
        textViewProfileFavoriteCountMain = findViewById(R.id.textViewProfileFavoriteCountMain);
        textViewProfileWatchlistCountMain = findViewById(R.id.textViewProfileWatchlistCountMain);
        recyclerViewMovies = findViewById(R.id.recyclerViewMovies);
        recyclerViewFavoritesMain = findViewById(R.id.recyclerViewFavoritesMain);
        recyclerViewWatchlistMain = findViewById(R.id.recyclerViewWatchlistMain);
    }

    private void setupNavigation() {
        bottomNavigation.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                showPage(item.getItemId());
                return true;
            }
        });
    }

    private void setupHomeButtons() {
        connectHomeSearchButton(R.id.sliderBatman, "batman");
        connectHomeSearchButton(R.id.sliderMatrix, "matrix");
        connectHomeSearchButton(R.id.sliderInception, "inception");
        connectHomeSearchButton(R.id.buttonPopularInterstellar, "interstellar");
        connectHomeSearchButton(R.id.buttonPopularInception, "inception");
        connectHomeSearchButton(R.id.buttonPopularJoker, "joker");
        connectHomeSearchButton(R.id.buttonCategoryAction, "action");
        connectHomeSearchButton(R.id.buttonCategoryDrama, "drama");
        connectHomeSearchButton(R.id.buttonCategorySciFi, "science fiction");

        findViewById(R.id.buttonGoSearch).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomNavigation.setSelectedItemId(R.id.nav_search);
            }
        });

        findViewById(R.id.buttonGoWatchlist).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomNavigation.setSelectedItemId(R.id.nav_watchlist);
            }
        });
    }

    private void connectHomeSearchButton(int viewId, String query) {
        findViewById(viewId).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openSearchWithQuery(query);
            }
        });
    }

    private void setupSearchPage() {
        Button buttonSearch = findViewById(R.id.buttonSearch);

        recyclerViewMovies.setLayoutManager(new LinearLayoutManager(this));
        movieAdapter = new MovieAdapter(new ArrayList<>(), new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                openDetail(movie.getImdbID());
            }
        }, new MovieAdapter.OnFavoriteClickListener() {
            @Override
            public void onFavoriteClick(Movie movie) {
                toggleFavorite(movie);
            }
        }, new MovieAdapter.OnWatchlistClickListener() {
            @Override
            public void onWatchlistClick(Movie movie) {
                toggleWatchlist(movie);
            }
        }, new MovieAdapter.FavoriteChecker() {
            @Override
            public boolean isFavorite(Movie movie) {
                return databaseHelper.isFavorite(userId, movie.getImdbID());
            }
        }, new MovieAdapter.WatchlistChecker() {
            @Override
            public boolean isWatchlist(Movie movie) {
                return databaseHelper.isWatchlist(userId, movie.getImdbID());
            }
        });
        recyclerViewMovies.setAdapter(movieAdapter);

        buttonSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String movieName = editTextMovieName.getText().toString().trim();

                if (movieName.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Lütfen film adı yazın", Toast.LENGTH_SHORT).show();
                } else {
                    searchMovies(movieName);
                }
            }
        });
    }

    private void setupFavoritesPage() {
        recyclerViewFavoritesMain.setLayoutManager(new LinearLayoutManager(this));
        favoriteAdapter = new FavoriteAdapter(new ArrayList<>(), new FavoriteAdapter.OnFavoriteClickListener() {
            @Override
            public void onFavoriteClick(Movie movie) {
                openDetail(movie.getImdbID());
            }
        });
        recyclerViewFavoritesMain.setAdapter(favoriteAdapter);
    }

    private void setupWatchlistPage() {
        recyclerViewWatchlistMain.setLayoutManager(new LinearLayoutManager(this));
        watchlistAdapter = new FavoriteAdapter(new ArrayList<>(), new FavoriteAdapter.OnFavoriteClickListener() {
            @Override
            public void onFavoriteClick(Movie movie) {
                openDetail(movie.getImdbID());
            }
        });
        recyclerViewWatchlistMain.setAdapter(watchlistAdapter);
    }

    private void setupProfilePage() {
        Button buttonLogoutMain = findViewById(R.id.buttonLogoutMain);
        buttonLogoutMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sessionManager.logout();
                openAuthActivity();
            }
        });
    }

    private void showPage(int menuId) {
        pageHome.setVisibility(menuId == R.id.nav_home ? View.VISIBLE : View.GONE);
        pageSearch.setVisibility(menuId == R.id.nav_search ? View.VISIBLE : View.GONE);
        pageFavorites.setVisibility(menuId == R.id.nav_favorites ? View.VISIBLE : View.GONE);
        pageWatchlist.setVisibility(menuId == R.id.nav_watchlist ? View.VISIBLE : View.GONE);
        pageProfile.setVisibility(menuId == R.id.nav_profile ? View.VISIBLE : View.GONE);

        if (menuId != R.id.nav_search) {
            loadFavorites();
            loadWatchlist();
            loadUserInfo();
        }
    }

    private void openSearchWithQuery(String query) {
        bottomNavigation.setSelectedItemId(R.id.nav_search);
        editTextMovieName.setText(query);
        searchMovies(query);
    }

    private void searchMovies(String movieName) {
        progressBar.setVisibility(View.VISIBLE);

        Call<MovieResponse> call = apiService.searchMovies(movieName, API_KEY);
        call.enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    MovieResponse movieResponse = response.body();

                    if ("True".equals(movieResponse.getResponse()) && movieResponse.getMovies() != null) {
                        movieAdapter.setMovieList(movieResponse.getMovies());
                    } else {
                        movieAdapter.setMovieList(new ArrayList<>());
                        Toast.makeText(MainActivity.this, movieResponse.getError(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "API cevabı okunamadı", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Hata: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleFavorite(Movie movie) {
        if (databaseHelper.isFavorite(userId, movie.getImdbID())) {
            databaseHelper.removeFavorite(userId, movie.getImdbID());
            Toast.makeText(this, "Favoriden çıkarıldı", Toast.LENGTH_SHORT).show();
        } else {
            boolean isSaved = databaseHelper.addFavorite(userId, movie.getImdbID(), movie.getTitle(), movie.getYear(), movie.getPoster());
            Toast.makeText(this, isSaved ? "Favorilere eklendi" : "Favoriye eklenemedi", Toast.LENGTH_SHORT).show();
        }

        movieAdapter.notifyDataSetChanged();
        loadFavorites();
    }

    private void toggleWatchlist(Movie movie) {
        if (databaseHelper.isWatchlist(userId, movie.getImdbID())) {
            databaseHelper.removeWatchlist(userId, movie.getImdbID());
            Toast.makeText(this, "İzleme listesinden çıkarıldı", Toast.LENGTH_SHORT).show();
        } else {
            boolean isSaved = databaseHelper.addWatchlist(userId, movie.getImdbID(), movie.getTitle(), movie.getYear(), movie.getPoster());
            Toast.makeText(this, isSaved ? "İzleme listesine eklendi" : "İzleme listesine eklenemedi", Toast.LENGTH_SHORT).show();
        }

        movieAdapter.notifyDataSetChanged();
        loadWatchlist();
    }

    private void loadFavorites() {
        int favoriteCount = databaseHelper.getFavoriteCount(userId);
        textHomeFavoriteCount.setText(favoriteCount + " favori film");
        textViewProfileFavoriteCountMain.setText(favoriteCount + " favori film");
        favoriteAdapter.setFavoriteList(databaseHelper.getFavorites(userId));

        textViewEmptyFavoritesMain.setVisibility(favoriteCount == 0 ? View.VISIBLE : View.GONE);
    }

    private void loadWatchlist() {
        int watchlistCount = databaseHelper.getWatchlistCount(userId);
        textHomeWatchlistCount.setText(watchlistCount + " izlenecek film");
        textViewProfileWatchlistCountMain.setText(watchlistCount + " izlenecek film");
        watchlistAdapter.setFavoriteList(databaseHelper.getWatchlist(userId));

        textViewEmptyWatchlistMain.setVisibility(watchlistCount == 0 ? View.VISIBLE : View.GONE);
    }

    private void loadUserInfo() {
        String name = databaseHelper.getUserName(userId);
        String email = databaseHelper.getUserEmail(userId);

        textViewWelcome.setText("Merhaba, " + name);
        textViewProfileNameMain.setText(name);
        textViewProfileEmailMain.setText(email);
    }

    private void openDetail(String imdbID) {
        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
        intent.putExtra("imdbID", imdbID);
        startActivity(intent);
    }

    private void openAuthActivity() {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
