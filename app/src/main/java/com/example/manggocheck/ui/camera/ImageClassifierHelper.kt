package com.example.manggocheck.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * Runs the six-class ManggoCheck image model.
 *
 * Input: RGB float32, 150 x 150, values normalized to [0, 1].
 */
class ImageClassifierHelper(context: Context) : AutoCloseable {

    private val interpreter: Interpreter =
        Interpreter(loadModelFile(context.applicationContext))

    fun classify(bitmap: Bitmap): ClassificationResult {
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)

        try {
            val inputBuffer = ByteBuffer
                .allocateDirect(BATCH_SIZE * INPUT_SIZE * INPUT_SIZE * CHANNELS * FLOAT_BYTES)
                .order(ByteOrder.nativeOrder())

            for (y in 0 until INPUT_SIZE) {
                for (x in 0 until INPUT_SIZE) {
                    val pixel = resizedBitmap.getPixel(x, y)
                    inputBuffer.putFloat(Color.red(pixel) / 255.0f)
                    inputBuffer.putFloat(Color.green(pixel) / 255.0f)
                    inputBuffer.putFloat(Color.blue(pixel) / 255.0f)
                }
            }
            inputBuffer.rewind()

            val output = Array(BATCH_SIZE) { FloatArray(LABELS.size) }
            interpreter.run(inputBuffer, output)

            val probabilities = output[0]
            if (probabilities.any { !it.isFinite() }) {
                throw IllegalStateException("Model menghasilkan nilai prediksi yang tidak valid.")
            }

            val classIndex = probabilities.indices.maxByOrNull { probabilities[it] }
                ?: throw IllegalStateException("Model tidak menghasilkan kelas prediksi.")

            return ClassificationResult(
                classIndex = classIndex,
                label = LABELS[classIndex],
                confidence = probabilities[classIndex]
            )
        } finally {
            if (resizedBitmap !== bitmap) {
                resizedBitmap.recycle()
            }
        }
    }

    override fun close() {
        interpreter.close()
    }

    data class ClassificationResult(
        val classIndex: Int,
        val label: String,
        val confidence: Float
    ) {
        val isMango: Boolean
            get() = classIndex == MANGO_HEALTHY_INDEX || classIndex == MANGO_UNHEALTHY_INDEX

        val isHealthyMango: Boolean
            get() = classIndex == MANGO_HEALTHY_INDEX

        val isUnhealthyMango: Boolean
            get() = classIndex == MANGO_UNHEALTHY_INDEX
    }

    companion object {
        private const val MODEL_FILE = "model_FIX_95.tflite"
        private const val INPUT_SIZE = 150
        private const val CHANNELS = 3
        private const val BATCH_SIZE = 1
        private const val FLOAT_BYTES = 4

        private const val MANGO_HEALTHY_INDEX = 2
        private const val MANGO_UNHEALTHY_INDEX = 3

        // Keep this order identical to the model's training class order.
        private val LABELS = listOf(
            "apple healthy",
            "apple non healthy",
            "mango healthy",
            "mango non healthy",
            "orange healthy",
            "orange non healthy"
        )

        private fun loadModelFile(context: Context): MappedByteBuffer {
            context.assets.openFd(MODEL_FILE).use { assetFileDescriptor ->
                FileInputStream(assetFileDescriptor.fileDescriptor).channel.use { fileChannel ->
                    return fileChannel.map(
                        FileChannel.MapMode.READ_ONLY,
                        assetFileDescriptor.startOffset,
                        assetFileDescriptor.declaredLength
                    )
                }
            }
        }
    }
}
