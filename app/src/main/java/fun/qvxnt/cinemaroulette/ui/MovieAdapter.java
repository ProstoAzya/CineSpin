package fun.qvxnt.cinemaroulette.ui;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import fun.qvxnt.cinemaroulette.R;
import fun.qvxnt.cinemaroulette.api.Movie;

import java.util.ArrayList;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<Movie> movies = new ArrayList<>();
    private List<Movie> similarMovies = new ArrayList<>();
    private final OnMovieToggleListener toggleListener;
    private OnMovieDeleteListener deleteListener;

    private final java.util.LinkedHashMap<Integer, List<Movie>> recommendationsMap = new java.util.LinkedHashMap<>();
    private final List<Object> displayItems = new ArrayList<>();
    private boolean isRouletteMode = false;
    private boolean isFavoriteScreen = false;
    private int lastSelectedMovieId = -1;
    private final java.util.HashMap<Integer, android.os.Parcelable> scrollStates = new java.util.HashMap<>();

    private static final int TYPE_MOVIE = 0;
    private static final int TYPE_SIMILAR_ROW = 1;

    public interface OnMovieToggleListener {
        void onMovieToggle(Movie movie, boolean checked, boolean loadSimilar);
    }

    public interface OnMovieDeleteListener {
        void onDelete(Movie movie);
    }

    public MovieAdapter(OnMovieToggleListener toggleListener) {
        this.toggleListener = toggleListener;
    }

    public void setRouletteMode(boolean rouletteMode, OnMovieDeleteListener listener) {
        this.isRouletteMode = rouletteMode;
        this.deleteListener = listener;
    }

    public void setFavoriteMode(boolean fav) { this.isFavoriteScreen = fav; }

    public void addRecommendationsForMovie(int filmId, List<Movie> similar) {
        if (isRouletteMode) return;

        if (similar == null || similar.isEmpty()) {
            recommendationsMap.remove(filmId);
        } else {
            recommendationsMap.put(filmId, similar);
        }

        updateDisplayItems();
    }

    public void removeRecommendationsForMovie(int filmId) {
        recommendationsMap.remove(filmId);
        updateDisplayItems();
    }

    public void clearAllRecommendations() {
        recommendationsMap.clear();
        updateDisplayItems();
    }

    private void updateDisplayItems() {
        if (isFavoriteScreen) {
            displayItems.clear();
            displayItems.addAll(movies);
            notifyDataSetChanged();
            return;
        }

        displayItems.clear();
        for (Movie movie : movies) {
            displayItems.add(movie);

            if (recommendationsMap.containsKey(movie.getId())) {
                List<Movie> similarList = recommendationsMap.get(movie.getId());
                if (similarList != null && !similarList.isEmpty()) {
                    displayItems.add(similarList);
                }
            }
        }
        notifyDataSetChanged();
    }

    public class MovieDiffCallback extends DiffUtil.Callback {
        private final List<Movie> oldList;
        private final List<Movie> newList;

        public MovieDiffCallback(List<Movie> oldList, List<Movie> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() { return oldList.size(); }

        @Override
        public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldPos, int newPos) {
            return oldList.get(oldPos).getId() == newList.get(newPos).getId();
        }

        @Override
        public boolean areContentsTheSame(int oldPos, int newPos) {
            return oldList.get(oldPos).equals(newList.get(newPos));
        }
    }

    public void setMovies(List<Movie> newMovies) {
        List<Movie> safeNewList = new ArrayList<>(newMovies);

        MovieDiffCallback diffCallback = new MovieDiffCallback(this.movies, safeNewList);
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(diffCallback);

        this.movies.clear();
        this.movies.addAll(safeNewList);

        if (!isRouletteMode) {
            updateDisplayItems();
        } else {
            diffResult.dispatchUpdatesTo(this);
        }
    }

    @Override
    public int getItemCount() {
        return isRouletteMode ? movies.size() : displayItems.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (isRouletteMode) return TYPE_MOVIE;

        if (displayItems.get(position) instanceof List) {
            return TYPE_SIMILAR_ROW;
        }
        return TYPE_MOVIE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_SIMILAR_ROW) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_similar_row, parent, false);
            return new SimilarRowViewHolder(view, scrollStates);
        }
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof SimilarRowViewHolder) {
            List<Movie> similar = (List<Movie>) displayItems.get(position);

            int parentMovieId = -1;
            if (position > 0 && displayItems.get(position - 1) instanceof Movie) {
                parentMovieId = ((Movie) displayItems.get(position - 1)).getId();
            }

            ((SimilarRowViewHolder) holder).bind(parentMovieId, similar, toggleListener);
        } else if (holder instanceof MovieViewHolder) {
            Movie movie = isRouletteMode ? movies.get(position) : (Movie) displayItems.get(position);
            ((MovieViewHolder) holder).bind(movie, toggleListener, deleteListener, isRouletteMode, isFavoriteScreen);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
        if (holder instanceof SimilarRowViewHolder) {
            ((SimilarRowViewHolder) holder).saveScrollState();
        }
    }

    public void setSimilarMoviesFor(int filmId, List<Movie> similar) {
        if (similar == null || similar.isEmpty()) {
            recommendationsMap.remove(filmId);
        } else {
            recommendationsMap.put(filmId, similar);
        }
        updateDisplayItems();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox checkBox;
        private final View deleteButton;
        private final TextView title;
        private final TextView info;
        private final TextView genres;
        private final ImageView poster;
        private final CheckBox likeCheckbox;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.movieCheckbox);
            deleteButton = itemView.findViewById(R.id.movieDelete);
            title = itemView.findViewById(R.id.movieTitle);
            info = itemView.findViewById(R.id.movieInfo);
            genres = itemView.findViewById(R.id.movieGenres);
            poster = itemView.findViewById(R.id.moviePoster);
            likeCheckbox = itemView.findViewById(R.id.likeCheckbox);
        }

        void bind(Movie movie, OnMovieToggleListener toggleListener, OnMovieDeleteListener deleteListener, boolean isRouletteMode, boolean isFavoriteScreen) {
            title.setText(movie.getName());
            info.setText(movie.getInfo());
            genres.setText(movie.getGenresString());

            Glide.with(itemView.getContext())
                    .load(movie.getPosterUrlPreview())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(poster);

            fun.qvxnt.cinemaroulette.viewmodel.MovieViewModel viewModel =
                    new androidx.lifecycle.ViewModelProvider((androidx.lifecycle.ViewModelStoreOwner) itemView.getContext())
                            .get(fun.qvxnt.cinemaroulette.viewmodel.MovieViewModel.class);

            java.util.List<Movie> likedList = viewModel.getLikedMovies().getValue();
            boolean isLiked = likedList != null && likedList.contains(movie);

            likeCheckbox.setOnCheckedChangeListener(null);
            likeCheckbox.setChecked(isLiked);

            likeCheckbox.setOnClickListener(v -> {
                boolean isChecked = likeCheckbox.isChecked();
                if (isChecked) {
                    viewModel.addToLiked(movie);
                } else {
                    viewModel.removeFromLiked(movie);
                }
            });

            if (isRouletteMode) {
                checkBox.setVisibility(View.GONE);
                deleteButton.setVisibility(View.VISIBLE);
                deleteButton.setOnClickListener(v -> {
                    if (deleteListener != null) deleteListener.onDelete(movie);
                });
            } else if (isFavoriteScreen) {
                checkBox.setVisibility(View.GONE);
                deleteButton.setVisibility(View.GONE);
            } else {
                checkBox.setVisibility(View.VISIBLE);
                deleteButton.setVisibility(View.GONE);

                checkBox.setOnCheckedChangeListener(null);

                java.util.List<Movie> rouletteList = viewModel.getRouletteMovies().getValue();

                boolean isSelectedInRoulette = rouletteList != null && rouletteList.contains(movie);

                checkBox.setChecked(isSelectedInRoulette);

                checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (toggleListener != null) {
                        toggleListener.onMovieToggle(movie, isChecked, isChecked);
                    }

                    if (isChecked) {
                        viewModel.loadSimilarFor(movie.getId());
                    }
                });
            }
        }
    }

    static class SimilarRowViewHolder extends RecyclerView.ViewHolder {
        private final RecyclerView innerRv;
        private int currentMovieId = -1;
        private final java.util.HashMap<Integer, android.os.Parcelable> scrollStatesRef;

        public SimilarRowViewHolder(@NonNull View itemView, java.util.HashMap<Integer, android.os.Parcelable> scrollStates) {
            super(itemView);
            this.scrollStatesRef = scrollStates;
            innerRv = itemView.findViewById(R.id.innerRecyclerView);
            innerRv.setLayoutManager(new LinearLayoutManager(itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
        }

        void bind(int parentMovieId, List<Movie> similarMovies, OnMovieToggleListener listener) {
            if (currentMovieId != -1 && innerRv.getLayoutManager() != null) {
                scrollStatesRef.put(currentMovieId, innerRv.getLayoutManager().onSaveInstanceState());
            }

            this.currentMovieId = parentMovieId;

            MiniSimilarAdapter miniAdapter = new MiniSimilarAdapter(similarMovies, listener);
            innerRv.setAdapter(miniAdapter);

            if (innerRv.getLayoutManager() != null) {
                if (scrollStatesRef.containsKey(parentMovieId)) {
                    innerRv.getLayoutManager().onRestoreInstanceState(scrollStatesRef.get(parentMovieId));
                } else {
                    innerRv.getLayoutManager().scrollToPosition(0);
                }
            }
        }

        public void saveScrollState() {
            if (currentMovieId != -1 && innerRv.getLayoutManager() != null) {
                scrollStatesRef.put(currentMovieId, innerRv.getLayoutManager().onSaveInstanceState());
            }
        }
    }
}