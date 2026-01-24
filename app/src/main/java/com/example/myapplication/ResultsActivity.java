package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        // Get data from intent
        Intent intent = getIntent();
        String primaryClass = intent.getStringExtra("primary_class");
        float primaryConfidence = intent.getFloatExtra("primary_confidence", 0f);
        String[] alternatives = intent.getStringArrayExtra("alternatives");
        long inferenceTime = intent.getLongExtra("inference_time", 0);
        String modelName = intent.getStringExtra("model_name");

        // UI elements
        TextView textPrimaryClass = findViewById(R.id.text_primary_class);
        TextView textPrimaryConfidence = findViewById(R.id.text_primary_confidence);
        TextView textAlternatives = findViewById(R.id.text_alternatives);
        TextView textInferenceTime = findViewById(R.id.text_inference_time);
        TextView textModelName = findViewById(R.id.text_model_name);
        Button buttonBack = findViewById(R.id.button_back);
        Button buttonShare = findViewById(R.id.button_share);
        Button buttonAnalyzeAnother = findViewById(R.id.button_analyze_another);

        // Display results
        textPrimaryClass.setText(primaryClass);
        textPrimaryConfidence.setText(String.format("%.1f%%", primaryConfidence));
        
        if (alternatives != null && alternatives.length > 0) {
            textAlternatives.setText(String.join("\n", alternatives));
        } else {
            textAlternatives.setText("No alternatives");
        }
        
        textInferenceTime.setText(inferenceTime + " ms");
        textModelName.setText(modelName != null ? modelName : "Unknown");

        // Button actions
        buttonBack.setOnClickListener(v -> finish());
        
        buttonAnalyzeAnother.setOnClickListener(v -> finish());
        
        buttonShare.setOnClickListener(v -> {
            String shareText = "Fabric Classification Result\n\n" +
                    "Primary: " + primaryClass + " (" + String.format("%.1f%%", primaryConfidence) + ")\n" +
                    "Inference Time: " + inferenceTime + " ms\n" +
                    "Model: " + modelName;
            
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Fabric Classification Result");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share Result"));
        });
    }
}
