package com.example.myapplication;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentFirstBinding;

/**
 * FirstFragment - Main classification screen
 */
public class FirstFragment extends Fragment {

    private static final String TAG = "FirstFragment";
    private static final String PREFS_NAME = "DenimClassifierPrefs";
    private static final String PREF_LAST_MODEL = "last_model";

    private FragmentFirstBinding binding;
    private TensorFlowLiteHelper tfliteHelper;
    private Bitmap selectedImageBitmap;

    // UI Elements
    private Spinner spinnerModelSelection;
    private Button buttonLoadModel;
    private Button buttonSelectImage;
    private Button buttonCamera;
    private Button buttonClassifyImage;
    private Button buttonShare;
    private ImageView imageViewSelected;
    private TextView textViewResults;
    private ProgressBar progressBar;
    private TextView textStatus;
    private TextView textModelStatus;
    private TextView textStatusIcon;
    private LinearLayout placeholderLayout;
    private View statusContainer;  // Changed from LinearLayout to View since it's a CardView
    private View loadingOverlay;

    private String[] modelOptions = {
        "best_model.tflite",
        "best_model_quant.tflite"
    };

    private String[] classLabels = {
        "1553-EL",
        "1830-BZ",
        "1976W-RS01",
        "P140406-BB",
        "PRT0235-AY"
    };

    // Activity Result Launchers
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize camera launcher
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        selectedImageBitmap = (Bitmap) extras.get("data");
                        displayImage(selectedImageBitmap);
                    }
                }
            }
        );

        // Initialize gallery launcher
        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    try {
                        selectedImageBitmap = MediaStore.Images.Media.getBitmap(
                            requireActivity().getContentResolver(),
                            imageUri
                        );
                        displayImage(selectedImageBitmap);
                    } catch (Exception e) {
                        Log.e(TAG, "Error loading image from gallery", e);
                        Toast.makeText(requireContext(), "Error loading image", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );

        // Initialize camera permission launcher
        cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            }
        );
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeUI(view);
        autoLoadLastModel();
    }

    private void initializeUI(View view) {
        // Get references to UI elements
        spinnerModelSelection = view.findViewById(R.id.spinner_model_selection);
        buttonLoadModel = view.findViewById(R.id.button_load_model);
        buttonSelectImage = view.findViewById(R.id.button_select_image);
        buttonCamera = view.findViewById(R.id.button_camera);
        buttonClassifyImage = view.findViewById(R.id.button_classify_image);
        buttonShare = view.findViewById(R.id.button_share);
        imageViewSelected = view.findViewById(R.id.image_view_selected);
        textViewResults = view.findViewById(R.id.textview_results);
        progressBar = view.findViewById(R.id.progress_bar);
        textStatus = view.findViewById(R.id.text_status);
        textModelStatus = view.findViewById(R.id.text_model_status);
        textStatusIcon = view.findViewById(R.id.text_status_icon);
        placeholderLayout = view.findViewById(R.id.placeholder_layout);
        statusContainer = view.findViewById(R.id.status_container);
        loadingOverlay = view.findViewById(R.id.loading_overlay);

        // Set up spinner with model options
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            getContext(),
            android.R.layout.simple_spinner_item,
            modelOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModelSelection.setAdapter(adapter);

        // Set up button listeners with null checks and haptic feedback
        if (buttonLoadModel != null) buttonLoadModel.setOnClickListener(v -> {
            performHapticFeedback(v);
            loadModel();
        });
        
        if (buttonSelectImage != null) buttonSelectImage.setOnClickListener(v -> {
            performHapticFeedback(v);
            selectImage();
        });
        
        if (buttonCamera != null) buttonCamera.setOnClickListener(v -> {
            performHapticFeedback(v);
            checkCameraPermissionAndOpen();
        });
        
        if (buttonClassifyImage != null) {
            buttonClassifyImage.setEnabled(false); // Initially disabled
            buttonClassifyImage.setAlpha(0.5f); // Visual feedback
            buttonClassifyImage.setOnClickListener(v -> {
                performHapticFeedback(v);
                classifyImage();
            });
        }
        
        if (buttonShare != null) buttonShare.setOnClickListener(v -> {
            performHapticFeedback(v);
            shareResults();
        });
    }

    private void performHapticFeedback(View view) {
        view.performHapticFeedback(
            android.view.HapticFeedbackConstants.VIRTUAL_KEY,
            android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        );
    }

    private void enableAnalyzeButton() {
        if (buttonClassifyImage != null) {
            buttonClassifyImage.setEnabled(true);
            buttonClassifyImage.setAlpha(1.0f);
        }
    }

    private void disableAnalyzeButton() {
        if (buttonClassifyImage != null) {
            buttonClassifyImage.setEnabled(false);
            buttonClassifyImage.setAlpha(0.5f);
        }
    }

    private void autoLoadLastModel() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String lastModel = prefs.getString(PREF_LAST_MODEL, null);

        if (lastModel != null) {
            Log.d(TAG, "Auto-loading last used model: " + lastModel);

            // Set spinner to last model
            for (int i = 0; i < modelOptions.length; i++) {
                if (modelOptions[i].equals(lastModel)) {
                    spinnerModelSelection.setSelection(i);
                    break;
                }
            }

            // Load the model
            loadModelWithName(lastModel);
        }
    }

    private void loadModel() {
        String selectedModel = spinnerModelSelection.getSelectedItem().toString();
        loadModelWithName(selectedModel);
    }

    private void loadModelWithName(String modelName) {
        try {
            Log.d(TAG, "Loading model: " + modelName);

            // Show loading
            showLoading("Loading model...");
            buttonLoadModel.setEnabled(false);

            // Close existing model if any
            if (tfliteHelper != null) {
                tfliteHelper.close();
            }

            // Create new helper and load model
            tfliteHelper = new TensorFlowLiteHelper(
                requireContext(),
                modelName,
                false,  // useGPU = false
                224,    // inputSize
                5       // outputClasses
            );

            // Save as last used model
            SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(PREF_LAST_MODEL, modelName).apply();
            Log.d(TAG, "Saved last model: " + modelName);

            hideLoading();
            buttonLoadModel.setEnabled(true);
            
            // Show status message
            if (textModelStatus != null) {
                textModelStatus.setText("Auto-loading last provided: " + modelName);
                textModelStatus.setVisibility(View.VISIBLE);
            }
            
            Toast.makeText(requireContext(),
                "Model loaded: " + modelName,
                Toast.LENGTH_SHORT).show();

            Log.d(TAG, "Successfully loaded model: " + modelName);

        } catch (Exception e) {
            Log.e(TAG, "Error loading model", e);
            hideLoading();
            buttonLoadModel.setEnabled(true);
            Toast.makeText(requireContext(),
                "Error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            cameraLauncher.launch(cameraIntent);
        } else {
            Toast.makeText(requireContext(), "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void selectImage() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(galleryIntent);
    }

    private void displayImage(Bitmap bitmap) {
        if (bitmap != null) {
            imageViewSelected.setImageBitmap(bitmap);
            imageViewSelected.setVisibility(View.VISIBLE);
            placeholderLayout.setVisibility(View.GONE);
            
            // Enable analyze button
            enableAnalyzeButton();
            
            // Show status message
            if (statusContainer != null && textStatus != null && textStatusIcon != null) {
                textStatus.setText("Image loaded successfully");
                textStatusIcon.setText("✓");
                textStatusIcon.setTextColor(0xFF27AE60); // Green
                statusContainer.setVisibility(View.VISIBLE);
            }
            
            Log.d(TAG, "Image displayed successfully");
        }
    }

    private void classifyImage() {
        try {
            if (selectedImageBitmap == null) {
                Toast.makeText(requireContext(), "Please select an image first", Toast.LENGTH_SHORT).show();
                return;
            }

            if (tfliteHelper == null) {
                Toast.makeText(requireContext(), "Please load a model first", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show processing status
            showLoading("Analyzing...");
            buttonClassifyImage.setEnabled(false);

            // Record start time
            long startTime = System.currentTimeMillis();

            // Preprocess image
            float[][][] inputArray = TensorFlowLiteHelper.preprocessImage(selectedImageBitmap, 224);

            // Run inference
            float[] results = tfliteHelper.runInferenceOnImage(inputArray);

            // Calculate inference time
            long inferenceTime = System.currentTimeMillis() - startTime;

            if (results != null) {
                // Hide processing status
                hideLoading();
                buttonClassifyImage.setEnabled(true);

                // Get model name
                String modelName = spinnerModelSelection.getSelectedItem().toString();

                // Navigate to ResultsActivity with data
                Intent intent = new Intent(requireActivity(), ResultsActivity.class);
                intent.putExtra("probabilities", results);
                intent.putExtra("inference_time", inferenceTime);
                intent.putExtra("model_name", modelName);
                startActivity(intent);
                
                // Add slide-up transition animation
                requireActivity().overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);

                Log.d(TAG, "Navigated to results page");
            } else {
                throw new Exception("Inference returned null");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error analyzing image", e);
            Toast.makeText(requireContext(),
                "Error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();

            hideLoading();
            buttonClassifyImage.setEnabled(true);
        }
    }

    private void displayResults(float[] probabilities) {
        StringBuilder sb = new StringBuilder();
        sb.append("Classification Results:\n\n");

        // Find top 3 predictions
        float[] sortedProbs = probabilities.clone();
        java.util.Arrays.sort(sortedProbs);

        for (int i = sortedProbs.length - 1; i >= Math.max(0, sortedProbs.length - 3); i--) {
            float prob = sortedProbs[i];

            // Find original index
            int index = -1;
            for (int j = 0; j < probabilities.length; j++) {
                if (probabilities[j] == prob) {
                    index = j;
                    break;
                }
            }

            if (index >= 0 && index < classLabels.length) {
                int percentage = (int) (prob * 100);

                // Add trophy for top prediction
                if (i == sortedProbs.length - 1) {
                    sb.append("🏆 ");
                } else {
                    sb.append("   ");
                }

                sb.append(classLabels[index]);
                sb.append(": ");
                sb.append(percentage);
                sb.append("%\n");
            }
        }

        textViewResults.setText(sb.toString());
        textViewResults.setVisibility(View.VISIBLE);
        Log.d(TAG, "Results displayed successfully");
    }

    private void shareResults() {
        String results = textViewResults.getText().toString();

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Denim Classification Results");
        shareIntent.putExtra(Intent.EXTRA_TEXT, results);

        startActivity(Intent.createChooser(shareIntent, "Share results via"));
    }

    private void showLoading(String message) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        if (textStatus != null) {
            textStatus.setText(message);
            textStatus.setVisibility(View.VISIBLE);
        }
        if (loadingOverlay != null) loadingOverlay.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        if (textStatus != null) textStatus.setVisibility(View.GONE);
        if (loadingOverlay != null) loadingOverlay.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Clean up TensorFlow Lite helper
        if (tfliteHelper != null) {
            tfliteHelper.close();
            tfliteHelper = null;
        }

        binding = null;
    }
}