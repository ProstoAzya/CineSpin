package fun.qvxnt.cinemaroulette.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import fun.qvxnt.cinemaroulette.R;
import fun.qvxnt.cinemaroulette.ui.MovieAdapter;
import fun.qvxnt.cinemaroulette.viewmodel.MovieViewModel;

public class LikedMoviesFragment extends Fragment {
    private MovieViewModel viewModel;
    private MovieAdapter adapter;
    private View rootView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_movie_list, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.topMargin = 0;
            v.setPadding(0, systemBars.top, 0, 0);
            return windowInsets;
        });

        EditText searchBar = view.findViewById(R.id.searchBar);
        ImageButton filterButton = view.findViewById(R.id.filterButton);
        ConstraintLayout searchContainer = view.findViewById(R.id.searchContainer);

        searchBar.setVisibility(View.GONE);
        filterButton.setVisibility(View.GONE);
        if (searchContainer != null) {
            searchContainer.setVisibility(View.GONE);
        }

        RecyclerView rv = view.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MovieAdapter(null);

        adapter.setFavoriteMode(true);
        rv.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(MovieViewModel.class);

        viewModel.getLikedMovies().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null) {
                adapter.setMovies(movies);
                view.findViewById(R.id.emptyText).setVisibility(movies.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }
}