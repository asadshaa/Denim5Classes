package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.airbnb.lottie.LottieAnimationView;

/**
 * Reusable fragment for onboarding screens with Lottie animations
 * Displays an animated icon, title, and description
 */
public class OnboardingFragment extends Fragment {
    
    private static final String ARG_ANIMATION = "animation_file";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESCRIPTION = "description";
    
    private String animationFile;
    private String title;
    private String description;
    
    public OnboardingFragment() {
        // Required empty public constructor
    }
    
    /**
     * Create a new instance of OnboardingFragment with Lottie animation
     * @param animationFile Lottie animation filename (e.g., "Welcome.json")
     * @param title Title text
     * @param description Description text
     * @return New OnboardingFragment instance
     */
    public static OnboardingFragment newInstance(String animationFile, String title, String description) {
        OnboardingFragment fragment = new OnboardingFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ANIMATION, animationFile);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_DESCRIPTION, description);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            animationFile = getArguments().getString(ARG_ANIMATION);
            title = getArguments().getString(ARG_TITLE);
            description = getArguments().getString(ARG_DESCRIPTION);
        }
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_onboarding, container, false);
        
        // Find views
        LottieAnimationView animationView = view.findViewById(R.id.onboarding_animation);
        TextView titleView = view.findViewById(R.id.onboarding_title);
        TextView descriptionView = view.findViewById(R.id.onboarding_description);
        
        // Set Lottie animation from assets
        if (animationFile != null && !animationFile.isEmpty()) {
            animationView.setAnimation(animationFile);
            animationView.playAnimation();
        }
        
        // Set content
        titleView.setText(title);
        descriptionView.setText(description);
        
        return view;
    }
}
