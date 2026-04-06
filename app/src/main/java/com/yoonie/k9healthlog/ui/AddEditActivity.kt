package com.yoonie.k9healthlog.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.yoonie.k9healthlog.R
import com.yoonie.k9healthlog.data.DatabaseHelper
import com.yoonie.k9healthlog.data.HealthEvent
import java.time.LocalDate

class AddEditActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var existingId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        db = DatabaseHelper(this)
        existingId = intent.getIntExtra("event_id", -1)

        val etTitle       = findViewById<TextInputEditText>(R.id.etTitle)
        val etDescription = findViewById<TextInputEditText>(R.id.etDescription)
        val rgCategory    = findViewById<RadioGroup>(R.id.rgCategory)
        val spStatus      = findViewById<Spinner>(R.id.spStatus)
        val etDate        = findViewById<TextInputEditText>(R.id.etDate)

        val statusOptions = listOf("Activo", "En mejora", "Resuelto")
        spStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statusOptions)

        etDate.setText(LocalDate.now().toString())

        if (existingId != -1) {
            val event = db.getAllEvents().first { it.id == existingId }
            etTitle.setText(event.title)
            etDescription.setText(event.description)
            etDate.setText(event.date)
            spStatus.setSelection(statusOptions.indexOf(event.status))
            when (event.category) {
                "Médico"   -> rgCategory.check(R.id.rbMedico)
                "Dieta"    -> rgCategory.check(R.id.rbDieta)
                "Síntomas" -> rgCategory.check(R.id.rbSintomas)
            }
            supportActionBar?.title = "Editar registro"
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val title  = etTitle.text.toString().trim()
            val desc   = etDescription.text.toString().trim()
            val date   = etDate.text.toString().trim()
            val status = spStatus.selectedItem.toString()

            val category = when (rgCategory.checkedRadioButtonId) {
                R.id.rbMedico   -> "Médico"
                R.id.rbDieta    -> "Dieta"
                R.id.rbSintomas -> "Síntomas"
                else -> {
                    Toast.makeText(this, "Selecciona una categoría", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            if (title.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Título y fecha son requeridos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val event = HealthEvent(
                id          = if (existingId != -1) existingId else 0,
                title       = title,
                description = desc,
                category    = category,
                date        = date,
                status      = status
            )

            if (existingId != -1) db.updateEvent(event) else db.insertEvent(event)
            Toast.makeText(this, "Registro guardado ✅", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}