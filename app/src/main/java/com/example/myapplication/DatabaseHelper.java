package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "movie_search.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE favorites (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "imdb_id TEXT NOT NULL, " +
                "title TEXT, " +
                "year TEXT, " +
                "poster TEXT, " +
                "UNIQUE(user_id, imdb_id))");

        db.execSQL("CREATE TABLE watchlist (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "imdb_id TEXT NOT NULL, " +
                "title TEXT, " +
                "year TEXT, " +
                "poster TEXT, " +
                "UNIQUE(user_id, imdb_id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE IF NOT EXISTS watchlist (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "imdb_id TEXT NOT NULL, " +
                    "title TEXT, " +
                    "year TEXT, " +
                    "poster TEXT, " +
                    "UNIQUE(user_id, imdb_id))");
        }
    }

    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);

        long result = db.insert("users", null, values);
        return result != -1;
    }

    public int loginUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email = ? AND password = ?",
                new String[]{email, password}
        );

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }

        cursor.close();
        return userId;
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?", new String[]{email});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public String getUserName(int userId) {
        return getUserColumn(userId, "name");
    }

    public String getUserEmail(int userId) {
        return getUserColumn(userId, "email");
    }

    private String getUserColumn(int userId, String columnName) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + columnName + " FROM users WHERE id = ?", new String[]{String.valueOf(userId)});

        String value = "";
        if (cursor.moveToFirst()) {
            value = cursor.getString(0);
        }

        cursor.close();
        return value;
    }

    public boolean addFavorite(int userId, String imdbID, String title, String year, String poster) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("imdb_id", imdbID);
        values.put("title", title);
        values.put("year", year);
        values.put("poster", poster);

        long result = db.insert("favorites", null, values);
        return result != -1;
    }

    public boolean isFavorite(int userId, String imdbID) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM favorites WHERE user_id = ? AND imdb_id = ?",
                new String[]{String.valueOf(userId), imdbID}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public void removeFavorite(int userId, String imdbID) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("favorites", "user_id = ? AND imdb_id = ?", new String[]{String.valueOf(userId), imdbID});
    }

    public int getFavoriteCount(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM favorites WHERE user_id = ?",
                new String[]{String.valueOf(userId)}
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public List<Movie> getFavorites(int userId) {
        List<Movie> favoriteList = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT imdb_id, title, year, poster FROM favorites WHERE user_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );

        while (cursor.moveToNext()) {
            String imdbID = cursor.getString(0);
            String title = cursor.getString(1);
            String year = cursor.getString(2);
            String poster = cursor.getString(3);
            favoriteList.add(new Movie(title, year, poster, imdbID));
        }

        cursor.close();
        return favoriteList;
    }

    public boolean addWatchlist(int userId, String imdbID, String title, String year, String poster) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("imdb_id", imdbID);
        values.put("title", title);
        values.put("year", year);
        values.put("poster", poster);

        long result = db.insert("watchlist", null, values);
        return result != -1;
    }

    public boolean isWatchlist(int userId, String imdbID) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM watchlist WHERE user_id = ? AND imdb_id = ?",
                new String[]{String.valueOf(userId), imdbID}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public void removeWatchlist(int userId, String imdbID) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("watchlist", "user_id = ? AND imdb_id = ?", new String[]{String.valueOf(userId), imdbID});
    }

    public int getWatchlistCount(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM watchlist WHERE user_id = ?",
                new String[]{String.valueOf(userId)}
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public List<Movie> getWatchlist(int userId) {
        List<Movie> watchlist = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT imdb_id, title, year, poster FROM watchlist WHERE user_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );

        while (cursor.moveToNext()) {
            String imdbID = cursor.getString(0);
            String title = cursor.getString(1);
            String year = cursor.getString(2);
            String poster = cursor.getString(3);
            watchlist.add(new Movie(title, year, poster, imdbID));
        }

        cursor.close();
        return watchlist;
    }
}
