package com.example.myapplication;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.util.Log;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Arrays;

public class TensorFlowLiteHelper {
    private static final String TAG = "TensorFlowLiteHelper";
    private Interpreter tfliteInterpreter;
    private boolean useGPU = false;
    private boolean modelLoaded = false; // Track if model loaded successfully

    // Model input/output details - adjust based on your model
    private int inputSize; // Made configurable
    private int outputClasses; // Made configurable
    
    // ByteBuffer to hold input data
    private ByteBuffer inputBuffer = null;
    
    // Output array to hold results
    private float[][] outputArray = null;

    public TensorFlowLiteHelper(Context context, String modelPath, boolean enableGPU, int inputSize, int outputClasses) {
        this.useGPU = enableGPU;
        this.inputSize = inputSize;
        this.outputClasses = outputClasses;
        try {
            // Load the model
            Log.d(TAG, "Attempting to load model: " + modelPath);
            MappedByteBuffer tfliteModel = loadModelFile(context, modelPath);
            Log.d(TAG, "Model file loaded successfully, size: " + tfliteModel.capacity() + " bytes");
            
            // Create interpreter options
            Interpreter.Options options = new Interpreter.Options();
            
            // Note: GPU delegate requires additional setup and dependencies
            // For simplicity, we're only using CPU inference in this version
            
            // Create the interpreter
            Log.d(TAG, "Creating TensorFlow Lite interpreter");
            tfliteInterpreter = new Interpreter(tfliteModel, options);
            Log.d(TAG, "Interpreter created successfully");
            
            // Initialize input and output buffers
            Log.d(TAG, "Initializing buffers");
            initializeBuffers();
            Log.d(TAG, "Buffers initialized successfully");
            
            // Mark model as successfully loaded
            modelLoaded = true;
            
            Log.d(TAG, "TensorFlow Lite model loaded successfully. GPU enabled: " + useGPU);
        } catch (Exception e) {
            Log.e(TAG, "CRITICAL ERROR: Failed to initialize TensorFlow Lite model: " + modelPath, e);
            Log.e(TAG, "Ensure that: \n1. The file exists in app/src/main/assets/\n2. 'noCompress' is set for 'tflite' in build.gradle\n3. The model version is compatible with TFLite 2.14.0");
            modelLoaded = false;
        }
    }
    
    // Constructor with default input size (224) and output classes (5)
    public TensorFlowLiteHelper(Context context, String modelPath, boolean enableGPU) {
        this(context, modelPath, enableGPU, 224, 5);
    }

    private MappedByteBuffer loadModelFile(Context context, String modelPath) throws IOException {
        Log.d(TAG, "Loading model file from assets: " + modelPath);
        AssetFileDescriptor fileDescriptor = context.getAssets().openFd(modelPath);
        Log.d(TAG, "Asset file descriptor obtained. Start offset: " + fileDescriptor.getStartOffset() + ", Length: " + fileDescriptor.getDeclaredLength());
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        Log.d(TAG, "Mapping file channel to memory");
        MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        Log.d(TAG, "Model file mapped to memory successfully");
        return buffer;
    }

    private void initializeBuffers() {
        Log.d(TAG, "Initializing input and output buffers. Input size: " + inputSize + ", Output classes: " + outputClasses);
        // Initialize input buffer (adjust size based on your model requirements)
        // For image classification: [batch_size, height, width, channels]
        int inputBufferSize = 4 * inputSize * inputSize * 3;
        Log.d(TAG, "Allocating input buffer of size: " + inputBufferSize + " bytes");
        inputBuffer = ByteBuffer.allocateDirect(inputBufferSize);
        inputBuffer.order(ByteOrder.nativeOrder());
        Log.d(TAG, "Input buffer allocated and ordered successfully");

        // Initialize output array
        Log.d(TAG, "Initializing output array with dimensions: [1][" + outputClasses + "]");
        outputArray = new float[1][outputClasses];
        Log.d(TAG, "Output array initialized successfully");
    }

    /**
     * Run inference on the input data
     * @param inputData Input data as a float array (should match model input shape)
     * @return Output probabilities as float array
     */
    public float[] runInference(float[] inputData) {
        if (!modelLoaded) {
            Log.e(TAG, "Model not loaded successfully");
            return null;
        }
        
        if (tfliteInterpreter == null) {
            Log.e(TAG, "Interpreter not initialized");
            return null;
        }

        // Copy input data to ByteBuffer
        inputBuffer.rewind();
        for (int i = 0; i < inputData.length; i++) {
            inputBuffer.putFloat(inputData[i]);
        }

        // Run inference
        tfliteInterpreter.run(inputBuffer, outputArray);

        // Return results
        return outputArray[0];
    }

    /**
     * Run inference on the input data (image format)
     * @param pixelValues Pixel values normalized between 0 and 1
     * @return Output probabilities as float array
     */
    public float[] runInferenceOnImage(float[][][] pixelValues) {
        if (!modelLoaded) {
            Log.e(TAG, "Model not loaded successfully");
            return null;
        }
        
        if (tfliteInterpreter == null) {
            Log.e(TAG, "Interpreter not initialized");
            return null;
        }

        // Convert 3D array to 1D and copy to ByteBuffer
        inputBuffer.rewind();
        for (int y = 0; y < inputSize; y++) {
            for (int x = 0; x < inputSize; x++) {
                for (int c = 0; c < 3; c++) {
                    inputBuffer.putFloat(pixelValues[y][x][c]);
                }
            }
        }

        // Run inference
        tfliteInterpreter.run(inputBuffer, outputArray);

        // Return results
        return outputArray[0];
    }

    /**
     * Get the top N predictions
     * @param probabilities Output probabilities
     * @param topK Number of top predictions to return
     * @return Indices of top predictions
     */
    public int[] getTopKPredictions(float[] probabilities, int topK) {
        // Create array of indices
        Integer[] indices = new Integer[probabilities.length];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }

        // Sort indices by probability values in descending order
        Arrays.sort(indices, (a, b) -> Float.compare(probabilities[b], probabilities[a]));

        // Return top K indices, but not more than available classes
        int actualTopK = Math.min(topK, Math.min(indices.length, outputClasses));
        int[] topKIndices = new int[actualTopK];
        for (int i = 0; i < topKIndices.length; i++) {
            topKIndices[i] = indices[i];
        }

        return topKIndices;
    }

    /**
     * Close the interpreter and release resources
     */
    public void close() {
        if (tfliteInterpreter != null) {
            tfliteInterpreter.close();
            tfliteInterpreter = null;
        }
    }

    /**
     * Get model input size
     * @return Input size
     */
    public int getInputSize() {
        return inputSize;
    }

    /**
     * Check if GPU is being used
     * @return True if GPU is enabled and active
     */
    public boolean isUsingGPU() {
        return false; // GPU support disabled in this simplified version
    }
    
    
    /**
     * Check if model was loaded successfully
     * @return True if model loaded successfully
     */
    public boolean isModelLoaded() {
        return modelLoaded;
    }
    
    /**
     * Preprocess image with center crop (matching training pipeline)
     * Crop size is half of the smaller dimension, then resize to inputSize
     * @param bitmap Input bitmap image
     * @return Normalized pixel values [height][width][channels] in range [0, 1]
     */
    public static android.graphics.Bitmap centerCropImage(android.graphics.Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        // Determine crop size (half of smaller dimension)
        int cropSize = Math.min(width, height) / 2;
        
        // Calculate center crop coordinates
        int startX = (width - cropSize) / 2;
        int startY = (height - cropSize) / 2;
        
        // Perform center crop
        return android.graphics.Bitmap.createBitmap(bitmap, startX, startY, cropSize, cropSize);
    }
    
    /**
     * Resize and normalize image for model input
     * @param bitmap Cropped bitmap
     * @param targetSize Target size for model input (e.g., 224)
     * @return Normalized pixel values [height][width][channels] in range [0, 1]
     */
    public static float[][][] preprocessImage(android.graphics.Bitmap bitmap, int targetSize) {
        // Resize to target size
        android.graphics.Bitmap resized = android.graphics.Bitmap.createScaledBitmap(
            bitmap, targetSize, targetSize, true);
        
        // Initialize array for normalized pixels
        float[][][] normalizedPixels = new float[targetSize][targetSize][3];
        
        // Extract and normalize pixel values
        for (int y = 0; y < targetSize; y++) {
            for (int x = 0; x < targetSize; x++) {
                int pixel = resized.getPixel(x, y);
                
                // Extract RGB values (Android uses ARGB format)
                // Note: Android stores in RGB (not BGR), but we need to ensure RGB order
                normalizedPixels[y][x][0] = ((pixel >> 16) & 0xFF) / 255.0f; // R
                normalizedPixels[y][x][1] = ((pixel >> 8) & 0xFF) / 255.0f;  // G  
                normalizedPixels[y][x][2] = (pixel & 0xFF) / 255.0f;         // B
            }
        }
        
        return normalizedPixels;
    }
    
    /**
     * Complete preprocessing pipeline matching training
     * 1. Center crop (half of smaller dimension)
     * 2. Resize to model input size
     * 3. Normalize to [0, 1]
     * @param originalBitmap Original input image
     * @return Normalized pixel values ready for inference
     */
    public float[][][] preprocessForInference(android.graphics.Bitmap originalBitmap) {
        // Step 1: Center crop
        android.graphics.Bitmap croppedBitmap = centerCropImage(originalBitmap);
        
        // Step 2 & 3: Resize and normalize
        return preprocessImage(croppedBitmap, inputSize);
    }
    
    /**
     * Get class labels for denim fabric classification
     * @return Array of class names
     */
    public static String[] getDenimClassLabels() {
        return new String[]{
            "1553-EL",
            "1830-BZ",
            "1976W-RS01",
            "P140406-BB",
            "PRT0235-AY"
        };
    }
}