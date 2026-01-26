# Denim Fabric Classification Application - Project Presentation

## Introduction

Good morning/afternoon everyone. Today, I'm excited to present our final-year project: an **Android-based Denim Fabric Classification Application** that uses artificial intelligence to identify different types of denim fabrics from images.

This project was a collaborative effort where I served as the **Application Developer**, focusing on building the mobile application, while my teammate handled the **Machine Learning model training**. Together, we created a complete end-to-end solution that brings AI-powered fabric classification to the palm of your hand.

---

## Project Objective

The main goal of this project was to develop a practical, user-friendly mobile application that can accurately classify five different types of denim fabrics:
- 1553-EL
- 1830-BZ
- 1976W-RS01
- P140406-BB
- PRT0235-AY

This application serves the textile industry by providing instant fabric identification, which can be valuable for quality control, inventory management, and fabric sourcing.

---

## How I Started Building the Application

### Initial Planning Phase

When I began this project, my first step was to understand the requirements and plan the overall architecture. I asked myself several key questions:

1. **What platform should I use?** I chose Android because of its widespread adoption and the excellent support for on-device machine learning through TensorFlow Lite.

2. **How will the model integrate with the app?** I needed to ensure the trained model could run efficiently on mobile devices without requiring internet connectivity.

3. **What features would make this user-friendly?** I planned features like image selection from gallery, camera capture, model switching, and result sharing.

### Setting Up the Development Environment

I started by setting up Android Studio and creating a new Android project with the following specifications:
- **Minimum SDK**: API 24 (Android 7.0) for broad device compatibility
- **Target SDK**: API 36 (latest Android version)
- **Language**: Java
- **Build System**: Gradle with Kotlin DSL

---

## Development Process

### Phase 1: Core Application Structure

I followed a systematic development approach:

**1. Project Architecture Setup**
- Created the base application structure with proper package organization
- Implemented Navigation Component for smooth screen transitions
- Set up ViewBinding for type-safe view access

**2. User Interface Design**
- Designed an onboarding experience to guide new users
- Created a splash screen with animations for a professional first impression
- Built the main classification interface with Material Design principles
- Developed a dedicated results page with detailed visual feedback

**3. Navigation Flow**
- Splash Screen → Onboarding (first-time users) → Login/Skip → Main Dashboard → Classification → Results

### Phase 2: Model Integration

This was the most critical phase where I integrated the machine learning model:

**1. Model Preparation**
- Received two trained models from my teammate: a full precision model (58MB) and a quantized model (14.5MB)
- Placed models in the `app/src/main/assets/` directory
- Configured Gradle to prevent compression of `.tflite` files

**2. TensorFlow Lite Integration**
- Created a dedicated `TensorFlowLiteHelper` class to handle all ML operations
- Implemented proper memory management and resource cleanup

### Phase 3: Feature Implementation

I implemented features iteratively, testing each one thoroughly:

1. ✅ Image selection from gallery
2. ✅ Camera capture functionality
3. ✅ Model loading and switching
4. ✅ Image preprocessing
5. ✅ Running inference
6. ✅ Displaying results with confidence scores
7. ✅ Result sharing functionality

### Phase 4: UI Polish & Enhancement

- Added loading animations using Lottie
- Implemented smooth transitions between screens
- Created visual confidence meters for predictions
- Added haptic feedback for better user experience

---

## My Role and Responsibilities

As the **Application Developer**, my responsibilities included:

### 1. Frontend Development
- Designing and implementing all user interfaces
- Creating responsive layouts that work across different screen sizes
- Implementing Material Design principles for a modern look

### 2. Backend Logic (App-side)
- Writing the business logic for image processing
- Implementing the model integration layer
- Managing app state and user preferences

### 3. Model Integration
- Understanding the model's input/output requirements
- Creating preprocessing pipelines to match the training process
- Ensuring efficient on-device inference

### 4. Testing & Optimization
- Testing the app on multiple Android devices
- Optimizing performance for smooth user experience
- Debugging and fixing issues

### 5. User Experience
- Implementing intuitive navigation
- Adding helpful status messages and error handling
- Creating a seamless end-to-end user journey

---

## Technologies Used

### Frontend Technologies

**1. Android SDK**
- Core framework for building the mobile application
- Provides access to device features like camera and storage

**2. Material Design Components**
- Google's design system for creating beautiful, consistent UIs
- Includes cards, buttons, progress bars, and navigation components

**3. XML Layouts**
- Used for designing user interfaces declaratively
- Allows separation of design from logic

**4. ViewBinding**
- Generates binding classes for XML layouts
- Provides type-safe access to views, reducing bugs

### Backend Technologies (App-side)

**1. Java**
- Primary programming language for business logic
- Object-oriented approach for maintainable code

**2. AndroidX Libraries**
- Modern, backward-compatible Android libraries
- Includes Navigation Component, Fragment handling, and AppCompat

**3. Navigation Component**
- Handles navigation between different screens
- Manages the back stack automatically

### Database & Storage

**1. SharedPreferences**
- Lightweight key-value storage
- Used for storing user preferences like last-used model

**2. Asset Manager**
- Manages model files bundled with the app
- Provides efficient access to large files

### Machine Learning Integration

**1. TensorFlow Lite**
- Google's lightweight ML framework for mobile devices
- Enables on-device inference without internet connectivity

**2. TensorFlow Lite Support Library**
- Provides image processing utilities
- Helps with data format conversions

### UI Enhancements

**1. Lottie**
- Library for rendering animations
- Used for loading indicators and visual feedback

**2. CardView**
- Elevation and shadow effects for Material Design
- Creates visually appealing card layouts

### Build & Development Tools

**1. Gradle**
- Build automation system
- Manages dependencies and build configurations

**2. Android Studio**
- Official IDE for Android development
- Provides debugging, profiling, and emulator tools

---

## Dependencies and Their Roles

Let me explain each major dependency and what it does:

### Core Android Dependencies

```
androidx.appcompat
```
- Provides backward compatibility for newer Android features
- Ensures the app works consistently across different Android versions

```
com.google.android.material
```
- Material Design component library
- Gives us buttons, cards, text fields with modern styling

```
androidx.constraintlayout
```
- Flexible layout manager
- Allows creating complex UIs with flat view hierarchies for better performance

### Navigation Dependencies

```
androidx.navigation:navigation-fragment
androidx.navigation:navigation-ui
```
- Handles navigation between screens
- Manages fragment transactions and back navigation automatically

### Machine Learning Dependencies

```
org.tensorflow:tensorflow-lite (version 2.14.0)
```
- Core TensorFlow Lite runtime
- Runs the trained model and performs inference
- Enables on-device AI without cloud connectivity

```
org.tensorflow:tensorflow-lite-support (version 0.4.4)
```
- Provides image preprocessing utilities
- Handles normalization and data type conversions
- Simplifies working with image data

### Animation Dependencies

```
com.airbnb.android:lottie (version 6.1.0)
```
- Renders After Effects animations as JSON
- Used for smooth loading indicators
- Provides professional polish to the UI

### Java 8+ Features Support

```
com.android.tools:desugar_jdk_libs (version 2.0.3)
```
- Enables modern Java features on older Android versions
- Allows using lambda expressions and Stream API

---

## How the Trained Model is Integrated

The model integration happens in several steps:

### 1. Model Storage
My teammate trained the model using Python and TensorFlow, then converted it to TensorFlow Lite format. I received two versions:
- **best_model.tflite** - Full precision (58MB, higher accuracy)
- **best_model_quant.tflite** - Quantized (14.5MB, faster inference, slightly lower accuracy)

These models are stored in the `app/src/main/assets/` folder and bundled with the application.

### 2. Model Loading
When the user selects a model (or the app auto-loads the last-used model), the `TensorFlowLiteHelper` class:
- Reads the model file from assets
- Maps it to memory for efficient access
- Creates a TensorFlow Lite Interpreter
- Initializes input and output buffers

### 3. Model Specifications
The model expects:
- **Input**: 224x224 RGB image (normalized pixel values 0-1)
- **Output**: Array of 5 probabilities (one for each fabric class)

### 4. Integration Architecture
```
User Action → Image Selection → Preprocessing → Model Inference → Results Display
```

The `TensorFlowLiteHelper` class acts as a bridge between the Android app and the TensorFlow Lite model, abstracting away the complexity.

---

## End-to-End Working Flow

Let me walk you through exactly what happens when a user classifies a fabric:

### Step 1: User Input
The user has three options:
- **Select from Gallery**: Opens the device's image picker
- **Capture with Camera**: Launches the camera app
- **Use Existing Image**: If they've already selected one

### Step 2: Image Selection
```
User taps "Select Image" 
  → Gallery opens 
  → User picks an image 
  → App receives the image as a Bitmap object
  → Image displays on screen
```

### Step 3: Preprocessing
Before the image can be analyzed, it must be preprocessed to match the training format:

**a. Center Crop**
- Calculate the smaller dimension of the image
- Crop to half of that dimension from the center
- This matches the preprocessing used during model training

**b. Resize**
- Scale the cropped image to 224x224 pixels
- This is the input size the model expects

**c. Normalize**
- Extract RGB pixel values (0-255)
- Divide by 255 to get values between 0 and 1
- Store in a 3D array: [224][224][3]

### Step 4: Model Inference
```
Preprocessed Image Data 
  → Copy to ByteBuffer (model's input format)
  → Call interpreter.run()
  → Model processes the data
  → Receive output array of 5 probabilities
```

The model runs entirely on the device's CPU, processing takes approximately 100-300 milliseconds.

### Step 5: Processing Results
The app receives an array like: `[0.82, 0.09, 0.05, 0.03, 0.01]`

**a. Identify Top Prediction**
- Find the highest probability value
- Map it to the corresponding class label

**b. Sort All Results**
- Rank all five classes by confidence
- Calculate percentage values

**c. Prepare Display Data**
- Top prediction with detailed information
- All predictions with confidence bars
- Inference time and model information

### Step 6: Output Display
The results are shown on a dedicated Results Activity:

**Primary Card:**
- 🏆 Best Match indicator
- Fabric code (e.g., "1553-EL")
- Confidence percentage with visual meter
- Fabric characteristics

**Detailed Breakdown:**
- All five classes with confidence bars
- Color-coded by confidence level (high/medium/low)

**Analysis Info:**
- Processing time in milliseconds
- Model name used
- Timestamp

**Actions:**
- Share results via social media/messaging
- Analyze another image
- Return to main screen

---

## Model Training (Brief Context)

While my teammate handled the detailed model training, here's a brief overview for context:

**Training Process:**
1. Dataset collection of denim fabric images (my teammate's responsibility)
2. Data preprocessing and augmentation
3. Model architecture selection (likely a Convolutional Neural Network)
4. Training with labeled examples
5. Validation and accuracy testing
6. Conversion to TensorFlow Lite format
7. Quantization for smaller file size (optional)

**My Integration Requirements:**
- Input format: 224x224 RGB images, normalized to [0, 1]
- Output format: 5-element array of probabilities
- Preprocessing: Center crop to match training pipeline

---

## Challenges Faced and Solutions

### Challenge 1: Model Loading Failures

**Problem:** 
Initially, the TensorFlow Lite model wasn't loading, throwing IOExceptions.

**Root Cause:** 
Android's build system was compressing the `.tflite` files, making them unreadable by TensorFlow Lite.

**Solution:**
Added the following to `build.gradle.kts`:
```kotlin
androidResources {
    noCompress("tflite")
}
```
This prevented compression and allowed proper model loading.

---

### Challenge 2: Preprocessing Mismatch

**Problem:**
The model was giving poor accuracy (random guesses around 20%) even with correct images.

**Root Cause:**
My initial implementation used simple resize without center cropping, but the training process used center crop preprocessing.

**Solution:**
- Studied the training preprocessing pipeline
- Implemented matching center crop logic
- Cropped to half the smaller dimension before resizing
- Accuracy improved dramatically to match training performance

---

### Challenge 3: Memory Management

**Problem:**
App would occasionally crash with OutOfMemoryError when processing large images.

**Root Cause:**
Loading full-resolution images (e.g., 12MP photos) into memory without scaling.

**Solution:**
- Implemented smart image downsampling
- Properly recycle bitmaps after use
- Close TensorFlow Lite interpreter when fragment is destroyed
- Use ByteBuffer for efficient memory usage

---

### Challenge 4: User Experience During Inference

**Problem:**
The app would freeze for a few hundred milliseconds during inference, making it feel unresponsive.

**Solution:**
- Added loading overlay with Lottie animations
- Displayed "Analyzing..." status message
- Disabled buttons during processing to prevent double-taps
- Showed inference time to set user expectations

---

### Challenge 5: Permission Handling

**Problem:**
Camera feature would crash on Android 6.0+ due to runtime permission requirements.

**Root Cause:**
Modern Android requires runtime permission requests for camera and storage.

**Solution:**
- Implemented ActivityResultLauncher for permission requests
- Added graceful fallback if permission is denied
- Showed informative messages to guide users

---

### Challenge 6: Model Selection Persistence

**Problem:**
Users had to reload their preferred model every time they opened the app.

**Solution:**
- Implemented SharedPreferences to store last-used model
- Auto-load the saved model on app startup
- Improved user experience with seamless continuation

---

### Challenge 7: Results Presentation

**Problem:**
Simple text output wasn't engaging or professional enough.

**Solution:**
- Created a dedicated Results Activity
- Designed visual confidence meters
- Added color-coded confidence levels
- Implemented smooth transitions and animations
- Made results shareable to increase engagement

---

## Key Achievements

Let me highlight what we successfully accomplished:

### Technical Achievements
✅ Successful on-device AI inference without internet connectivity
✅ Support for multiple model versions (full precision and quantized)
✅ Efficient preprocessing pipeline matching training process
✅ Memory-efficient image handling for various image sizes
✅ Smooth performance (inference under 300ms on average devices)

### User Experience Achievements
✅ Intuitive, modern Material Design interface
✅ Comprehensive onboarding for first-time users
✅ Multiple image input methods (gallery and camera)
✅ Professional results presentation with visual confidence indicators
✅ Result sharing for collaboration
✅ Persistent preferences for convenience

### Software Engineering Achievements
✅ Clean code architecture with separation of concerns
✅ Proper error handling and user feedback
✅ Backward compatibility (supports Android 7.0+)
✅ Efficient resource management
✅ Modular design for easy maintenance and updates

---

## Real-World Applications

This application has practical applications in:

**1. Textile Manufacturing**
- Quality control during production
- Fabric type verification
- Batch consistency checking

**2. Retail and Fashion**
- Quick fabric identification for buyers
- Inventory categorization
- Product authentication

**3. Supply Chain Management**
- Receiving verification
- Warehouse organization
- Supplier quality assurance

**4. Education and Training**
- Teaching fabric identification
- Training new quality inspectors
- Demonstrating AI applications in textiles

---

## Technical Specifications Summary

**Platform:** Android (API 24+)  
**Language:** Java  
**Architecture:** MVVM-like pattern with Fragments  
**ML Framework:** TensorFlow Lite 2.14.0  
**Model Input:** 224x224 RGB images  
**Model Output:** 5-class probability distribution  
**Inference Location:** On-device (no internet required)  
**App Size:** ~85MB (includes both models)  
**Minimum Requirements:** Android 7.0, 2GB RAM  

---

## Future Enhancements

While we've built a robust application, there are opportunities for future improvement:

**1. Expanded Model**
- Support for more fabric types beyond denim
- Multi-fabric classification in a single image
- Defect detection capabilities

**2. Performance Optimization**
- GPU acceleration for faster inference
- Neural Network API (NNAPI) integration
- Model optimization for specific devices

**3. Additional Features**
- History tracking of classified images
- Cloud sync for enterprise users
- Batch processing of multiple images
- PDF report generation

**4. Business Features**
- User accounts and authentication
- Team collaboration features
- Analytics dashboard
- API integration with inventory systems

---

## Conclusion

In conclusion, this project successfully demonstrates the practical application of machine learning in a mobile environment. We've created a complete, production-ready Android application that brings AI-powered fabric classification to the textile industry.

### What I Learned

Through this project, I gained hands-on experience with:
- Mobile application development for Android
- Integrating machine learning models into applications
- User interface design following Material Design principles
- Performance optimization and memory management
- Real-world problem-solving in software development

### Project Success Factors

Our success was built on:
1. **Clear division of responsibilities** - App development vs. model training
2. **Regular communication** - Ensuring model integration requirements were met
3. **Iterative development** - Testing and improving features incrementally
4. **User-centered design** - Focusing on usability and experience
5. **Technical rigor** - Proper testing and debugging

### Impact

This project showcases how AI can be democratized through mobile applications, making advanced technology accessible and practical for everyday use in industries like textile manufacturing.

The application is fully functional, has been tested on multiple devices, and is ready for deployment. It represents a complete software development lifecycle from requirements gathering through design, implementation, testing, and delivery.

---

## Thank You

Thank you for your attention. I'm happy to answer any questions about the development process, technical implementation, or any other aspect of the project.

**Questions I can address:**
- Technical architecture and design decisions
- Integration challenges and solutions
- User interface design choices
- Performance optimization techniques
- Future enhancement possibilities
- Deployment and distribution strategies

---

*Presentation prepared for Final Year Project Evaluation*  
*Denim Fabric Classification Application*  
*Built with Android, Java, and TensorFlow Lite*
