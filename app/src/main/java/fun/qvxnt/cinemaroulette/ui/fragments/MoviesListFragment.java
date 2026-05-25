package fun.qvxnt.cinemaroulette.ui.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.stream.Collectors;

import fun.qvxnt.cinemaroulette.R;
import fun.qvxnt.cinemaroulette.api.Movie;
import fun.qvxnt.cinemaroulette.ui.MovieAdapter;
import fun.qvxnt.cinemaroulette.viewmodel.MovieViewModel;
import fun.qvxnt.cinemaroulette.viewmodel.MovieViewModelFactory;
import fun.qvxnt.cinemaroulette.api.MovieRepository;

public class MoviesListFragment extends Fragment {

    private View rootView;
    private MovieViewModel viewModel;
    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private ProgressBar progressBar;
    private TextView errorText;
    private TextView emptyText;
    private EditText searchBar;
    private ImageButton filterButton;
    private int lastSelectedMovieId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_movie_list, container, false);
        return rootView;
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        errorText = view.findViewById(R.id.errorText);
        emptyText = view.findViewById(R.id.emptyText);
        searchBar = view.findViewById(R.id.searchBar);
        filterButton = view.findViewById(R.id.filterButton);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.topMargin = 0;
            v.setPadding(0, systemBars.top, 0, 0);

            return windowInsets;
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MovieAdapter(this::onMovieToggle);
        adapter.setRouletteMode(false, null);
        recyclerView.setAdapter(adapter);
        recyclerView.setItemAnimator(null);

        MovieRepository repository = new MovieRepository();
        viewModel = new ViewModelProvider(
                requireActivity(),
                new MovieViewModelFactory(repository, requireContext())
        ).get(MovieViewModel.class);

        if (viewModel.getCurrentQuery() != null) { searchBar.setText(viewModel.getCurrentQuery()); }

        viewModel.getAllMovies().observe(getViewLifecycleOwner(), allMovies -> {
            if (allMovies == null) return;

            List<Movie> rouletteMovies = viewModel.getRouletteMovies().getValue();
            List<Movie> likedMovies = viewModel.getLikedMovies().getValue();

            // Проверяем, пишет ли юзер что-то в поиск прямо сейчас
            String query = searchBar.getText().toString().trim();
            boolean isSearching = !query.isEmpty();

            List<Movie> filteredMovies = allMovies.stream()
                    .filter(movie -> {
                        boolean inRoulette = rouletteMovies != null && rouletteMovies.stream()
                                .anyMatch(r -> r.getId() == movie.getId());

                        boolean inLiked = !isSearching && likedMovies != null && likedMovies.stream()
                                .anyMatch(l -> l.getId() == movie.getId());

                        return !inRoulette && !inLiked;
                    })
                    .collect(Collectors.toList());

            adapter.setMovies(filteredMovies);
        });

        viewModel.getRouletteMovies().observe(getViewLifecycleOwner(), roulette -> {
            adapter.notifyDataSetChanged();
        });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), this::handleLoading);
        viewModel.getError().observe(getViewLifecycleOwner(), this::handleError);

        viewModel.getSimilarMovies().observe(getViewLifecycleOwner(), similarList -> {
            if (similarList != null && lastSelectedMovieId != -1) {
                List<Movie> chosenMovies = viewModel.getRouletteMovies().getValue();
                List<Movie> filteredList = similarList.stream()
                        .filter(similar -> chosenMovies == null || chosenMovies.stream().noneMatch(chosen -> chosen.getId() == similar.getId()))
                        .collect(Collectors.toList());

                adapter.setSimilarMoviesFor(lastSelectedMovieId, filteredList);
            }
        });

        filterButton.setOnClickListener(v -> {
            FilterBottomSheet filterSheet = new FilterBottomSheet();

            filterSheet.setFilterListener(new FilterBottomSheet.FilterListener() {
                @Override
                public void onFiltersApplied(String order, Integer genre, Integer country, int minYear, int maxYear, float minRating, float maxRating) {
                    loadMoviesByFilters(order, genre, country, minYear, maxYear, minRating, maxRating);
                }

                @Override
                public void onFiltersReset() {
                    lastSelectedMovieId = -1;
                    adapter.removeRecommendationsForMovie(-1);

                    viewModel.resetFilters();
                    String query = searchBar.getText().toString();
                    viewModel.searchMovies(query);
                }
            });

            filterSheet.show(getParentFragmentManager(), "FilterSheet");
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                // бесконечный скролл
                if (dy > 0) {
                    LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                    if (layoutManager != null) {
                        int totalItemCount = layoutManager.getItemCount();
                        int lastVisibleItemCount = layoutManager.findLastVisibleItemPosition();

                        if (lastVisibleItemCount >= totalItemCount - 5) {
                            viewModel.loadNextPage();
                        }
                    }
                }
            }
        });

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence != null) {
                    lastSelectedMovieId = -1;
                    adapter.removeRecommendationsForMovie(-1);

                    viewModel.searchMovies(charSequence.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        if (viewModel.getAllMovies().getValue() == null) {
            viewModel.loadTopFilms();
        }
    }

    private void loadMoviesByFilters(String order, Integer genre, Integer country, int minYear, int maxYear, float minRating, float maxRating) {
        String currentQuery = searchBar.getText().toString();

        lastSelectedMovieId = -1;
        adapter.removeRecommendationsForMovie(-1);

        viewModel.loadMoviesByFilter(
                order,
                genre,
                country,
                minRating,
                maxRating,
                minYear,
                maxYear,
                currentQuery
        );
    }

    private void handleLoading(Boolean loading) {
        if (loading != null && loading) {
            if (adapter.getItemCount() == 0) {
                progressBar.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                emptyText.setVisibility(View.GONE);
            } else {
                progressBar.setVisibility(View.GONE);
            }
        } else {
            progressBar.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void handleError(String errorMsg) {
        if (errorMsg != null) {
            showError(errorMsg);
        }
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyText.setVisibility(View.GONE);
    }

    private void hideError() {
        errorText.setVisibility(View.GONE);
    }

    private void onMovieToggle(Movie movie, boolean checked, boolean loadSimilar) {
        if (checked) {
            viewModel.addToRoulette(movie);
            if (loadSimilar) {
                lastSelectedMovieId = movie.getId();
                viewModel.loadSimilarFor(movie.getId());
            }
        } else {
            viewModel.removeFromRoulette(movie);

            adapter.setSimilarMoviesFor(movie.getId(), null);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

//        viewModel.loadTopFilms();
    }
}
