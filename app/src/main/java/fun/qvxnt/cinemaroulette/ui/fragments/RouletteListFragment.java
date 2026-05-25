package fun.qvxnt.cinemaroulette.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class RouletteListFragment extends Fragment {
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

        Button clearButton = new Button(requireContext());
        clearButton.setText("Очистить рулетку 🗑️");
        clearButton.setBackgroundResource(R.drawable.bg_searchbar);

        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                0,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(40, 20, 40, 20);
        params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        params.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;

        clearButton.setLayoutParams(params);
        searchContainer.addView(clearButton);

        clearButton.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Очистить список?")
                    .setMessage("Все выбранные фильмы будут удалены из рулетки.")
                    .setPositiveButton("Да", (dialog, which) -> viewModel.clearRoulette())
                    .setNegativeButton("Отмена", null)
                    .show();
        });

        RecyclerView rv = view.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MovieAdapter(null);
        adapter.setRouletteMode(true, movie -> {
            viewModel.removeFromRoulette(movie);
        });
        rv.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(MovieViewModel.class);

        viewModel.getRouletteMovies().observe(getViewLifecycleOwner(), movies -> {
            adapter.setMovies(movies);
            view.findViewById(R.id.emptyText).setVisibility(movies.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getRouletteMovies().observe(getViewLifecycleOwner(), selectedMovies -> {
            adapter.setMovies(selectedMovies);
        });
    }
}
