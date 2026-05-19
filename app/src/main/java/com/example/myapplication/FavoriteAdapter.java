package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {

    private List<Movie> favoriteList;
    private OnFavoriteClickListener listener;

    public FavoriteAdapter(List<Movie> favoriteList, OnFavoriteClickListener listener) {
        this.favoriteList = favoriteList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        Movie movie = favoriteList.get(position);

        holder.textViewFavoriteTitle.setText(movie.getTitle());
        holder.textViewFavoriteYear.setText(movie.getYear());

        if (movie.getPoster() != null && !movie.getPoster().equals("N/A")) {
            Glide.with(holder.itemView.getContext())
                    .load(movie.getPoster())
                    .into(holder.imageViewFavoritePoster);
        } else {
            holder.imageViewFavoritePoster.setImageResource(R.mipmap.ic_launcher);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onFavoriteClick(movie);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return favoriteList.size();
    }

    public void setFavoriteList(List<Movie> newFavoriteList) {
        favoriteList = newFavoriteList;
        notifyDataSetChanged();
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Movie movie);
    }

    static class FavoriteViewHolder extends RecyclerView.ViewHolder {

        ImageView imageViewFavoritePoster;
        TextView textViewFavoriteTitle;
        TextView textViewFavoriteYear;

        public FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);

            imageViewFavoritePoster = itemView.findViewById(R.id.imageViewFavoritePoster);
            textViewFavoriteTitle = itemView.findViewById(R.id.textViewFavoriteTitle);
            textViewFavoriteYear = itemView.findViewById(R.id.textViewFavoriteYear);
        }
    }
}
