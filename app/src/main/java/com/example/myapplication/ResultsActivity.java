package com.example.myapplication;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultsActivity extends AppCompatActivity {

    private String[] classLabels = {
        "1553-EL",
        "1830-BZ",
        "1976W-RS01",
        "P140406-BB",
        "PRT0235-AY"
    };

    private String[] fabricDescriptions = {
        "Medium weight denim with vintage wash",
        "Lightweight stretch denim, soft hand feel",
        "Raw selvedge denim, rigid construction",
        "Heavy weight indigo denim, classic blue",
        "Comfort stretch denim, athletic fit"
    };

    private String[] fabricCharacteristics = {
        "Weight: 12oz • Stretch: Minimal • Finish: Stonewashed",
        "Weight: 9oz • Stretch: High • Finish: Soft rinse",
        "Weight: 14oz • Stretch: None • Finish: Raw/unwashed",
        "Weight: 13oz • Stretch: Low • Finish: Dark indigo",
        "Weight: 10oz • Stretch: Medium • Finish: Clean wash"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        // Get data from intent
        Intent intent = getIntent();
        float[] probabilities = intent.getFloatArrayExtra("probabilities");
        long inferenceTime = intent.getLongExtra("inference_time", 0);
        String modelName = intent.getStringExtra("model_name");

        if (probabilities == null || probabilities.length != 5) {
            finish();
            return;
        }

        // Find top prediction
        int topIndex = 0;
        float topConfidence = probabilities[0];
        for (int i = 1; i < probabilities.length; i++) {
            if (probabilities[i] > topConfidence) {
                topConfidence = probabilities[i];
                topIndex = i;
            }
        }

        // UI elements
        TextView textPrimaryClass = findViewById(R.id.text_primary_class);
        TextView textFabricDescription = findViewById(R.id.text_fabric_description);
        TextView textFabricCharacteristics = findViewById(R.id.text_fabric_characteristics);
        
        // Confidence meter
        View confidenceMeter = findViewById(R.id.confidence_meter);
        ProgressBar progressCircle = confidenceMeter.findViewById(R.id.progress_circle);
        TextView textPercentage = confidenceMeter.findViewById(R.id.text_percentage);
        
        TextView textInferenceTime = findViewById(R.id.text_inference_time);
        TextView textModelName = findViewById(R.id.text_model_name);
        LinearLayout containerAllResults = findViewById(R.id.container_all_results);
        Button buttonBack = findViewById(R.id.button_back);
        Button buttonShare = findViewById(R.id.button_share);
        Button buttonAnalyzeAnother = findViewById(R.id.button_analyze_another);

       // Display top result
        textPrimaryClass.setText(classLabels[topIndex]);
        textFabricDescription.setText(fabricDescriptions[topIndex]);
        textFabricCharacteristics.setText(fabricCharacteristics[topIndex]);
        int topPercentage = (int) (topConfidence * 100);

        // Animate circular confidence meter
        animateCircularProgress(progressCircle, textPercentage, topPercentage);

        // Display all results
        addAllResults(containerAllResults, probabilities);

        // Display metadata
        textInferenceTime.setText(inferenceTime + " ms");
        textModelName.setText(modelName != null ? modelName : "Unknown");

        // Store final variables for lambda
        final int finalTopIndex = topIndex;
        final int finalTopPercentage = topPercentage;

        // Button actions
        buttonBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, R.anim.slide_down);
        });
        buttonAnalyzeAnother.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, R.anim.slide_down);
        });

        buttonShare.setOnClickListener(v -> {
            StringBuilder shareText = new StringBuilder();
            shareText.append("🏆 Fabric Classification Results\n\n");
            shareText.append("Top Match: ").append(classLabels[finalTopIndex]);
            shareText.append(" (").append(finalTopPercentage).append("%)\n\n");
            shareText.append("All Results:\n");

            for (int i = 0; i < probabilities.length; i++) {
                int percentage = (int) (probabilities[i] * 100);
                shareText.append((i + 1)).append(". ").append(classLabels[i]);
                shareText.append(": ").append(percentage).append("%\n");
            }

            shareText.append("\n⚡ Inference Time: ").append(inferenceTime).append(" ms\n");
            shareText.append("🤖 Model: ").append(modelName);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Fabric Classification Result");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
            startActivity(Intent.createChooser(shareIntent, "Share Result"));
        });
    }

    private void addAllResults(LinearLayout container, float[] probabilities) {
        LayoutInflater inflater = LayoutInflater.from(this);

        // Sort indices by probability
        Integer[] indices = new Integer[probabilities.length];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }
        java.util.Arrays.sort(indices, (a, b) -> Float.compare(probabilities[b], probabilities[a]));

        // Add each result with animated progress bar
        for (int rank = 0; rank < indices.length; rank++) {
            int index = indices[rank];
            int percentage = (int) (probabilities[index] * 100);

            // Create result item layout
            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 40);
            itemLayout.setLayoutParams(params);

            // Header with rank and name
            LinearLayout headerLayout = new LinearLayout(this);
            headerLayout.setOrientation(LinearLayout.HORIZONTAL);
            headerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            // Rank emoji
            TextView rankText = new TextView(this);
            String rankEmoji = getRankEmoji(rank);
            rankText.setText(rankEmoji + " ");
            rankText.setTextSize(18);
            headerLayout.addView(rankText);

            // Class name
            TextView nameText = new TextView(this);
            nameText.setText(classLabels[index]);
            nameText.setTextSize(16);
            nameText.setTextColor(0xFF1E293B);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
            );
            nameText.setLayoutParams(nameParams);
            headerLayout.addView(nameText);

            // Percentage
            TextView percentText = new TextView(this);
            percentText.setText(percentage + "%");
            percentText.setTextSize(16);
            percentText.setTextColor(getConfidenceColor(percentage));
            percentText.setTypeface(null, android.graphics.Typeface.BOLD);
            headerLayout.addView(percentText);

            itemLayout.addView(headerLayout);

            // Progress bar
            ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                24
            );
            progressParams.setMargins(0, 16, 0, 0);
            progressBar.setLayoutParams(progressParams);
            progressBar.setMax(100);
            progressBar.setProgress(0);
            progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(getConfidenceColor(percentage)));
            progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE2E8F0));

            itemLayout.addView(progressBar);
            container.addView(itemLayout);

            // Animate with delay based on rank
            new Handler().postDelayed(() -> animateProgressBar(progressBar, percentage), rank * 150L);
        }
    }

    private void animateProgressBar(ProgressBar progressBar, int targetProgress) {
        ObjectAnimator animator = ObjectAnimator.ofInt(progressBar, "progress", 0, targetProgress);
        animator.setDuration(1000);
        animator.setInterpolator(new android.view.animation.DecelerateInterpolator());
        animator.start();
    }

    private String getRankEmoji(int rank) {
        switch (rank) {
            case 0: return "🥇";
            case 1: return "🥈";
            case 2: return "🥉";
            case 3: return "4️⃣";
            case 4: return "5️⃣";
            default: return "•";
        }
    }

    private int getConfidenceColor(int percentage) {
        if (percentage >= 70) {
            return 0xFF10B981; // Green
        } else if (percentage >= 40) {
            return 0xFFFBBF24; // Yellow
        } else {
            return 0xFFF97316; // Orange
        }
    }
    
    private void animateCircularProgress(ProgressBar progressBar, TextView percentageText, int targetProgress) {
        ObjectAnimator progressAnimator = ObjectAnimator.ofInt(progressBar, "progress", 0, targetProgress);
        progressAnimator.setDuration(1500);
        progressAnimator.setStartDelay(300);
        
        progressAnimator.addUpdateListener(animation -> {
            int progress = (int) animation.getAnimatedValue();
            percentageText.setText(progress + "%");
            
            // Change color based on confidence level
            if (progress >= 80) {
                percentageText.setTextColor(0xFF10B981); // Green
            } else if (progress >= 60) {
                percentageText.setTextColor(0xFFFFA500); // Orange
            } else {
                percentageText.setTextColor(0xFFEF4444); // Red
            }
        });
        
        progressAnimator.start();
    }
}
