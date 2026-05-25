package fun.qvxnt.cinemaroulette.api;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class FResponse {
    @SerializedName("films")
    private List<Movie> films;
    @SerializedName("items")
    private List<Movie> items;

    public List<Movie> getFilms() {
        List<Movie> source = (films != null) ? films : items;
        if (source == null) return new ArrayList<>();

        List<Movie> validMovies = new ArrayList<>();
        for (Movie m : source) {
            if (m.getName() == null) continue;
            validMovies.add(m);
        }
        return validMovies;
    }
}