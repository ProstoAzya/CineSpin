package fun.qvxnt.cinemaroulette.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface KinopoiskApi {
    @Headers({
            "X-API-KEY: 727c69ee-faaf-46d3-95ef-788674314a2c",
            "Content-Type: application/json"
    })
    @GET("api/v2.2/films")
    Call<FResponse> getMoviesByFilters(@QueryMap java.util.Map<String, String> options);

    @Headers({
            "X-API-KEY: 727c69ee-faaf-46d3-95ef-788674314a2c",
            "Content-Type: application/json"
    })
    @GET("api/v2.2/films/{filmId}/similars")
    Call<FResponse> getSimilarMovies(@Path("filmId") int filmId);

    @Headers({
            "X-API-KEY: 727c69ee-faaf-46d3-95ef-788674314a2c",
            "Content-Type: application/json"
    })
    @GET("api/v2.2/films/{filmId}")
    Call<Movie> getMovie(@Path("filmId") int filmId);
}
