# Debugging Guide

## Common Issues and Solutions

### Model Loading Failures
1. **Symptom**: "Failed to load model" error
2. **Check**:
   - Model files in assets folder
   - Correct filenames
   - File integrity
3. **Solution**: Re-add model files to assets

### Image Selection Not Working
1. **Symptom**: Gallery doesn't open
2. **Check**:
   - Permissions granted
   - Intent handling
   - Android version compatibility
3. **Solution**: Verify permission handling code

### Slow Classification
1. **Symptom**: Long processing time
2. **Check**:
   - Model size (use quantized)
   - Device specifications
   - Background processes
3. **Solution**: Use best_model_quant.tflite

## Debugging Steps

### Enable Logging
1. Open Logcat in Android Studio
2. Filter by "TensorFlowLiteHelper"
3. Observe detailed initialization logs

### Test Models
1. Try both models separately
2. Compare execution times
3. Verify accuracy consistency

### Performance Monitoring
1. Check memory usage
2. Monitor CPU utilization
3. Profile inference time