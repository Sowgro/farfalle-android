package net.sowgro.farfalle;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.top_app_bar);
        toolbar.setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, new SettingsFragment())
                    .commit();
        }
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {

        private static final String PROFILES_KEY = "profiles";
        private PreferenceCategory profilesCategory;
        private SharedPreferences prefs;
        private Preference newProfile;
        private List<Profile> profiles;
        private Context context;

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            context = requireContext();
            setPreferencesFromResource(R.xml.preferences, rootKey);
            prefs = PreferenceManager.getDefaultSharedPreferences(context);
            profiles = Util.ProfileParser.parse(prefs.getString("profiles", null));

            profilesCategory = findPreference("profiles_category");

            newProfile = findPreference("new_profile");
            newProfile.setOrder(10000);
            newProfile.setOnPreferenceClickListener(e -> {
                showAddDialog();
                return true;
            });

            refreshProfiles();
        }

        void refreshProfiles() {
            prefs.edit().putString("profiles", Util.ProfileParser.serialize(profiles)).commit();
            profilesCategory.removeAll();
            for (Profile profile : profiles) {
                Preference p = new Preference(getContext());
                p.setTitle(profile.getTitle());
                p.setOnPreferenceClickListener(e -> {
                    showEditDialog(profile);
                    return true;
                });
                profilesCategory.addPreference(p);
            }
            profilesCategory.addPreference(newProfile);
        }

        private void showAddDialog() {
            EditText input = new EditText(requireContext());
            new AlertDialog.Builder(requireContext())
                    .setTitle("Add profile")
                    .setView(input)
                    .setPositiveButton("Add", (dialog, which) -> {
                        String text = input.getText().toString().trim();
                        if (!text.isEmpty()) {
                            profiles.add(new Profile(text, text));
                            refreshProfiles();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }

        private void showEditDialog(Profile profile) {
            EditText input = new EditText(requireContext());
            input.setText(profile.getTitle());
            new AlertDialog.Builder(requireContext())
                    .setTitle("Edit profile")
                    .setView(input)
                    .setPositiveButton("Save", (dialog, which) -> {
                        String text = input.getText().toString().trim();
                        if (!text.isEmpty()) {
                            profile.setTitle(text);
                            refreshProfiles();
                        }
                    })
                    .setNeutralButton("Remove", (a, b) -> {
                        profiles.remove(profile);
                        refreshProfiles();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }
}
