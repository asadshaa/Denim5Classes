package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Settings Fragment - App settings and preferences
 */
public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // For now, create a simple TextView
        TextView textView = new TextView(getContext());
        textView.setText("⚙️ Settings\n\n" +
                "App preferences and configuration.\n\n" +
                "Coming soon!");
        textView.setTextSize(18);
        textView.setPadding(48, 48, 48, 48);
        textView.setGravity(android.view.Gravity.CENTER);
        
        return textView;
    }
}
