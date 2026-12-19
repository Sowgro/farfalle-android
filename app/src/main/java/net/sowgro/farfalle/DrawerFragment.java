package net.sowgro.farfalle;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The layout for the drawer containing toolbar and tab selector
 */
public class DrawerFragment extends Fragment {

    private final FarfContext tabs;

    public DrawerFragment(FarfContext tabs) {
        this.tabs = tabs;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_drawer, container, false);

        // bind actions
        Button back = v.findViewById(R.id.back);
        back.setOnClickListener((a) -> tabs.getSelectedTab().webView.goBack());

        Button forward = v.findViewById(R.id.forward);
        forward.setOnClickListener(b -> tabs.getSelectedTab().webView.goForward());

        Button reload = v.findViewById(R.id.reload);
        reload.setOnClickListener(b -> tabs.getSelectedTab().webView.reload());

        Button search = v.findViewById(R.id.search);
        search.setOnClickListener(a -> {
            var urlBar = tabs.getSelectedTab().urlBar;
            urlBar.requestFocus();
            InputMethodManager imm = (InputMethodManager) container.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(urlBar, InputMethodManager.SHOW_IMPLICIT);
        });

        Button showTabs = v.findViewById(R.id.show_tabs);
        showTabs.setOnClickListener(a -> tabs.setDrawerState(BottomSheetBehavior.STATE_EXPANDED));

        Button menuButton = v.findViewById(R.id.menu);
        menuButton.setOnClickListener(a -> {
            showContextMenu(menuButton);
        });

        RecyclerView recyclerView = v.findViewById(R.id.tabs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerView.setAdapter(new ConcatAdapter(new SelectorAdapter(tabs), new FooterAdapter(this.getContext(), tabs)));
        tabs.setOnScrollToIndexListener((value) ->
                ((LinearLayoutManager) recyclerView.getLayoutManager())
                .scrollToPositionWithOffset(value, 5)
        );

        return v;
    }

    private void showContextMenu(View menuButton) {
        var popup = new PopupMenu(requireContext(), menuButton);
        var menu = popup.getMenu();
        popup.inflate(R.menu.menu_main);

        MenuItem settings = menu.findItem(R.id.settings);
        settings.setOnMenuItemClickListener((a) -> {
            startActivity(new Intent(this.getActivity(), SettingsActivity.class));
            return true;
        });

        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(requireContext());
        List<Profile> profiles = Util.ProfileParser.parse(pref.getString("profiles", null));

        SubMenu profilesMenu = menu.findItem(R.id.profiles).getSubMenu();
        for (int i = 0; i < profiles.size(); i++) {
            var profile = profiles.get(i);
            var item = profilesMenu.add(1, i, Menu.NONE, profile.getTitle());
            if (Objects.equals(profile.getId(), tabs.getProfileId())) {
                item.setChecked(true);
            }
            item.setOnMenuItemClickListener((a) -> {
                startActivity(new Intent(this.getActivity(), MainActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                        .putExtra("profile", profile.getId()));
                return true;
            });
        }
        profilesMenu.setGroupCheckable(1, true, true);
        popup.show();
    }
}
