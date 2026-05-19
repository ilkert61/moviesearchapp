package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    private TextView textViewProfileName;
    private TextView textViewProfileEmail;
    private TextView textViewFavoriteCount;
    private TextView textViewEmptyFavorites;
    private Button buttonLogout;
    private RecyclerView recyclerViewFavorites;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private FavoriteAdapter favoriteAdapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        if (userId == -1) {
            openAuthActivity();
            return;
        }

        textViewProfileName = findViewById(R.id.textViewProfileName);
        textViewProfileEmail = findViewById(R.id.textViewProfileEmail);
        textViewFavoriteCount = findViewById(R.id.textViewFavoriteCount);
        textViewEmptyFavorites = findViewById(R.id.textViewEmptyFavorites);
        buttonLogout = findViewById(R.id.buttonLogout);
        recyclerViewFavorites = findViewById(R.id.recyclerViewFavorites);

        recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(this));
        favoriteAdapter = new FavoriteAdapter(new ArrayList<>(), new FavoriteAdapter.OnFavoriteClickListener() {
            @Override
            public void onFavoriteClick(Movie movie) {
                Intent intent = new Intent(ProfileActivity.this, DetailActivity.class);
                intent.putExtra("imdbID", movie.getImdbID());
                startActivity(intent);
            }
        });
        recyclerViewFavorites.setAdapter(favoriteAdapter);

        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sessionManager.logout();
                openAuthActivity();
            }
        });

        loadProfile();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && userId != -1) {
            loadProfile();
        }
    }

    private void loadProfile() {
        textViewProfileName.setText(databaseHelper.getUserName(userId));
        textViewProfileEmail.setText(databaseHelper.getUserEmail(userId));

        int favoriteCount = databaseHelper.getFavoriteCount(userId);
        textViewFavoriteCount.setText(favoriteCount + " favori film");
        favoriteAdapter.setFavoriteList(databaseHelper.getFavorites(userId));

        if (favoriteCount == 0) {
            textViewEmptyFavorites.setVisibility(View.VISIBLE);
        } else {
            textViewEmptyFavorites.setVisibility(View.GONE);
        }
    }

    private void openAuthActivity() {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
