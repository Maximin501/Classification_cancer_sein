package com.example.classification_cancer_sein

import android.content.res.AssetManager
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.nio.ByteBuffer

class Classifier(assetManager: AssetManager, modelPath: String) {
    private var interpreter: Interpreter

    init {
        val model = loadModel(assetManager, modelPath)
        interpreter = Interpreter(model)
    }

    // Charge le modèle TFLite depuis les assets
    private fun loadModel(assetManager: AssetManager, path: String): MappedByteBuffer {
        val fileDescriptor = assetManager.openFd(path)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
    }

    // Prédit la classe de l'image (benin ou malin)
    fun predict(input: ByteBuffer): FloatArray {
        val output = Array(1) { FloatArray(2) } // 2 classes
        interpreter.run(input, output)
        return output[0]
    }
}
