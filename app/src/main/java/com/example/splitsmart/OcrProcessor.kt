@file:OptIn(androidx.camera.core.ExperimentalGetImage::class)

package com.example.splitsmart

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

object OcrProcessor {

    @Suppress("UnsafeOptInUsageError") // ✅ THIS FIXES THE RED ERROR
    @OptIn(ExperimentalGetImage::class)
    fun processImage(image: ImageProxy, onResult: (String) -> Unit) {

        val mediaImage = image.image ?: run {
            image.close()
            return
        }

        val inputImage =
            InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)

        val recognizer =
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(inputImage)
            .addOnSuccessListener {
                onResult(it.text)
                image.close()
            }
            .addOnFailureListener {
                image.close()
            }
    }
}
