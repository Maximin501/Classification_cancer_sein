// Déclare le package
package com.example.classification_cancer_sein

// Imports nécessaires
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.*

// Activité principale
class MainActivity : BaseActivity() {

    // UI
    private lateinit var imageView: ImageView
    private lateinit var buttonSelect: Button
    private lateinit var buttonCamera: Button
    private lateinit var buttonAbout: Button
    private lateinit var buttonSettings: Button
    private lateinit var textResult: TextView
    private lateinit var progressBar: ProgressBar

    // Classification
    private lateinit var classifier: Classifier

    // Gestion photo prise par caméra native
    private lateinit var photoUri: Uri
    private lateinit var outputDirectory: File

    // Constantes
    private val IMAGE_SIZE = 299
    private val SELECT_IMAGE = 1
    private val REQUEST_CAMERA = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Charge le layout XML
        setContentView(R.layout.activity_main)

        // Associe les vues
        imageView = findViewById(R.id.imageView)
        buttonSelect = findViewById(R.id.buttonSelect)
        buttonCamera = findViewById(R.id.buttonCamera)
        textResult = findViewById(R.id.textResult)
        progressBar = findViewById(R.id.progressBar)

        // Initialise le classifieur
        classifier = Classifier(assets, "model.tflite")

        // Prépare le répertoire de sortie pour les photos
        outputDirectory = getOutputDirectory()

        // Vérifie permissions
        if (!allPermissionsGranted()) {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }

        // Bouton : sélectionner une image de la galerie
        buttonSelect.setOnClickListener {
            if (checkAndRequestPermissions()) {
                val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                startActivityForResult(intent, SELECT_IMAGE)
            }
        }

        // Bouton : ouvrir caméra native
        buttonCamera.setOnClickListener {
            if (checkAndRequestPermissions()) {
                val photoFile = File(outputDirectory, "photo_${System.currentTimeMillis()}.jpg")
                photoUri = FileProvider.getUriForFile(this, "$packageName.provider", photoFile)

                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                    putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
                }
                startActivityForResult(intent, REQUEST_CAMERA)
            }
        }
        buttonAbout = findViewById(R.id.buttonAbout)
        buttonSettings = findViewById(R.id.buttonSettings)

        buttonAbout.setOnClickListener {
            // Ouvre un écran À propos simple
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }

        buttonSettings.setOnClickListener {
            // Ouvre l'écran Paramètres
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    // Gère les résultats : image galerie ou photo caméra native
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            SELECT_IMAGE -> {
                data?.data?.let { uri ->
                    val bitmap = BitmapFactory.decodeStream(contentResolver.openInputStream(uri))
                    imageView.setImageBitmap(bitmap)
                    classifyImage(bitmap)
                }
            }
            REQUEST_CAMERA -> {
                val bitmap = BitmapFactory.decodeStream(contentResolver.openInputStream(photoUri))
                imageView.setImageBitmap(bitmap)
                classifyImage(bitmap)
            }
        }
    }

    // Classifier l'image avec TFLite
    private fun classifyImage(bitmap: Bitmap?) {
        bitmap?.let {
            val resized = Bitmap.createScaledBitmap(it, IMAGE_SIZE, IMAGE_SIZE, true)
            val input = bitmapToByteBuffer(resized)

            showLoading(true)
            val prediction = classifier.predict(input)
            showLoading(false)

            val result = if (prediction[0] > prediction[1]) getString(R.string.benign) else getString(R.string.malignant)
            textResult.text = "${getString(R.string.text_result)}  : $result"
        } ?: Toast.makeText(this, "Erreur de chargement de l'image", Toast.LENGTH_SHORT).show()
    }

    // Convertit Bitmap en ByteBuffer normalisé
    private fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(IMAGE_SIZE * IMAGE_SIZE * 3 * 4)
        buffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(IMAGE_SIZE * IMAGE_SIZE)
        bitmap.getPixels(pixels, 0, IMAGE_SIZE, 0, 0, IMAGE_SIZE, IMAGE_SIZE)

        for (pixel in pixels) {
            buffer.putFloat((pixel shr 16 and 0xFF) / 255f)
            buffer.putFloat((pixel shr 8 and 0xFF) / 255f)
            buffer.putFloat((pixel and 0xFF) / 255f)
        }
        return buffer
    }

    // Affiche ou cache le ProgressBar
    private fun showLoading(visible: Boolean) {
        progressBar.visibility = if (visible) View.VISIBLE else View.GONE
    }

    // Répertoire de sortie pour sauvegarder les photos
    private fun getOutputDirectory(): File {
        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, "CameraApp").apply { mkdirs() }
        }
        return mediaDir?.takeIf { it.exists() } ?: filesDir
    }

    // Vérifie si toutes les permissions sont accordées
    private fun allPermissionsGranted(): Boolean {
        return REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    // Vérifie et demande les permissions manquantes
    private fun checkAndRequestPermissions(): Boolean {
        val needed = REQUIRED_PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        return if (needed.isEmpty()) true
        else {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), REQUEST_CODE_PERMISSIONS)
            false
        }
    }

    // Résultat de la demande de permissions
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (!allPermissionsGranted()) {
            Toast.makeText(this, "Permissions non accordées", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val REQUEST_CODE_PERMISSIONS = 10

        // Permissions nécessaires
        private val REQUIRED_PERMISSIONS = mutableListOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ).apply {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }.toTypedArray()
    }
}
