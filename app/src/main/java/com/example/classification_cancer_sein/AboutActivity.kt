package com.example.classification_cancer_sein

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AboutActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_about)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialiser les vues
        val imageProfile = findViewById<ImageView>(R.id.imageProfile)
        val textName = findViewById<TextView>(R.id.textName)
        val textStudent = findViewById<TextView>(R.id.textStudent)
        val textContactInfo = findViewById<TextView>(R.id.textContactInfo)
        val textAppDescription = findViewById<TextView>(R.id.textAppDescription)

        val buttonLinkedIn = findViewById<Button>(R.id.buttonLinkedIn)
        val buttonGitHub = findViewById<Button>(R.id.buttonGitHub)
        val buttonKaggle = findViewById<Button>(R.id.buttonKaggle)
        val buttonPortfolio = findViewById<Button>(R.id.buttonPortfolio)
        val buttonYouTube = findViewById<Button>(R.id.buttonYouTube)
        val buttonEmail = findViewById<Button>(R.id.buttonEmail)
        val buttonInstagram = findViewById<Button>(R.id.buttonInstagram)
        val buttonTwitter = findViewById<Button>(R.id.buttonTwitter)
        val buttonFacebook = findViewById<Button>(R.id.buttonFacebook)
        val buttonWhatsApp = findViewById<Button>(R.id.buttonWhatsApp)
        val buttonBack = findViewById<Button>(R.id.buttonBack)

        // Remplir les informations
        textName.text = "VITASOA Mahefa Maximin"
        textStudent.text =
            "🎓 Étudiant en M2 Image et Interaction\nUniversité de Toamasina, Madagascar"

        textContactInfo.text =
            "📍 Toamasina, Madagascar\n📧 vitasoam@gmail.com\n📞 +261 34 16 460 96"

        textAppDescription.text =
            "🩺 Application de classification du cancer du sein\n\n" +
                    "Cette application utilise l'intelligence artificielle pour aider à " +
                    "la détection précoce des tumeurs bénignes et malignes."

        // Actions des boutons
        buttonLinkedIn.setOnClickListener {
            openUrl("https://www.linkedin.com/in/mahefa-maximin-vitasoa-30184222a/")
        }

        buttonGitHub.setOnClickListener {
            openUrl("https://github.com/Maximin501")
        }

        buttonKaggle.setOnClickListener {
            openUrl("https://www.kaggle.com/mahefamaximin")
        }

        buttonPortfolio.setOnClickListener {
            openUrl("https://vitasoa-mahefa-maximin.netlify.app/")
        }

        buttonYouTube.setOnClickListener {
            openUrl("https://www.youtube.com/@mahefamaximin1446")
        }

        buttonEmail.setOnClickListener {
            sendEmail("vitasoam@gmail.com")
        }

        buttonInstagram.setOnClickListener {
            openUrl("https://www.instagram.com/maximinmahefa/")
        }

        buttonTwitter.setOnClickListener {
            openUrl("https://x.com/MahefaMaximin")
        }

        buttonFacebook.setOnClickListener {
            openUrl("https://www.facebook.com/MaximinMahefa/")
        }

        buttonWhatsApp.setOnClickListener {
            openWhatsApp("+261341646096")
        }

        buttonBack.setOnClickListener { finish() }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "Impossible d'ouvrir le lien", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendEmail(email: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Contact depuis l'application")
        }
        startActivity(Intent.createChooser(intent, "Envoyer un email"))
    }

    private fun openWhatsApp(phoneNumber: String) {
        try {
            val url = "https://wa.me/${phoneNumber.replace("+", "")}"
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp non installé", Toast.LENGTH_SHORT).show()
        }
    }
}
