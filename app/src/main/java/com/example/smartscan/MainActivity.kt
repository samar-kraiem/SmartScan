package com.example.smartscan

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var txtResult: TextView
    private var extractedText = ""

    // Reçoit le résultat quand le scanner se ferme
    private val scanLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val scan = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            val uri = scan?.pages?.firstOrNull()?.imageUri
            if (uri != null) extractText(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        txtResult = findViewById(R.id.txtResult)
        findViewById<Button>(R.id.btnScan).setOnClickListener { startScan() }
        findViewById<Button>(R.id.btnSummary).setOnClickListener { summarizeText() }
    }

    // Ouvre le scanner (caméra ou galerie)
    private fun startScan() {
        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(1)
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()

        GmsDocumentScanning.getClient(options)
            .getStartScanIntent(this)
            .addOnSuccessListener { sender ->
                scanLauncher.launch(IntentSenderRequest.Builder(sender).build())
            }
            .addOnFailureListener { txtResult.text = "Erreur : ${it.message}" }
    }

    // Lit le texte contenu dans l'image
    private fun extractText(uri: Uri) {
        val image = InputImage.fromFilePath(this, uri)
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .process(image)
            .addOnSuccessListener {
                extractedText = it.text
                txtResult.text = it.text.ifBlank { "Aucun texte détecté" }
            }
            .addOnFailureListener { txtResult.text = "Erreur : ${it.message}" }
    }
    private fun summarizeText() {
        if (extractedText.isBlank()) {
            txtResult.text = "Scannez d'abord un document"
            return
        }
        txtResult.text = "Résumé en cours..."
        val source = extractedText

        // L'appel réseau doit se faire hors de l'écran principal
        thread {
            val message = try {
                Summarizer.summarize(source)
            } catch (e: Exception) {
                "Erreur : ${e.message}"
            }
            runOnUiThread { txtResult.text = message }
        }
    }
}