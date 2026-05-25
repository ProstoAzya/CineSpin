package fun.qvxnt.cinemaroulette.viewmodel;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import fun.qvxnt.cinemaroulette.api.Movie;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class RouletteStorage {
    private static final String PREFS_NAME = "cinema_roulette_prefs";
    private static final String KEY_LIKED = "liked_movies";
    private static final String KEY_MOVIES = "selected_movies";
    private static final String KEY_LAST_ROLLED = "last_rolled_id";
    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    public RouletteStorage(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public void saveMovies(List<Movie> movies) {
        String json = gson.toJson(movies);
        sharedPreferences.edit().putString(KEY_MOVIES, json).apply();
    }

    public List<Movie> loadMovies() {
        String json = sharedPreferences.getString(KEY_MOVIES, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Movie>>() {}.getType();
        List<Movie> movies = gson.fromJson(json, type);
        return movies != null ? movies : new ArrayList<>();
    }

    public void saveLikedMovies(List<Movie> movies) {
        String json = gson.toJson(movies);
        sharedPreferences.edit().putString(KEY_LIKED, json).apply();
    }

    public List<Movie> loadLikedMovies() {
        String json = sharedPreferences.getString(KEY_LIKED, null);
        if (json == null) return new ArrayList<>();
        java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<List<Movie>>() {}.getType();
        List<Movie> movies = gson.fromJson(json, type);
        return movies != null ? movies : new ArrayList<>();
    }

    public void saveLastRolledMovieId(int movieId) {
        sharedPreferences.edit().putInt(KEY_LAST_ROLLED, movieId).apply();
    }

    public int getLastRolledMovieId() {
        return sharedPreferences.getInt(KEY_LAST_ROLLED, -1);
    }
}