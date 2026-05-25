package fun.qvxnt.cinemaroulette.ui.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.RangeSlider;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import fun.qvxnt.cinemaroulette.R;
import fun.qvxnt.cinemaroulette.someRandomShit.CountryData;
import fun.qvxnt.cinemaroulette.someRandomShit.GenresData;
import fun.qvxnt.cinemaroulette.viewmodel.MovieViewModel;

public class FilterBottomSheet extends BottomSheetDialogFragment {
    public interface FilterListener {
        void onFiltersApplied(String order, Integer genre, Integer country, int minYear, int maxYear, float minRating, float maxRating);
        void onFiltersReset();
    }

    private FilterListener listener;
    private MovieViewModel viewModel;
    public static final Integer MINYEAR = 1950;
    public static final Integer MAXYEAR = LocalDate.now().getYear();

    public void setFilterListener(FilterListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.filter_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MovieViewModel.class);

        LayoutInflater inflater = LayoutInflater.from(getContext());
        ChipGroup sortGroup = view.findViewById(R.id.sortGroup);
        ChipGroup genreGroup = view.findViewById(R.id.genreGroup);
        AutoCompleteTextView autoCompleteTextView = view.findViewById(R.id.countryAutocomplete);
        Button applyButton = view.findViewById(R.id.applyButton);
        Button resetButton = view.findViewById(R.id.resetButton);
        RangeSlider ratingSlider = view.findViewById(R.id.ratingSlider);
        RangeSlider yearSlider = view.findViewById(R.id.yearSlider);

        // логика

        List<String> genres = new ArrayList<>(GenresData.GENRES.keySet());
        List<String> countries = new ArrayList<>(CountryData.COUNTRIES.keySet());
        Collections.sort(genres);
        Collections.sort(countries);
        Map<Integer, String> orderMap = Map.of(
                R.id.sortRating, "RATING",
                R.id.sortVotes, "NUM_VOTE",
                R.id.sortYear, "YEAR",
                -1, "null"
        );

        for (String genre : genres) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_choice, genreGroup, false);
            chip.setText(genre);
            chip.setId(GenresData.GENRES.get(genre));
            genreGroup.addView(chip);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), R.layout.list_item, countries);
        autoCompleteTextView.setAdapter(adapter);

        // отрисовка чё выбрано
        String currentOrder = viewModel.getCurrentOrder();
        if (currentOrder != null) {
            switch (currentOrder) {
                case "RATING":
                    sortGroup.check(R.id.sortRating);
                    break;
                case "NUM_VOTE":
                    sortGroup.check(R.id.sortVotes);
                    break;
                case "YEAR":
                    sortGroup.check(R.id.sortYear);
                    break;
            }
        }

        if (viewModel.getCurrentGenre() != null) {
            genreGroup.check(viewModel.getCurrentGenre());
        }

        if (viewModel.getCurrentCountry() != null) {
            autoCompleteTextView.setText(CountryData.COUNTRIES_REVERSED.get(viewModel.getCurrentCountry()));
        }

        float currentMinRating = viewModel.getCurrentMinRating() != null ? viewModel.getCurrentMinRating() : 1.0f;
        float currentMaxRating = viewModel.getCurrentMaxRating() != null ? viewModel.getCurrentMaxRating() : 10.0f;
        ratingSlider.setValues(currentMinRating, currentMaxRating);

        yearSlider.setValueTo(MAXYEAR.floatValue());
        float currentMinYear = viewModel.getCurrentMinYear() != null ? viewModel.getCurrentMinYear().floatValue() : MINYEAR.floatValue();
        float currentMaxYear = viewModel.getCurrentMaxYear() != null ? viewModel.getCurrentMaxYear().floatValue() : MAXYEAR.floatValue();
        yearSlider.setValues(currentMinYear, currentMaxYear);

        // СБРОСИТЬ
        resetButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFiltersReset();
            }
            dismiss();
        });

        // ПРИМЕНИТЬ
        applyButton.setOnClickListener(v -> {
            if (listener != null) {
                String order = orderMap.get(sortGroup.getCheckedChipId());
                Integer selectedGenre = genreGroup.getCheckedChipId();
                Integer selectedCountry = CountryData.COUNTRIES.get(autoCompleteTextView.getText().toString());
                List<Float> ratingRange = ratingSlider.getValues();
                float minRating = ratingRange.get(0);
                float maxRating = ratingRange.get(1);
                List<Float> yearRange = yearSlider.getValues();
                int minYear = yearRange.get(0).intValue();
                int maxYear = yearRange.get(1).intValue();
                Log.d("ZOV", sortGroup.getCheckedChipId() + "   " + R.id.sortRating + " " + R.id.sortYear + " " + R.id.sortVotes + " " + order);
                listener.onFiltersApplied(order, selectedGenre, selectedCountry, minYear, maxYear, minRating, maxRating);
            }
            dismiss();
        });

    }
}
