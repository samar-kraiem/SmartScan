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
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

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
        findViewById<Button>(R.id.btnCopy).setOnClickListener { copyText() }
        findViewById<Button>(R.id.btnShare).setOnClickListener { shareText() }
        findViewById<Button>(R.id.btnHistory).setOnClickListener { showHistory() }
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
        txtResult.text = "Extraction du texte..."
        try {
            val image = InputImage.fromFilePath(this, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    extractedText = visionText.text
                    txtResult.text = if (extractedText.isNotBlank()) {
                        extractedText
                    } else {
                        "Aucun texte détecté."
                    }
                }
                .addOnFailureListener { e ->
                    txtResult.text = "Erreur : ${e.message}"
                }
        } catch (e: Exception) {
            txtResult.text = "Erreur : ${e.message}"
        }
    }

    private fun summarizeText() {
        if (extractedText.isBlank()) {
            txtResult.text = "Scannez d'abord un document"
            return
        }
        txtResult.text = "Résumé en cours..."
        val source = extractedText

        thread {
            try {
                val summary = Summarizer.summarize(source)
                History.add(this, summary)
                runOnUiThread { txtResult.text = summary }
            } catch (e: Exception) {
                runOnUiThread { txtResult.text = "Erreur : ${e.message}" }
            }
        }
    }
    private fun copyText() {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("SmartScan", txtResult.text))
        Toast.makeText(this, "Texte copié", Toast.LENGTH_SHORT).show()
    }

    private fun shareText() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, txtResult.text.toString())
        }
        startActivity(Intent.createChooser(intent, "Partager avec"))
    }

    private fun showHistory() {
        val items = History.load(this)
        if (items.isEmpty()) {
            Toast.makeText(this, "Aucun résumé enregistré", Toast.LENGTH_SHORT).show()
            return
        }
        val titles = items.map { "${it.first} - ${it.second.take(30)}..." }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Historique")
            .setItems(titles) { _, index -> txtResult.text = items[index].second }
            .show()
    }
}