package fun.qvxnt.cinemaroulette.viewmodel;

import android.content.Context;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import fun.qvxnt.cinemaroulette.api.MovieRepository;

public class MovieViewModelFactory implements ViewModelProvider.Factory {
    private final MovieRepository repository;
    private final Context appContext;

    public MovieViewModelFactory(MovieRepository repository, Context context) {
        this.repository = repository;
        this.appContext = context;
    }

    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(MovieViewModel.class)) {
            return (T) new MovieViewModel(repository, appContext);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
