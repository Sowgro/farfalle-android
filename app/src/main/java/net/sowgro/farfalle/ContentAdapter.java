package net.sowgro.farfalle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ContentAdapter extends FragmentStateAdapter {
    private final FarfContext tabs;

    public ContentAdapter(@NonNull FragmentActivity fragmentActivity, FarfContext tabs) {
        super(fragmentActivity);
        this.tabs = tabs;
        Util.connectList(tabs.tabListProperty(), this);
    }

    @Override
    public int getItemCount() {
        return tabs.size();
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return tabs.getTab(position);
    }
}
