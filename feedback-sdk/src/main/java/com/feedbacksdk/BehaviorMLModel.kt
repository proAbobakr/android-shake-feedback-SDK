package com.feedbacksdk

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * ML Model wrapper for behavior prediction using TensorFlow Lite
 *
 * This class allows you to integrate a trained TensorFlow Lite model to predict
 * user frustration or blocker probability based on behavior patterns.
 *
 * Example model inputs could be:
 * - Number of input failures in last N minutes
 * - Time spent on current screen
 * - Number of screen revisits
 * - Touch event frequency
 * - Navigation patterns
 *
 * The model should output a probability score (0.0 to 1.0) indicating
 * likelihood of user experiencing a blocker.
 */
class BehaviorMLModel(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var isModelLoaded = false

    companion object {
        private const val TAG = "BehaviorMLModel"

        // Default input/output sizes (adjust based on your model)
        private const val INPUT_SIZE = 10
        private const val OUTPUT_SIZE = 1
    }

    /**
     * Load a TensorFlow Lite model from assets
     *
     * @param modelFileName Name of the .tflite file in the assets folder
     * @return true if model loaded successfully, false otherwise
     */
    fun loadModel(modelFileName: String): Boolean {
        return try {
            val modelBuffer = loadModelFile(modelFileName)
            interpreter = Interpreter(modelBuffer)
            isModelLoaded = true
            Log.d(TAG, "Model loaded successfully: $modelFileName")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error loading model: ${e.message}", e)
            isModelLoaded = false
            false
        }
    }

    /**
     * Load model file from assets
     */
    private fun loadModelFile(modelFileName: String): MappedByteBuffer {
        val assetFileDescriptor = context.assets.openFd(modelFileName)
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    /**
     * Predict frustration probability based on behavior features
     *
     * @param features Array of behavior features (must match model input size)
     *                 Example: [inputFailures, screenTime, visits, touchEvents, ...]
     * @return Probability score from 0.0 (not frustrated) to 1.0 (highly frustrated)
     */
    fun predict(features: FloatArray): Float {
        if (!isModelLoaded || interpreter == null) {
            Log.w(TAG, "Model not loaded, cannot make prediction")
            return 0f
        }

        if (features.size != INPUT_SIZE) {
            Log.w(TAG, "Feature size mismatch. Expected $INPUT_SIZE, got ${features.size}")
            return 0f
        }

        return try {
            // Prepare input buffer
            val inputBuffer = ByteBuffer.allocateDirect(INPUT_SIZE * 4).apply {
                order(ByteOrder.nativeOrder())
                features.forEach { putFloat(it) }
                rewind()
            }

            // Prepare output buffer
            val outputBuffer = ByteBuffer.allocateDirect(OUTPUT_SIZE * 4).apply {
                order(ByteOrder.nativeOrder())
            }

            // Run inference
            interpreter?.run(inputBuffer, outputBuffer)

            // Get prediction
            outputBuffer.rewind()
            val prediction = outputBuffer.float

            Log.d(TAG, "Prediction: $prediction")
            prediction
        } catch (e: Exception) {
            Log.e(TAG, "Error during prediction: ${e.message}", e)
            0f
        }
    }

    /**
     * Predict using BehaviorInsights directly
     * This converts insights into feature vector for the model
     *
     * @param insights BehaviorInsights from BehaviorDetector
     * @param additionalFeatures Optional additional features to include
     * @return Probability score from 0.0 to 1.0
     */
    fun predictFromInsights(
        insights: BehaviorInsights,
        additionalFeatures: FloatArray = floatArrayOf()
    ): Float {
        // Convert insights to feature vector
        // This is a simple example - you should customize based on your model's requirements
        val features = floatArrayOf(
            insights.totalInputFailures.toFloat(),
            insights.totalScreensVisited.toFloat(),
            // Add more features as needed
            0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f
        )

        // Normalize features if needed (0-1 range is common for neural networks)
        val normalizedFeatures = normalizeFeatures(features)

        return predict(normalizedFeatures)
    }

    /**
     * Normalize features to 0-1 range
     * Adjust normalization based on your expected ranges
     */
    private fun normalizeFeatures(features: FloatArray): FloatArray {
        return floatArrayOf(
            (features[0] / 10f).coerceIn(0f, 1f), // Input failures (max 10)
            (features[1] / 20f).coerceIn(0f, 1f), // Screen visits (max 20)
            features[2],
            features[3],
            features[4],
            features[5],
            features[6],
            features[7],
            features[8],
            features[9]
        )
    }

    /**
     * Check if prediction indicates user is experiencing a blocker
     *
     * @param probability Probability from predict() method
     * @param threshold Threshold above which to consider user blocked (default 0.7)
     * @return true if user is likely experiencing a blocker
     */
    fun isUserBlocked(probability: Float, threshold: Float = 0.7f): Boolean {
        return probability >= threshold
    }

    /**
     * Clean up resources
     */
    fun close() {
        try {
            interpreter?.close()
            interpreter = null
            isModelLoaded = false
            Log.d(TAG, "Model closed")
        } catch (e: Exception) {
            Log.e(TAG, "Error closing model: ${e.message}", e)
        }
    }
}

/**
 * Builder class for creating feature vectors from various behavior metrics
 */
class BehaviorFeatureBuilder {
    private val features = mutableListOf<Float>()

    fun addInputFailures(count: Int) = apply {
        features.add(count.toFloat())
    }

    fun addScreenTime(milliseconds: Long) = apply {
        // Normalize to minutes
        features.add((milliseconds / 60000f))
    }

    fun addScreenVisits(count: Int) = apply {
        features.add(count.toFloat())
    }

    fun addTouchEventFrequency(eventsPerMinute: Float) = apply {
        features.add(eventsPerMinute)
    }

    fun addIdleTime(milliseconds: Long) = apply {
        features.add((milliseconds / 60000f))
    }

    fun addCustomFeature(value: Float) = apply {
        features.add(value)
    }

    fun build(targetSize: Int = 10): FloatArray {
        // Pad with zeros if needed
        while (features.size < targetSize) {
            features.add(0f)
        }

        // Truncate if too large
        return features.take(targetSize).toFloatArray()
    }
}
