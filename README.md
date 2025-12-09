# Android Denim Classifier

An Android application that uses TensorFlow Lite to classify denim fabric types from images.

## Features
- Image selection from device gallery
- TensorFlow Lite model inference for denim classification
- Support for multiple denim classifier models
- Results display with confidence scores
- Compatible with all Android versions (API 24+)

## Technical Architecture
- **Language**: Java
- **Framework**: AndroidX with Fragments
- **Navigation**: Navigation Component with nav_graph.xml
- **ML Framework**: TensorFlow Lite 2.14.0
- **UI**: Material Design components

## Setup Instructions
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Install dependencies
5. Run the app

## Building
- Debug: `./gradlew assembleDebug`
- Release: `./gradlew assembleRelease` (requires keystore)

## Models
- `best_model.tflite` (Full precision, 58MB)
- `best_model_quant.tflite` (Quantized, 14.5MB)

## Supported Images
Works best with denim fabric images, including:
- Raw/Unwashed Denim
- Washed Denim
- Distressed Denim
- Stretch Denim
- Selvedge Denim
