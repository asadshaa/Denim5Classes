package com.example.myapplication;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.airbnb.lottie.LottieAnimationView;

/**
 * Reusable loading overlay widget that blocks user interaction and shows progress
 * Uses Lottie animation for smooth, engaging visual feedback
 */
public class LoadingOverlay extends FrameLayout {
    
    private LottieAnimationView loadingAnimation;
    private ProgressBar progressBar;
    private TextView loadingMessage;
    private View overlayContent;
    
    public LoadingOverlay(@NonNull Context context) {
        super(context);
        init(context);
    }
    
    public LoadingOverlay(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }
    
    public LoadingOverlay(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }
    
    private void init(Context context) {
        // Inflate the layout
        overlayContent = LayoutInflater.from(context).inflate(R.layout.view_loading_overlay, this, true);
        
        // Find views
        loadingAnimation = findViewById(R.id.loading_animation);
        progressBar = findViewById(R.id.loading_progress_bar);
        loadingMessage = findViewById(R.id.loading_message);
        
        // Initially hidden
        setVisibility(GONE);
    }
    
    /**
     * Show loading overlay with default message
     */
    public void show() {
        show(getContext().getString(R.string.loading_default));
    }
    
    /**
     * Show loading overlay with custom message
     * @param message Message to display
     */
    public void show(String message) {
        loadingMessage.setText(message);
        loadingAnimation.setVisibility(VISIBLE);
        progressBar.setVisibility(GONE);
        setVisibility(VISIBLE);
        
        // Fade in animation
        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), android.R.anim.fade_in);
        startAnimation(fadeIn);
    }
    
    /**
     * Show loading overlay with progress percentage
     * @param message Message to display
     * @param progress Progress percentage (0-100)
     */
    public void showWithProgress(String message, int progress) {
        loadingMessage.setText(message);
        loadingAnimation.setVisibility(GONE);
        progressBar.setVisibility(VISIBLE);
        progressBar.setMax(100);
        progressBar.setProgress(progress);
        setVisibility(VISIBLE);
        
        // Fade in animation if not already visible
        if (getVisibility() != VISIBLE) {
            Animation fadeIn = AnimationUtils.loadAnimation(getContext(), android.R.anim.fade_in);
            startAnimation(fadeIn);
        }
    }
    
    /**
     * Update progress percentage
     * @param progress Progress percentage (0-100)
     */
    public void updateProgress(int progress) {
        if (progressBar.getVisibility() == VISIBLE) {
            progressBar.setProgress(progress);
        }
    }
    
    /**
     * Update loading message
     * @param message New message to display
     */
    public void updateMessage(String message) {
        loadingMessage.setText(message);
    }
    
    /**
     * Hide the loading overlay
     */
    public void hide() {
        // Fade out animation
        Animation fadeOut = AnimationUtils.loadAnimation(getContext(), android.R.anim.fade_out);
        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}
            
            @Override
            public void onAnimationEnd(Animation animation) {
                setVisibility(GONE);
            }
            
            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
        startAnimation(fadeOut);
    }
    
    /**
     * Check if loading overlay is currently visible
     * @return true if visible, false otherwise
     */
    public boolean isShowing() {
        return getVisibility() == VISIBLE;
    }
}
