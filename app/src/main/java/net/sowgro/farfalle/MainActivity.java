package net.sowgro.farfalle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentContainerView;
import androidx.preference.PreferenceManager;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.util.Set;

/**
 * The main activity which holds a viewpager2 for the tabs and the bottom drawer
 */
public class MainActivity extends AppCompatActivity {

    private FarfContext tabs;
    private Insets systemBars;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        String profileId = null;
        if (getIntent().getExtras() != null) {
            profileId = getIntent().getExtras().getString("profile");
        }
        this.tabs = new FarfContext(profileId);


        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.top), (v, insets) -> {
            systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(this.getApplicationContext());
        tabs.addTab(new TabFragment(this, tabs, pref.getString("homepage_url", null)));

        // bind actions
        ViewPager2 viewPager2 = findViewById(R.id.top);
        viewPager2.setAdapter(new ContentAdapter(this, tabs));
        viewPager2.setUserInputEnabled(false);
        Util.connect(tabs.selectedIndexProperty(), viewPager2::setCurrentItem);
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int curPos) {
                tabs.setSelectedIndex(curPos);
            }
        });

        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .add(R.id.bottom, new DrawerFragment(tabs))
                .commit();
        FragmentContainerView fragmentView = findViewById(R.id.bottom);

        BottomSheetBehavior<FragmentContainerView> bottomSheetBehavior = BottomSheetBehavior.from(fragmentView);
        bottomSheetBehavior.setPeekHeight(fragmentView.getHeight() + 10);
        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            int prevState = BottomSheetBehavior.STATE_COLLAPSED;
            @Override
            public void onStateChanged(@NonNull View view, int state) {
                if ((state == BottomSheetBehavior.STATE_DRAGGING && prevState == BottomSheetBehavior.STATE_COLLAPSED)) {
                    tabs.getSelectedTab().updatePreview();
                }
                prevState = state;
            }

            @Override
            public void onSlide(@NonNull View view, float v) {
                viewPager2.setTranslationY(-(view.getHeight() - (bottomSheetBehavior.getPeekHeight() + systemBars.bottom)) * v/2);
            }
        });
        tabs.setDrawerStateSetter(bottomSheetBehavior::setState);


    }
}