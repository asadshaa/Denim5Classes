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
    private static final int REQUEST_PERMISSION = 101;
    
    private FragmentFirstBinding binding;
    
    // TensorFlow Lite helper
    private TensorFlowLiteHelper tfliteHelper;
    
    // UI elements
    private Spinner spinnerModelSelection;
    private Button buttonLoadModel;
    private Button buttonSelectImage;
    private Button buttonClassifyImage;
    private ImageView imageViewSelected;
    private TextView textViewResults;
    
    // Model options
    private String[] modelOptions = {"best_model.tflite", "best_model_quant.tflite"};
    
    // Selected image
    private Bitmap selectedImageBitmap;
    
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
        buttonClassifyImage = view.findViewById(R.id.button_classify_image);
        imageViewSelected = view.findViewById(R.id.image_view_selected);
        textViewResults = view.findViewById(R.id.textview_results);
        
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
        buttonSelectImage.setOnClickListener(v -> selectImage());
        buttonClassifyImage.setOnClickListener(v -> classifyImage());
    }
    
    private void loadModel() {
        try {
            // Close any existing model
            if (tfliteHelper != null) {
                tfliteHelper.close();
                tfliteHelper = null;
            }
            
            // Get selected model
            String selectedModel = modelOptions[spinnerModelSelection.getSelectedItemPosition()];
            
            // Create TensorFlow Lite helper (GPU support disabled in this version)
            tfliteHelper = new TensorFlowLiteHelper(getContext(), selectedModel, false, 224, 5);
            
            // Check if model loaded successfully
            if (tfliteHelper.isModelLoaded()) {
                // Enable image selection button
                buttonSelectImage.setEnabled(true);
                
                // Show success message
                String message = "Model loaded successfully!\n" +
                               "Model: " + selectedModel;
                textViewResults.setText(message);
            } else {
                textViewResults.setText("Failed to load model: " + selectedModel + "\nPlease try another model.");
                buttonSelectImage.setEnabled(false);
                buttonClassifyImage.setEnabled(false);
            }
            
            Log.d(TAG, "Model loaded: " + selectedModel);
        } catch (Exception e) {
            Log.e(TAG, "Error loading model", e);
            textViewResults.setText("Error loading model: " + e.getMessage());
            buttonSelectImage.setEnabled(false);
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
            textViewResults.setText("Please load a model first!");
            return;
        }
        
        if (selectedImageBitmap == null) {
            textViewResults.setText("Please select an image first!");
            return;
        }
        
        try {
            // Record start time
            long startTime = System.currentTimeMillis();
            
            // Preprocess the image
            float[] imageData = preprocessImage(selectedImageBitmap);
            
            // Run inference
            float[] results = tfliteHelper.runInference(imageData);
            
            // Record end time
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            // Display results
            if (results != null && results.length > 0) {
                // Get top 5 predictions (or fewer if model has fewer classes)
                int[] topIndices = tfliteHelper.getTopKPredictions(results, 5);
                
                StringBuilder resultText = new StringBuilder();
                resultText.append("Image classified successfully!\n");
                resultText.append("Execution time: ").append(duration).append(" ms\n\n");
                resultText.append("Top predictions:\n");
                
                for (int i = 0; i < topIndices.length; i++) {
                    int index = topIndices[i];
                    resultText.append(i + 1).append(". Class ")
                              .append(index).append(": ")
                              .append(String.format("%.4f", results[index])).append("\n");
                }
                
                textViewResults.setText(resultText.toString());
            } else {
                textViewResults.setText("Classification failed - no results returned\nPlease check if the model is working correctly.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error running classification", e);
            textViewResults.setText("Error running classification: " + e.getMessage() + "\nPlease try the other model.");
        }
    }
    
    private float[] preprocessImage(Bitmap bitmap) {
        // Resize the bitmap to the model's input size
        int inputSize = tfliteHelper.getInputSize();
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true);
        
        // Convert bitmap to float array
        int[] intValues = new int[inputSize * inputSize];
        resizedBitmap.getPixels(intValues, 0, inputSize, 0, 0, inputSize, inputSize);
        
        float[] floatValues = new float[inputSize * inputSize * 3];
        for (int i = 0; i < intValues.length; ++i) {
            final int val = intValues[i];
            floatValues[i * 3 + 0] = ((val >> 16) & 0xFF) / 255.0f;  // Red
            floatValues[i * 3 + 1] = ((val >> 8) & 0xFF) / 255.0f;   // Green
            floatValues[i * 3 + 2] = (val & 0xFF) / 255.0f;          // Blue
        }
        
        return floatValues;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_IMAGE_SELECT && resultCode == getActivity().RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                try {
                    InputStream inputStream = getActivity().getContentResolver().openInputStream(imageUri);
                    selectedImageBitmap = BitmapFactory.decodeStream(inputStream);
                    imageViewSelected.setImageBitmap(selectedImageBitmap);
                    imageViewSelected.setVisibility(View.VISIBLE);
                    buttonClassifyImage.setEnabled(true);
                    textViewResults.setText("Image selected. Click 'Classify Image' to run the model.");
                } catch (Exception e) {
                    Log.e(TAG, "Error loading image", e);
                    Toast.makeText(getContext(), "Error loading image: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(getContext(), "Permission denied. Cannot select images.", Toast.LENGTH_LONG).show();
                textViewResults.setText("Permission denied. Cannot select images.");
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