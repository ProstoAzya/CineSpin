package fun.qvxnt.cinemaroulette.viewmodel;

import android.content.Context;
import android.os.Looper;
import android.os.Handler;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import fun.qvxnt.cinemaroulette.api.Movie;
import fun.qvxnt.cinemaroulette.api.MovieRepository;
import fun.qvxnt.cinemaroulette.someRandomShit.GenresData;
import fun.qvxnt.cinemaroulette.someRandomShit.SearchMode;
import fun.qvxnt.cinemaroulette.someRandomShit.SingleLiveEvent;
import fun.qvxnt.cinemaroulette.viewmodel.RouletteStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MovieViewModel extends ViewModel {
    private static final String TAG = "MovieViewModel";

    private final MovieRepository repository;
    private final RouletteStorage storage;

    private final MutableLiveData<List<Movie>> allMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> rouletteMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> similarMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> likedMovies = new MutableLiveData<>();
    private final SingleLiveEvent<String> error = new SingleLiveEvent<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private int currentPage = 1;
    private boolean isLastPage = false;

    private Integer currentGenre, currentCountry, currentMinYear, currentMaxYear = null;
    private Float currentMinRating, currentMaxRating = null;
    private String currentQuery, currentOrder = null;

    private Runnable searchRunnable;
    private Handler handler = new Handler(Looper.getMainLooper());


    public MovieViewModel(MovieRepository repository, Context context) {
        this.repository = repository;
        this.storage = new RouletteStorage(context);
        List<Movie> savedMovies = storage.loadMovies();
        rouletteMovies.setValue(savedMovies);
        likedMovies.setValue(storage.loadLikedMovies());
    }

    public LiveData<List<Movie>> getAllMovies() { return allMovies; }
    public LiveData<List<Movie>> getRouletteMovies() { return rouletteMovies; }
    public LiveData<List<Movie>> getSimilarMovies() { return similarMovies; }
    public LiveData<List<Movie>> getLikedMovies() { return likedMovies; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    public void loadTopFilms() {
        if (isLoading.getValue() != null && isLoading.getValue()) return;

        isLoading.setValue(true);
        currentPage = 1;
        isLastPage = false;

        Integer genreToLoad = currentGenre;
        if (genreToLoad == null && currentQuery == null && currentOrder == null
                && currentCountry == null && currentMinRating == null && currentMaxRating == null) {
            genreToLoad = getMostLikedGenreId();
        }

        repository.getMovies(currentOrder, genreToLoad, currentCountry, currentMinRating, currentMaxRating,
                currentMinYear, currentMaxYear, null, currentPage, new MovieRepository.MovieCallback() {
                    @Override
                    public void onSuccess(List<Movie> films) {
                        allMovies.postValue(films);
                        isLoading.postValue(false);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        error.postValue(errorMessage);
                        isLoading.postValue(false);
                    }
                });
    }

    public void loadMoviesByFilter(String order, Integer genre, Integer country, Float minRating, Float maxRating, Integer minYear, Integer maxYear, String input) {
        if (searchRunnable != null) {
            handler.removeCallbacks(searchRunnable);
        }

        currentGenre = genre;
        currentCountry = country;
        currentMinRating = minRating;
        currentMaxRating = maxRating;
        currentMinYear = minYear;
        currentMaxYear = maxYear;
        currentQuery = (input != null && !input.trim().isEmpty()) ? input : null;
        currentOrder = order;
        currentPage = 1;
        isLastPage = false;

        isLoading.setValue(true);
        repository.getMovies(order, genre, country, minRating, maxRating,
                minYear, maxYear, input, currentPage, new MovieRepository.MovieCallback() {
                    @Override
                    public void onSuccess(List<Movie> films) {
                        allMovies.postValue(films);
                        isLoading.postValue(false);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        error.postValue(errorMessage);
                        isLoading.postValue(false);
                    }
                });
    }

    public void resetFilters() {
        currentGenre = null;
        currentCountry = null;
        currentMinRating = null;
        currentMaxRating = null;
        currentMinYear = null;
        currentMaxYear = null;
        currentPage = 1;
        currentOrder = null;
        isLastPage = false;
    }

    public Integer getCurrentGenre() { return currentGenre; }
    public Integer getCurrentCountry() { return currentCountry; }
    public Float getCurrentMinRating() { return currentMinRating; }
    public Float getCurrentMaxRating() { return currentMaxRating; }
    public Integer getCurrentMinYear() { return currentMinYear; }
    public Integer getCurrentMaxYear() { return currentMaxYear; }
    public String getCurrentOrder() { return currentOrder; }
    public String getCurrentQuery() { return currentQuery; }

    public void searchMovies(String input) {
        if (searchRunnable != null) {
            handler.removeCallbacks(searchRunnable);
        }

        final String query = input.trim();

        currentPage = 1;
        isLastPage = false;
        searchRunnable = () -> {
            if (input.isEmpty()) {
                currentQuery = null;
                loadTopFilms();
            } else {
                currentQuery = query;
                isLoading.setValue(true);
                repository.getMovies(currentOrder, currentGenre, currentCountry, currentMinRating, currentMaxRating,
                        currentMinYear, currentMaxYear, query, currentPage, new MovieRepository.MovieCallback() {
                    @Override
                    public void onSuccess(List<Movie> films) {
                        allMovies.postValue(films);
                        isLoading.postValue(false);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        error.postValue(errorMessage);
                        isLoading.postValue(false);
                    }
                });
            }
        };

        handler.postDelayed(searchRunnable, 700);
    }

    private void appendMovies(List<Movie> newFilms) {
        List<Movie> currentFilms = allMovies.getValue();
        if (currentFilms == null) {
            currentFilms = new ArrayList<>();
        }
        else {
            currentFilms = new ArrayList<>(currentFilms);
        }
        currentFilms.addAll(newFilms);
        allMovies.postValue(currentFilms);
    }

    public void loadNextPage() {
        if (Boolean.TRUE.equals(isLoading.getValue()) || isLastPage) return;

        isLoading.setValue(true);
        currentPage++;

        Integer genreToLoad = currentGenre;
        if (genreToLoad == null && currentQuery == null && currentOrder == null
                && currentCountry == null && currentMinRating == null && currentMaxRating == null) {
            genreToLoad = getMostLikedGenreId();
        }

        repository.getMovies(currentOrder, genreToLoad, currentCountry, currentMinRating, currentMaxRating,
                currentMinYear, currentMaxYear, currentQuery, currentPage, new MovieRepository.MovieCallback() {
                    @Override
                    public void onSuccess(List<Movie> films) {
                        if (films.isEmpty()) {
                            isLastPage = true;
                        } else {
                            appendMovies(films);
                        }
                        isLoading.postValue(false);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        isLoading.postValue(false);
                        currentPage--;
                        error.postValue(errorMessage);
                    }
                });
    }

    public void loadSimilarFor(int movieId) {
        repository.getSimilarMovies(movieId, new MovieRepository.MovieCallback() {
            @Override
            public void onSuccess(List<Movie> films) {
                similarMovies.postValue(films);
            }
            @Override
            public void onError(String errorMessage) {
                error.postValue(errorMessage);
            }
        });
    }

    public void clearSimilarMovies() {
        similarMovies.postValue(new ArrayList<>());
    }

    public void addToRoulette(Movie movie) {
        if (movie.getInfo() == null || movie.getInfo().isEmpty()) {
            repository.getMovie(movie.getId(), new MovieRepository.MovieCallback() {
                @Override
                public void onSuccess(List<Movie> fullMovie) {
                    saveToRouletteDatabase(fullMovie.get(0));
                }

                @Override
                public void onError(String error) {
                    saveToRouletteDatabase(movie);
                }
            });
        } else {
            saveToRouletteDatabase(movie);
        }
    }

    public void addToLiked(Movie movie) {
        List<Movie> current = likedMovies.getValue();
        current = (current == null) ? new ArrayList<>() : new ArrayList<>(current);
        if (!current.contains(movie)) {
            current.add(movie);
            likedMovies.setValue(current);
            storage.saveLikedMovies(current);
        }
    }

    public void removeFromLiked(Movie movie) {
        List<Movie> current = likedMovies.getValue();
        if (current == null) return;
        current = new ArrayList<>(current);
        current.remove(movie);
        likedMovies.setValue(current);
        storage.saveLikedMovies(current);
    }

    public Integer getMostLikedGenreId() {
        List<Movie> liked = likedMovies.getValue();
        if (liked == null || liked.isEmpty()) return null;

        Map<String, Integer> genreCounts = new HashMap<>();
        for (Movie movie : liked) {
            if (movie.getGenres() != null) {
                for (Movie.Genre g : movie.getGenres()) {
                    String genreName = g.getGenre().toLowerCase().trim();
                    genreCounts.put(genreName, genreCounts.getOrDefault(genreName, 0) + 1);
                }
            }
        }

        String favoriteGenreName = null;
        int maxCount = -1;
        for (Map.Entry<String, Integer> entry : genreCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                favoriteGenreName = entry.getKey();
            }
        }

        if (favoriteGenreName == null) return null;

        String formattedGenre = favoriteGenreName.substring(0, 1).toUpperCase() + favoriteGenreName.substring(1);

        return GenresData.GENRES.get(formattedGenre);
    }

    public void saveLastRolledMovieId(int movieId) {
        storage.saveLastRolledMovieId(movieId);
    }

    public int getLastRolledMovieId() {
        return storage.getLastRolledMovieId();
    }

    public Map<Long, Movie> getRecommendationsMap(List<Movie> films) {
        Map<Long, Movie> recMap = new HashMap<>();
        if (films == null || films.isEmpty()) return recMap;

        Integer favoriteGenreId = getMostLikedGenreId();

        for (Movie movie : films) {
            for (Movie candidate : films) {
                if (candidate.getId() == movie.getId()) continue;

                if (favoriteGenreId != null && hasGenreId(candidate, favoriteGenreId)) {
                    recMap.put((long) movie.getId(), candidate);
                    break;
                }
                else if (hasCommonGenre(movie, candidate)) {
                    recMap.put((long) movie.getId(), candidate);
                    break;
                }
            }
        }
        return recMap;
    }

    private boolean hasGenreId(Movie movie, int genreId) {
        if (movie.getGenres() == null) return false;
        for (Movie.Genre g : movie.getGenres()) {
            Integer id = fun.qvxnt.cinemaroulette.someRandomShit.GenresData.GENRES.get(g.getGenre());
            if (id != null && id == genreId) return true;
        }
        return false;
    }

    private boolean hasCommonGenre(Movie m1, Movie m2) {
        if (m1.getGenres() == null || m2.getGenres() == null) return false;
        for (Movie.Genre g1 : m1.getGenres()) {
            for (Movie.Genre g2 : m2.getGenres()) {
                if (g1.getGenre().equals(g2.getGenre())) return true;
            }
        }
        return false;
    }

    private void saveToRouletteDatabase(Movie movie) {
        List<Movie> current = rouletteMovies.getValue();
        current = (current == null) ? new ArrayList<>() : new ArrayList<>(current);

        if (!current.contains(movie)) {
            movie.setSelectedForRoulette(true);
            current.add(movie);
            rouletteMovies.setValue(current);
            storage.saveMovies(current);
        }
    }

    public void removeFromRoulette(Movie movie) {
        List<Movie> current = rouletteMovies.getValue();
        if (current == null) return;

        current = new ArrayList<>(current);
        current.remove(movie);

        movie.setSelectedForRoulette(false);
        rouletteMovies.setValue(current);
        storage.saveMovies(current);
    }

    public void clearRoulette() {
        List<Movie> current = rouletteMovies.getValue();
        if (current != null) {
            for (Movie movie : current) movie.setSelectedForRoulette(false);
        }
        List<Movie> empty = new ArrayList<>();
        rouletteMovies.setValue(empty);
        storage.saveMovies(empty);
    }

    public Movie getRandomMovie() {
        List<Movie> current = rouletteMovies.getValue();
        if (current == null || current.isEmpty()) return null;

        Random random = new Random();
        return current.get(random.nextInt(current.size()));
    }
}