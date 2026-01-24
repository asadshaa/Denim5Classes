package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentFirstBinding;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class FirstFragment extends Fragment {

    private static final String TAG = "FirstFragment";
    private static final int REQUEST_IMAGE_SELECT = 100;
    private static final int REQUEST_CAMERA_CAPTURE = 102;
    private static final int REQUEST_PERMISSION = 101;
    private static final int REQUEST_CAMERA_PERMISSION = 103;
    private static final String PREFS_NAME = "FabricClassifierPrefs";
    private static final String KEY_LAST_MODEL = "last_model";
    private static final String KEY_LAST_MODEL_INDEX = "last_model_index";
    
    private FragmentFirstBinding binding;
    
    // TensorFlow Lite helper
    private TensorFlowLiteHelper tfliteHelper;
    
    // UI elements
    private Spinner spinnerModelSelection;
    private Button buttonLoadModel;
    private Button buttonSelectImage;
    private Button buttonCamera;
    private Button buttonClassifyImage;
    private Button buttonShare;
    private ImageView imageViewSelected;
    private TextView textViewResults;
    private ProgressBar progressBar;  // Legacy, kept for compatibility
    private TextView textStatus;  // Legacy, kept for compatibility
    private TextView placeholderLayout;  // Changed from View to TextView
    private LoadingOverlay loadingOverlay;  // New loading overlay widget
    
    // Model options - both standard and quantized models are available
    private String[] modelOptions = {
        "best_model.tflite",
        "best_model_quant.tflite"
    };
    
    // Class names for the 5 fabric types (order matches model output)
    // These labels match the exact classes the model was trained on
    private String[] classNames = {
        "1553-EL",        // Class 0
        "1830-BZ",        // Class 1
        "1976W-RS01",     // Class 2
        "P140406-BB",     // Class 3
        "PRT0235-AY"      // Class 4
    };
    
    // Selected image
    private Bitmap selectedImageBitmap;
    
    // Last classification result for sharing
    private String lastClassificationResult = "";
    
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();

    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize UI elements
        initializeUI(view);
        
        // Auto-load last used model
        autoLoadLastModel();
        
        binding.buttonFirst.setOnClickListener(v ->
                NavHostFragment.findNavController(FirstFragment.this)
                        .navigate(R.id.action_FirstFragment_to_SecondFragment)
        );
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
        placeholderLayout = view.findViewById(R.id.placeholder_layout);
        loadingOverlay = view.findViewById(R.id.loading_overlay);
        
        // Safety check
        if (spinnerModelSelection == null || buttonLoadModel == null) {
            Log.e(TAG, "Critical UI elements not found!");
            return;
        }
        
        // Set up spinner with model options
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(), 
                android.R.layout.simple_spinner_item, 
                modelOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModelSelection.setAdapter(adapter);
        
        // Set up button listeners
        buttonLoadModel.setOnClickListener(v -> loadModel());
        if (buttonSelectImage != null) buttonSelectImage.setOnClickListener(v -> selectImage());
        if (buttonCamera != null) buttonCamera.setOnClickListener(v -> captureImage());
        if (buttonClassifyImage != null) buttonClassifyImage.setOnClickListener(v -> classifyImage());
        if (buttonShare != null) buttonShare.setOnClickListener(v -> shareResults());
    }
    
    private void loadModel() {
        try {
            // Show loading state
            showLoading("Loading model...");
            buttonLoadModel.setEnabled(false);
            
            // Close any existing model
            if (tfliteHelper != null) {
                tfliteHelper.close();
                tfliteHelper = null;
            }
            
            // Get selected model
            int selectedIndex = spinnerModelSelection.getSelectedItemPosition();
            String selectedModel = modelOptions[selectedIndex];
            
            // Create TensorFlow Lite helper (GPU support disabled in this version)
            tfliteHelper = new TensorFlowLiteHelper(getContext(), selectedModel, false, 224, 5);
            
            // Check if model loaded successfully
            if (tfliteHelper.isModelLoaded()) {
                // Save this as the last used model
                saveLastModel(selectedModel, selectedIndex);
                
                // Enable image selection buttons
                buttonSelectImage.setEnabled(true);
                buttonCamera.setEnabled(true);
                
                // Show success message
                String modelType = selectedModel.contains("quant") ? "Quantized" : "Standard";
                String message = "✅ Model Loaded Successfully!\n\n" +
                               "Model: " + selectedModel + "\n" +
                               "Type: " + modelType + "\n\n" +
                               "Ready to classify fabric images!";
                textViewResults.setText(message);
                hideLoading();
                Log.d(TAG, "Successfully loaded model: " + selectedModel);
            } else {
                hideLoading();
                showErrorDialog(
                    "Model Load Failed",
                    "Failed to load: " + selectedModel + "\n\n" +
                    "Possible solutions:\n" +
                    "• Check if model file exists in assets\n" +
                    "• Try the quantized model (uses less memory)\n" +
                    "• Restart the app and try again"
                );
                buttonSelectImage.setEnabled(false);
                buttonCamera.setEnabled(false);
                buttonClassifyImage.setEnabled(false);
                Log.e(TAG, "Failed to load model: " + selectedModel);
            }
            
            buttonLoadModel.setEnabled(true);
            Log.d(TAG, "Model loaded: " + selectedModel);
        } catch (OutOfMemoryError e) {
            hideLoading();
            buttonLoadModel.setEnabled(true);
            Log.e(TAG, "Out of memory error loading model", e);
            showErrorDialog(
                "Memory Error",
                "Not enough memory to load this model.\n\n" +
                "Try:\n" +
                "• Use the Quantized model (14.9 MB)\n" +
                "• Close other apps\n" +
                "• Restart your device"
            );
        } catch (Exception e) {
            hideLoading();
            buttonLoadModel.setEnabled(true);
            Log.e(TAG, "Error loading model", e);
            showErrorDialog(
                "Error Loading Model",
                "An error occurred:\n" + e.getMessage() + "\n\n" +
                "Please check the logs for more details."
            );
            buttonSelectImage.setEnabled(false);
            buttonCamera.setEnabled(false);
            buttonClassifyImage.setEnabled(false);
        }
    }
    
    private void selectImage() {
        // For Android 13+ (API 33+), we don't need permission for media images
        // For Android 6.0-12 (API 23-32), we need READ_EXTERNAL_STORAGE permission
        // For Android 5.1 and below (API 22 and below), no permission needed
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ - Use new media permission or no permission needed for ACTION_GET_CONTENT
            openImagePicker();
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            // Android 6.0-12 - Check for READ_EXTERNAL_STORAGE permission
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_PERMISSION);
                return;
            } else {
                openImagePicker();
            }
        } else {
            // Android 5.1 and below - No permission needed
            openImagePicker();
        }
    }
    
    private void openImagePicker() {
        // Create intent to select image
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        
        // Try to use ACTION_PICK first, fallback to ACTION_GET_CONTENT
        try {
            Intent pickIntent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickIntent.setType("image/*");
            
            Intent chooserIntent = Intent.createChooser(intent, "Select Picture");
            startActivityForResult(chooserIntent, REQUEST_IMAGE_SELECT);
        } catch (Exception e) {
            // Fallback to ACTION_GET_CONTENT
            Intent chooserIntent = Intent.createChooser(intent, "Select Picture");
            startActivityForResult(chooserIntent, REQUEST_IMAGE_SELECT);
        }
    }
    
    private void classifyImage() {
        if (tfliteHelper == null) {
            showErrorDialog("No Model Loaded", "Please load a model first before classifying images.");
            return;
        }
        
        if (selectedImageBitmap == null) {
            showErrorDialog("No Image Selected", "Please select or capture an image first.");
            return;
        }
        
        try {
            // Show loading state
            showLoading("Classifying image...");
            buttonClassifyImage.setEnabled(false);
            
            // Record start time
            long startTime = System.currentTimeMillis();
            
            // Preprocess the image
            float[] imageData = preprocessImage(selectedImageBitmap);
            
            // Run inference
            float[] results = tfliteHelper.runInference(imageData);
            
            // Record end time
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            // Display results - Navigate to ResultsActivity
            if (results != null && results.length > 0) {
                // Get top 3 predictions
                int[] topIndices = tfliteHelper.getTopKPredictions(results, 3);
                
                // Primary result
                int topIndex = topIndices[0];
                float topConfidence = results[topIndex] * 100;
                String primaryClass = classNames[topIndex];
                
                // Alternative predictions
                String[] alternatives = new String[Math.min(2, topIndices.length - 1)];
                for (int i = 1; i < Math.min(3, topIndices.length); i++) {
                    int index = topIndices[i];
                    float confidence = results[index] * 100;
                    alternatives[i - 1] = String.format("%d. %s: %.1f%%", i, classNames[index], confidence);
                }
                
                // Get current model name
                String currentModel = spinnerModelSelection.getSelectedItem().toString();
                
                // Navigate to ResultsActivity
                Intent intent = new Intent(getActivity(), ResultsActivity.class);
                intent.putExtra("primary_class", primaryClass);
                intent.putExtra("primary_confidence", topConfidence);
                intent.putExtra("alternatives", alternatives);
                intent.putExtra("inference_time", duration);
                intent.putExtra("model_name", currentModel);
                
                hideLoading();
                buttonClassifyImage.setEnabled(true);
                
                startActivity(intent);
            } else {
                hideLoading();
                showErrorDialog(
                    "Classification Failed",
                    "No results returned from the model.\n\nPlease try:\n• A different image\n• Better lighting\n• Another model"
                );
            }
            
            buttonClassifyImage.setEnabled(true);
        } catch (Exception e) {
            hideLoading();
            buttonClassifyImage.setEnabled(true);
            Log.e(TAG, "Error running classification", e);
            showErrorDialog(
                "Classification Error",
                "An error occurred during classification:\n" + e.getMessage()
            );
        }
    }
    
    /**
     * Preprocess image to match the exact pipeline used during training:
     * 1. Center crop to square (half of smaller dimension)
     * 2. Resize to model input size
     * 3. Normalize to [0, 1] by dividing by 255
     * 
     * This ensures inference preprocessing matches training preprocessing exactly
     */
    private float[] preprocessImage(Bitmap bitmap) {
        int inputSize = tfliteHelper.getInputSize();
        
        // Step 1: Center crop to square
        // Extract image dimensions
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        // Calculate crop size (half of smaller dimension)
        int smallerDim = Math.min(width, height);
        int cropSize = smallerDim / 2;
        
        // Calculate center crop coordinates
        int cropX = (width - cropSize) / 2;
        int cropY = (height - cropSize) / 2;
        
        // Perform center crop
        Bitmap croppedBitmap = Bitmap.createBitmap(bitmap, cropX, cropY, cropSize, cropSize);
        
        // Step 2: Resize cropped image to model input size
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(croppedBitmap, inputSize, inputSize, true);
        
        // Step 3: Convert to RGB and normalize to [0, 1]
        int[] intValues = new int[inputSize * inputSize];
        resizedBitmap.getPixels(intValues, 0, inputSize, 0, 0, inputSize, inputSize);
        
        float[] floatValues = new float[inputSize * inputSize * 3];
        for (int i = 0; i < intValues.length; ++i) {
            final int val = intValues[i];
            // Extract RGB channels and normalize to [0, 1] by dividing by 255
            floatValues[i * 3 + 0] = ((val >> 16) & 0xFF) / 255.0f;  // Red
            floatValues[i * 3 + 1] = ((val >> 8) & 0xFF) / 255.0f;   // Green
            floatValues[i * 3 + 2] = (val & 0xFF) / 255.0f;          // Blue
        }
        
        // Clean up temporary bitmaps
        if (croppedBitmap != bitmap) {
            croppedBitmap.recycle();
        }
        if (resizedBitmap != croppedBitmap) {
            resizedBitmap.recycle();
        }
        
        return floatValues;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if ((requestCode == REQUEST_IMAGE_SELECT || requestCode == REQUEST_CAMERA_CAPTURE) 
            && resultCode == getActivity().RESULT_OK) {
            
            try {
                if (requestCode == REQUEST_CAMERA_CAPTURE && data != null) {
                    // Camera capture
                    Bundle extras = data.getExtras();
                    if (extras != null) {
                        selectedImageBitmap = (Bitmap) extras.get("data");
                    }
                } else if (requestCode == REQUEST_IMAGE_SELECT && data != null) {
                    // Gallery selection
                    Uri imageUri = data.getData();
                    if (imageUri != null) {
                        InputStream inputStream = getActivity().getContentResolver().openInputStream(imageUri);
                        selectedImageBitmap = BitmapFactory.decodeStream(inputStream);
                    }
                }
                
                if (selectedImageBitmap != null) {
                    imageViewSelected.setImageBitmap(selectedImageBitmap);
                    imageViewSelected.setVisibility(View.VISIBLE);
                    
                    // Hide placeholder when image is loaded
                    if (placeholderLayout != null) {
                        placeholderLayout.setVisibility(View.GONE);
                    }
                    
                    buttonClassifyImage.setEnabled(true);
                    buttonShare.setEnabled(false); // Disable until new classification
                    
                    // Professional feedback message
                    textViewResults.setText("✓ Image loaded successfully\n\nReady to analyze fabric. Click 'Analyze Fabric' to begin classification.");
                } else {
                    showErrorDialog("Image Error", "Failed to load the image. Please try again.");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading image", e);
                showErrorDialog("Image Error", "An error occurred while loading the image:\\n" + e.getMessage());
            }
        }
    }
    
    // ====== NEW HELPER METHODS FOR QUICK WINS ======
    
    /**
     * Auto-load the last used model on app start
     */
    private void autoLoadLastModel() {
        android.content.SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME,  android.content.Context.MODE_PRIVATE);
        String lastModel = prefs.getString(KEY_LAST_MODEL, null);
        int lastIndex = prefs.getInt(KEY_LAST_MODEL_INDEX, -1);
        
        if (lastModel != null && lastIndex >= 0 && lastIndex < modelOptions.length) {
            // Set spinner to last used model
            spinnerModelSelection.setSelection(lastIndex);
            
            // Auto-load the model
            Log.d(TAG, "Auto-loading last used model: " + lastModel);
            textStatus.setText("Auto-loading last model: " + lastModel);
            textStatus.setVisibility(View.VISIBLE);
            
            // Delay slightly to allow UI to initialize
            new android.os.Handler().postDelayed(this::loadModel, 500);
        }
    }
    
    /**
     * Save the last used model to preferences
     */
    private void saveLastModel(String modelName, int modelIndex) {
        android.content.SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE);
        prefs.edit()
            .putString(KEY_LAST_MODEL, modelName)
            .putInt(KEY_LAST_MODEL_INDEX, modelIndex)
            .apply();
        Log.d(TAG, "Saved last model: " + modelName);
    }
    
    /**
     * Capture image using camera
     */
    private void captureImage() {
        // Check camera permission
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.CAMERA},
                        REQUEST_CAMERA_PERMISSION);
                return;
            }
        }
        
        // Launch camera
        Intent takePictureIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getActivity().getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_CAMERA_CAPTURE);
        } else {
            showErrorDialog("Camera Not Available", "No camera app found on this device.");
        }
    }
    
    /**
     * Share classification results
     */
    private void shareResults() {
        if (lastClassificationResult.isEmpty()) {
            showErrorDialog("No Results", "Please classify an image first before sharing.");
            return;
        }
        
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Fabric Classification Result");
            shareIntent.putExtra(Intent.EXTRA_TEXT, 
                "Fabric Classifier AI - Results\\n\\n" + lastClassificationResult);
            
            startActivity(Intent.createChooser(shareIntent, "Share Result"));
        } catch (Exception e) {
            Log.e(TAG, "Error sharing results", e);
            showErrorDialog("Share Error", "Failed to share results: " + e.getMessage());
        }
    }
    
    /**
     * Show loading indicator with status message
     * Now uses the new LoadingOverlay widget for better UX
     */
    private void showLoading(String message) {
        if (loadingOverlay != null) {
            loadingOverlay.show(message);
        }
    }
    
    /**
     * Hide loading indicator
     */
    private void hideLoading() {
        if (loadingOverlay != null) {
            loadingOverlay.hide();
        }
    }
    
    /**
     * Show user-friendly error dialog
     */
    private void showErrorDialog(String title, String message) {
        if (getActivity() != null) {
            new android.app.AlertDialog.Builder(getActivity())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
        }
    }
    
    // ====== END OF NEW METHODS ======
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                showErrorDialog("Permission Denied", "Storage permission is required to select images.");
            }
        } else if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                captureImage();
            } else {
                showErrorDialog("Permission Denied", "Camera permission is required to take photos.");
            }
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up TensorFlow Lite resources
        if (tfliteHelper != null) {
            tfliteHelper.close();
            tfliteHelper = null;
        }
        binding = null;
    }

}