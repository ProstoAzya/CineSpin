package fun.qvxnt.cinemaroulette.api;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Movie {
    @SerializedName(value = "kinopoiskId", alternate = {"filmId"})
    private int filmId;
    private String nameRu;
    private String nameEn;
    private String year;
    @SerializedName("ratingKinopoisk")
    private Double rating;
    private Integer filmLength;
    private List<Genre> genres;
    private String posterUrlPreview;
    private boolean selectedForRoulette;

    public static class Genre {
        private String genre;
        public String getGenre() {
            return genre;
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Genre genreObject)) return false;
            return genre.equals(genreObject.genre);
        }
        @Override
        public int hashCode() {
            return Objects.hash(genre);
        }
    }

    public int getId() {
        return filmId;
    }

    public String getName() {
        if (nameRu != null) return nameRu;
        return nameEn;
    }

    public String getYear() {
        return year;
    }

    public Float getRatingFloat() {
        if (rating == null) return 0.0f;
        return rating.floatValue();
    }

    public String getRating() {
        if (rating == null) return "—";
        return "⭐ " + rating;
    }

    public Integer getLengthInt() {
        if (filmLength == null) { return 0; }

        return filmLength;
    }

    public String getLength() {
        if (filmLength == null) { return "—"; }

        int hours = filmLength / 60;
        int minutes = filmLength % 60;
        if (hours == 0) { return minutes + "м"; }
        return hours + "ч " + minutes + "м";
    }

    public String getInfo() {
        List<String> infoParts = new ArrayList<>();
        infoParts.add(getYear());

        if (!getLength().equals("—")) { infoParts.add(getLength()); }
        if (!getRating().equals("—")) { infoParts.add(getRating()); }

        String res = String.join(" • ", infoParts);
        if (res.equals("null") || res.isEmpty()) {
            return "";
        } else { return res; }
    }

    public List<Genre> getGenres() {
        return genres;
    }

    public String getGenresString() {
        if (genres == null || genres.isEmpty()) return "";

        StringBuilder sb = new StringBuilder();

        int limit = Math.min(genres.size(), 3);
        for (int i = 0; i < limit; i++) {
            String g = genres.get(i).getGenre();
            sb.append(g.substring(0, 1).toUpperCase()).append(g.substring(1));
            if (i < limit - 1) sb.append(", ");
        }
        return sb.toString();
    }

    public String getPosterUrlPreview() {
        return posterUrlPreview;
    }

    public boolean isSelectedForRoulette() {
        return selectedForRoulette;
    }

    public void setSelectedForRoulette(boolean z) {
        this.selectedForRoulette = z;
    }

    @NonNull
    @Override
    public String toString() {
        return filmId + ": " + nameRu;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movie movie)) return false;
        return filmId == movie.filmId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(filmId);
    }
}
