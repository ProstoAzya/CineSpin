package fun.qvxnt.cinemaroulette.ui.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;

import java.text.MessageFormat;

import fun.qvxnt.cinemaroulette.R;
import fun.qvxnt.cinemaroulette.api.Movie;
import fun.qvxnt.cinemaroulette.viewmodel.MovieViewModel;
import fun.qvxnt.cinemaroulette.viewmodel.MovieViewModelFactory;
import fun.qvxnt.cinemaroulette.api.MovieRepository;

public class RouletteFragment extends Fragment {

    private MovieViewModel viewModel;
    private TextView movieTitle;
    private TextView movieYear;
    private TextView movieRating;
    private ImageView moviePoster;
    private Button spinButton;
    private Button likeButton;
    private TextView emptyText;

    private Movie currentMovie = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_roulette, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        movieTitle = view.findViewById(R.id.movieTitle);
        movieYear = view.findViewById(R.id.movieYear);
        movieRating = view.findViewById(R.id.movieRating);
        moviePoster = view.findViewById(R.id.moviePoster);
        spinButton = view.findViewById(R.id.spinButton);
        likeButton = view.findViewById(R.id.likeButton);
        emptyText = view.findViewById(R.id.emptyText);

        MovieRepository repository = new MovieRepository();
        viewModel = new ViewModelProvider(
                requireActivity(),
                new MovieViewModelFactory(repository, requireContext())
        ).get(MovieViewModel.class);

        viewModel.getRouletteMovies().observe(getViewLifecycleOwner(), movies -> {
            if (movies == null || movies.isEmpty()) {
                currentMovie = null;
                showEmptyState();
            } else {
                hideEmptyState();
                if (currentMovie == null) {
                    int savedId = viewModel.getLastRolledMovieId();
                    if (savedId != -1) {
                        for (Movie m : movies) {
                            if (m.getId() == savedId) {
                                currentMovie = m;
                                break;
                            }
                        }
                    }
                    if (currentMovie != null) {
                        displayMovie(currentMovie);
                    } else {
                        spinRoulette();
                    }
                }
            }
        });

        spinButton.setOnClickListener(v -> spinRoulette());

        likeButton.setOnClickListener(v -> {
            if (currentMovie != null) {
                viewModel.addToLiked(currentMovie);
                Toast.makeText(requireContext(), "Добавлено в любимые! ❤️", Toast.LENGTH_SHORT).show();

                viewModel.removeFromRoulette(currentMovie);

                spinRoulette();
            }
        });
    }

    private void spinRoulette() {
        Movie randomMovie = viewModel.getRandomMovie();
        if (randomMovie == null) {
            currentMovie = null;
            likeButton.setVisibility(View.GONE);
            Toast.makeText(requireContext(), "Добавьте фильмы в рулетку!", Toast.LENGTH_SHORT).show();
            return;
        }

        this.currentMovie = randomMovie;
        viewModel.saveLastRolledMovieId(randomMovie.getId());
        displayMovie(randomMovie);
    }

    @SuppressLint("DefaultLocale")
    private void displayMovie(Movie movie) {
        likeButton.setVisibility(View.VISIBLE);
        movieTitle.setText(movie.getName());
        movieYear.setText(String.valueOf(movie.getYear()));
        String rating = movie.getRating();

        if (rating == null || rating.isEmpty() || rating.equals("—")) {
            movieRating.setText(getString(R.string.no_rating));
        } else {
            movieRating.setText(getString(R.string.rating_format, rating));
        }
        movieRating.setText(MessageFormat.format("{0}⭐", movie.getRating()));

        if (movie.getPosterUrlPreview() != null && !movie.getPosterUrlPreview().isEmpty()) {
            Glide.with(this)
                    .load(movie.getPosterUrlPreview())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .into(moviePoster);
        } else {
            moviePoster.setImageResource(R.drawable.ic_launcher_foreground);
        }

        moviePoster.setAlpha(0f);
        moviePoster.animate()
                .alpha(1f)
                .setDuration(500)
                .start();
    }

    private void showEmptyState() {
        movieTitle.setVisibility(View.GONE);
        movieYear.setVisibility(View.GONE);
        movieRating.setVisibility(View.GONE);
        moviePoster.setVisibility(View.GONE);
        likeButton.setVisibility(View.GONE);
        emptyText.setVisibility(View.VISIBLE);
    }

    private void hideEmptyState() {
        movieTitle.setVisibility(View.VISIBLE);
        movieYear.setVisibility(View.VISIBLE);
        movieRating.setVisibility(View.VISIBLE);
        moviePoster.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);
    }
}