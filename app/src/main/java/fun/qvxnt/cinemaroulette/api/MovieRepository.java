package fun.qvxnt.cinemaroulette.api;

import static fun.qvxnt.cinemaroulette.ui.fragments.FilterBottomSheet.MAXYEAR;
import static fun.qvxnt.cinemaroulette.ui.fragments.FilterBottomSheet.MINYEAR;

import android.util.Log;

import androidx.annotation.NonNull;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MovieRepository {
    private final KinopoiskApi api;

    public interface MovieCallback {
        void onSuccess(List<Movie> movies);
        void onError(String error);
    }

    public MovieRepository() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://kinopoiskapiunofficial.tech")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        this.api = retrofit.create(KinopoiskApi.class);
    }

    public void getMovies(String order, Integer genreId, Integer countryId,
                          Float minRating, Float maxRating,
                          Integer minYear, Integer maxYear,
                          String keyword, int page, MovieCallback callback) {

        java.util.Map<String, String> options = new java.util.HashMap<>();
        options.put("page", String.valueOf(page));


        if (order != null && !order.equals("null")) {
            if (order.equals("RATING") && minRating == null) {
                options.put("ratingFrom", "1.0");
            }
            options.put("order", order);
        } else {
            options.put("order", "NUM_VOTE");
        }

        if (genreId != null && genreId > 0) {
            options.put("genres", String.valueOf(genreId));
        }

        if (countryId != null && countryId > 0) {
            options.put("countries", String.valueOf(countryId));
        }

        if (minRating != null) options.put("ratingFrom", String.valueOf(minRating));
        if (maxRating != null) options.put("ratingTo", String.valueOf(maxRating));

        options.put("yearFrom", String.valueOf(minYear != null ? minYear : MINYEAR));
        options.put("yearTo", String.valueOf(maxYear != null ? maxYear : MAXYEAR));

        if (keyword != null && !keyword.isEmpty()) {
            options.put("keyword", keyword);
        }

        api.getMoviesByFilters(options).enqueue(new retrofit2.Callback<FResponse>() {
            @Override
            public void onResponse(@NonNull Call<FResponse> call, @NonNull retrofit2.Response<FResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().getFilms());
                } else {
                    callback.onError("Ошибка: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<FResponse> call, @NonNull Throwable t) {
                if (t instanceof java.net.UnknownHostException) {
                    callback.onError("Похоже, интернета нет. Проверь соединение!");
                } else {
                    callback.onError("Что-то пошло не так...\n" + t.getMessage());
                }
            }
        });
    }

    public void getSimilarMovies(int movieId, MovieCallback callback) {
        api.getSimilarMovies(movieId).enqueue(new Callback<FResponse>() {
            @Override
            public void onResponse(@NonNull Call<FResponse> call, @NonNull Response<FResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().getFilms());
                }
            }
            @Override
            public void onFailure(@NonNull Call<FResponse> call, @NonNull Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getMovie(int movieId, MovieCallback callback) {
        api.getMovie(movieId).enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(List.of(response.body()));
                }
            }
            @Override
            public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
}
