package com.example.pharmacy.gallery

import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.ImageUtils

class MainActivity : AppCompatActivity() {
    private val repo by lazy { PeopleRepo(this) }
    private val name by lazy { EditText(this).apply { hint = "Name" } }
    private val note by lazy { EditText(this).apply { hint = Policy.ID_LABEL } }
    private val out by lazy { label("Enrol someone, then identify with another photo.") }

    private val pickForEnrol = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult
        val who = name.text.toString().ifBlank { "Unnamed" }
        val extra = note.text.toString()
        work { repo.enrol(who, extra, decode(uri)) }
    }

    private val pickForIdentify = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult
        work { repo.whoIs(decode(uri)) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            screen(
                label("Prescription pickup"), name, note,
                button("Enrol from a photo") { pickForEnrol.launch("image/*") },
                button("Who is this?") { pickForIdentify.launch("image/*") },
                button("Clear gallery") { work { "removed ${repo.clear()}" } },
                out,
            )
        )
    }

    private fun decode(uri: Uri) = ImageUtils.decodeUri(this, uri)

    /** Engine calls never run on the UI thread. */
    private fun work(block: () -> String) {
        out.text = "Working..."
        FaceEngine.worker.execute {
            val text = block()
            runOnUiThread { out.text = "$text  (gallery: ${repo.count()})" }
        }
    }
}
