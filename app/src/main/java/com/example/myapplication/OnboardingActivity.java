package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;

/**
 * Onboarding activity with 4 swipeable screens
 * Shows on first app launch, then navigates to LoginActivity
 */
public class OnboardingActivity extends AppCompatActivity {
    
    private static final String PREFS_NAME = "OnboardingPrefs";
    private static final String KEY_FIRST_RUN = "isFirstRun";
    
    private ViewPager2 viewPager;
    private LinearLayout pageIndicatorContainer;
    private Button btnSkip;
    private Button btnAction;
    
    private OnboardingAdapter adapter;
    private List<Fragment> onboardingFragments;
    private View[] pageIndicators;
    private int currentPage = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);
        
        // Initialize views
        viewPager = findViewById(R.id.viewpager_onboarding);
        pageIndicatorContainer = findViewById(R.id.page_indicator_container);
        btnSkip = findViewById(R.id.button_skip);
        btnAction = findViewById(R.id.btn_action);
        
        // Create onboarding fragments
        setupOnboardingFragments();
        
        // Setup ViewPager2
        adapter = new OnboardingAdapter(this, onboardingFragments);
        viewPager.setAdapter(adapter);
        
        // Setup page indicators
        setupPageIndicators();
        
        // Setup button listeners
        setupButtons();
        
        // Setup ViewPager page change listener
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPage = position;
                updatePageIndicators(position);
                updateActionButton(position);
            }
        });
    }
    
    private void setupOnboardingFragments() {
        onboardingFragments = new ArrayList<>();
        
        // Screen 1: Welcome - Using Welcome.json Lottie animation
        onboardingFragments.add(OnboardingFragment.newInstance(
            "Welcome.json",
            getString(R.string.onboarding_welcome_title),
            getString(R.string.onboarding_welcome_description)
        ));
        
        // Screen 2: Getting Started - Using search.json Lottie animation
        onboardingFragments.add(OnboardingFragment.newInstance(
            "search.json",
            getString(R.string.onboarding_getting_started_title),
            getString(R.string.onboarding_getting_started_description)
        ));
        
        // Screen 3: About - Using search.json Lottie animation (can reuse)
        onboardingFragments.add(OnboardingFragment.newInstance(
            "search.json",
            getString(R.string.onboarding_about_title),
            getString(R.string.onboarding_about_description)
        ));
        
        // Screen 4: Ready - Using Rocket Launch.json Lottie animation
        onboardingFragments.add(OnboardingFragment.newInstance(
            "Rocket Launch.json",
            getString(R.string.onboarding_ready_title),
            getString(R.string.onboarding_ready_description)
        ));
    }
    
    private void setupPageIndicators() {
        pageIndicators = new View[onboardingFragments.size()];
        int dotSize = getResources().getDimensionPixelSize(R.dimen.page_indicator_dot_size);
        int dotSpacing = getResources().getDimensionPixelSize(R.dimen.page_indicator_dot_spacing);
        
        for (int i = 0; i < pageIndicators.length; i++) {
            pageIndicators[i] = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dotSize, dotSize);
            
            // Add spacing between dots
            if (i > 0) {
                params.setMarginStart(dotSpacing);
            }
            
            pageIndicators[i].setLayoutParams(params);
            pageIndicators[i].setBackgroundResource(R.drawable.bg_page_indicator_inactive);
            pageIndicatorContainer.addView(pageIndicators[i]);
        }
        
        // Set first indicator as active
        if (pageIndicators.length > 0) {
            pageIndicators[0].setBackgroundResource(R.drawable.bg_page_indicator_active);
        }
    }
    
    private void updatePageIndicators(int position) {
        for (int i = 0; i < pageIndicators.length; i++) {
            if (i == position) {
                pageIndicators[i].setBackgroundResource(R.drawable.bg_page_indicator_active);
            } else {
                pageIndicators[i].setBackgroundResource(R.drawable.bg_page_indicator_inactive);
            }
        }
    }
    
    private void updateActionButton(int position) {
        if (position == onboardingFragments.size() - 1) {
            // Last page: show "Get Started"
            btnAction.setText(R.string.onboarding_get_started);
        } else {
            // Other pages: show "Next"
            btnAction.setText(R.string.onboarding_next);
        }
    }
    
    private void setupButtons() {
        // Skip button
        btnSkip.setOnClickListener(v -> finishOnboarding());
        
        // Action button (Next/Get Started)
        btnAction.setOnClickListener(v -> {
            if (currentPage == onboardingFragments.size() - 1) {
                // Last page: finish onboarding
                finishOnboarding();
            } else {
                // Move to next page
                viewPager.setCurrentItem(currentPage + 1, true);
            }
        });
    }
    
    private void finishOnboarding() {
        // Mark onboarding as complete
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_FIRST_RUN, false).apply();
        
        // Navigate to LoginActivity
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
    
    /**
     * Check if this is the first run
     * @return true if first run, false otherwise
     */
    public static boolean isFirstRun(AppCompatActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_FIRST_RUN, true);
    }
}
