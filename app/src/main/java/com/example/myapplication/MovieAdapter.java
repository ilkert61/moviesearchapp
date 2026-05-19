package com.example.myapplication;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movieList;
    private OnMovieClickListener listener;
    private OnFavoriteClickListener favoriteClickListener;
    private OnWatchlistClickListener watchlistClickListener;
    private FavoriteChecker favoriteChecker;
    private WatchlistChecker watchlistChecker;

    public MovieAdapter(List<Movie> movieList,
                        OnMovieClickListener listener,
                        OnFavoriteClickListener favoriteClickListener,
                        OnWatchlistClickListener watchlistClickListener,
                        FavoriteChecker favoriteChecker,
                        WatchlistChecker watchlistChecker) {
        this.movieList = movieList;
        this.listener = listener;
        this.favoriteClickListener = favoriteClickListener;
        this.watchlistClickListener = watchlistClickListener;
        this.favoriteChecker = favoriteChecker;
        this.watchlistChecker = watchlistChecker;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.textViewMovieTitle.setText(movie.getTitle());
        holder.textViewMovieYear.setText(movie.getYear());

        if (movie.getPoster() != null && !movie.getPoster().equals("N/A")) {
            Glide.with(holder.itemView.getContext())
                    .load(movie.getPoster())
                    .into(holder.imageViewPoster);
        } else {
            holder.imageViewPoster.setImageResource(R.mipmap.ic_launcher);
        }

        boolean isFavorite = favoriteChecker != null && favoriteChecker.isFavorite(movie);
        if (isFavorite) {
            holder.buttonFavorite.setText("Favoriden Çık");
            holder.buttonFavorite.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DC2626")));
            holder.buttonFavorite.setTextColor(Color.WHITE);
        } else {
            holder.buttonFavorite.setText("Favori");
            holder.buttonFavorite.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F59E0B")));
            holder.buttonFavorite.setTextColor(Color.parseColor("#111827"));
        }

        boolean isWatchlist = watchlistChecker != null && watchlistChecker.isWatchlist(movie);
        if (isWatchlist) {
            holder.buttonWatchlist.setText("Listeden Çık");
            holder.buttonWatchlist.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0F766E")));
        } else {
            holder.buttonWatchlist.setText("İzlenecek");
            holder.buttonWatchlist.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2563EB")));
        }
        holder.buttonWatchlist.setTextColor(Color.WHITE);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onMovieClick(movie);
                }
            }
        });

        holder.buttonFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (favoriteClickListener != null) {
                    favoriteClickListener.onFavoriteClick(movie);
                }
            }
        });

        holder.buttonWatchlist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (watchlistClickListener != null) {
                    watchlistClickListener.onWatchlistClick(movie);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public void setMovieList(List<Movie> newMovieList) {
        movieList = newMovieList;
        notifyDataSetChanged();
    }

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Movie movie);
    }

    public interface OnWatchlistClickListener {
        void onWatchlistClick(Movie movie);
    }

    public interface FavoriteChecker {
        boolean isFavorite(Movie movie);
    }

    public interface WatchlistChecker {
        boolean isWatchlist(Movie movie);
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {

        ImageView imageViewPoster;
        TextView textViewMovieTitle;
        TextView textViewMovieYear;
        Button buttonFavorite;
        Button buttonWatchlist;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);

            imageViewPoster = itemView.findViewById(R.id.imageViewPoster);
            textViewMovieTitle = itemView.findViewById(R.id.textViewMovieTitle);
            textViewMovieYear = itemView.findViewById(R.id.textViewMovieYear);
            buttonFavorite = itemView.findViewById(R.id.buttonFavorite);
            buttonWatchlist = itemView.findViewById(R.id.buttonWatchlist);
        }
    }
}
