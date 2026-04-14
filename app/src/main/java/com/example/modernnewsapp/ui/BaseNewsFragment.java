package com.example.modernnewsapp.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.modernnewsapp.R;
import com.example.modernnewsapp.util.ThemeHelper;

// This is our new "Base" fragment. It's a Fragment itself!
public abstract class BaseNewsFragment extends Fragment {

    // This is a "contract" forcing child fragments to have a refresh method
    public abstract void refreshList();

    // We tell the fragment that it has a menu
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    // This method creates the menu and is now shared
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.main_menu, menu);

        // --- THIS IS THE NEW LOGIC TO SET THE ICON ---
        // Find the theme button
        MenuItem themeItem = menu.findItem(R.id.action_theme);
        if (themeItem != null) {
            // Check the current theme and set the correct icon
            if (ThemeHelper.isDarkMode(requireContext())) {
                themeItem.setIcon(R.drawable.ic_light_mode); // In Dark Mode, show the Sun
            } else {
                themeItem.setIcon(R.drawable.ic_dark_mode); // In Light Mode, show the Moon
            }
        }
        // -------------------------------------------
    }

    // This method handles all menu clicks and is now shared
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        // Handle the Refresh button
        if (item.getItemId() == R.id.action_refresh) {
            Toast.makeText(requireContext(), "Refreshing...", Toast.LENGTH_SHORT).show();
            refreshList(); // Call the child's specific refresh method
            return true;
        }

        // --- THIS IS THE NEW CLICK HANDLER ---
        // Handle the Theme button
        if (item.getItemId() == R.id.action_theme) {
            ThemeHelper.toggleTheme(requireContext());
            // This will trigger MainActivity to recreate and apply the new theme
            return true;
        }
        // -----------------------------------

        return super.onOptionsItemSelected(item);
    }
}