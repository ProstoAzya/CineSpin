package fun.qvxnt.cinemaroulette.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import fun.qvxnt.cinemaroulette.R;
import fun.qvxnt.cinemaroulette.ui.fragments.LikedMoviesFragment;
import fun.qvxnt.cinemaroulette.ui.fragments.MoviesListFragment;
import fun.qvxnt.cinemaroulette.ui.fragments.RouletteFragment;
import fun.qvxnt.cinemaroulette.ui.fragments.RouletteListFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);

        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        bottomNav.setSelectedItemId(R.id.rouletteFragment);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new RouletteFragment())
                    .commit();
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.rouletteFragment) {
                selectedFragment = new RouletteFragment();
            } else if (item.getItemId() == R.id.moviesListFragment) {
                selectedFragment = new MoviesListFragment();
            } else if (item.getItemId() == R.id.rouletteListFragment) {
                selectedFragment = new RouletteListFragment();
            } else if (item.getItemId() == R.id.likedMoviesFragment) {
                selectedFragment = new LikedMoviesFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, selectedFragment)
                        .commit();
            }

            return true;
        });
    }
}