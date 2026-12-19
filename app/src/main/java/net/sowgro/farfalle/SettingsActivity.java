package net.sowgro.farfalle;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.google.android.material.appbar.MaterialToolbar;

import net.sowgro.farfalle.databinding.DialogProfileBinding;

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
            DialogProfileBinding binding = DialogProfileBinding.inflate(getLayoutInflater());
            EditText input = binding.profileName;
            AlertDialog addDialog = new AlertDialog.Builder(requireContext())
                    .setTitle("Add profile")
                    .setView(binding.getRoot())
                    .setPositiveButton("Add", (dialog, which) -> {
                        String text = input.getText().toString().trim();
                        if (!text.isEmpty()) {
                            profiles.add(new Profile(text, text));
                            refreshProfiles();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .create();

            input.requestFocus();
            addDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            addDialog.show();
        }

        private void showEditDialog(Profile profile) {
            DialogProfileBinding binding = DialogProfileBinding.inflate(getLayoutInflater());
            EditText input = binding.profileName;
            input.setText(profile.getTitle());
            new AlertDialog.Builder(requireContext())
                    .setTitle("Edit profile")
                    .setView(binding.getRoot())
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
