package fun.qvxnt.cinemaroulette.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import fun.qvxnt.cinemaroulette.R;
import fun.qvxnt.cinemaroulette.api.Movie;

class MiniSimilarAdapter extends RecyclerView.Adapter<MiniSimilarAdapter.MiniViewHolder> {
    private final List<Movie> list;
    private final MovieAdapter.OnMovieToggleListener listener;

    MiniSimilarAdapter(List<Movie> list, MovieAdapter.OnMovieToggleListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MiniViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_movie_mini, p, false);
        return new MiniViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MiniViewHolder h, int p) {
        Movie m = list.get(p);
        h.title.setText(m.getName());
        Glide.with(h.itemView.getContext()).load(m.getPosterUrlPreview()).into(h.poster);

        if (m.isSelectedForRoulette()) {
            h.poster.setAlpha(0.4f);
            h.itemView.setScaleX(0.95f);
            h.itemView.setScaleY(0.95f);
        } else {
            h.poster.setAlpha(1.0f);
            h.itemView.setScaleX(1.0f);
            h.itemView.setScaleY(1.0f);
        }

        h.itemView.setOnClickListener(v -> {
            boolean nextCheckedState = !m.isSelectedForRoulette();
            m.setSelectedForRoulette(nextCheckedState);

            notifyItemChanged(h.getAdapterPosition());

            if (listener != null) {
                listener.onMovieToggle(m, nextCheckedState, false);
            }
        });
    }

    @Override public int getItemCount() { return list.size(); }

    static class MiniViewHolder extends RecyclerView.ViewHolder {
        ImageView poster; TextView title;
        MiniViewHolder(View v) { super(v);
            poster = v.findViewById(R.id.miniPoster);
            title = v.findViewById(R.id.miniTitle);
        }
    }
}
