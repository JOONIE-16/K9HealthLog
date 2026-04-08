package com.yoonie.k9healthlog.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.yoonie.k9healthlog.R
import com.yoonie.k9healthlog.data.DatabaseHelper
import com.yoonie.k9healthlog.data.HealthEvent
import java.text.SimpleDateFormat
import java.util.*

class AddEditActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var existingId: Int = -1

    private lateinit var switchAlert: SwitchMaterial
    private lateinit var layoutAlertOptions: View
    private lateinit var etAlertAmount: TextInputEditText
    private lateinit var spAlertType: Spinner
    private lateinit var tvAlertSummary: TextView

    private val alertTypes = listOf(
        "en el momento",
        "minutos antes",
        "horas antes",
        "días antes",
        "semanas antes"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        db         = DatabaseHelper(this)
        existingId = intent.getIntExtra("event_id", -1)

        val etTitle       = findViewById<TextInputEditText>(R.id.etTitle)
        val etDescription = findViewById<TextInputEditText>(R.id.etDescription)
        val rgCategory    = findViewById<RadioGroup>(R.id.rgCategory)
        val spStatus      = findViewById<Spinner>(R.id.spStatus)
        val etDate        = findViewById<TextInputEditText>(R.id.etDate)

        switchAlert       = findViewById(R.id.switchAlert)
        layoutAlertOptions= findViewById(R.id.layoutAlertOptions)
        etAlertAmount     = findViewById(R.id.etAlertAmount)
        spAlertType       = findViewById(R.id.spAlertType)
        tvAlertSummary    = findViewById(R.id.tvAlertSummary)

        // ── Spinner status ────────────────────────────────
        val statusOptions = listOf("Activo", "En mejora", "Resuelto")
        spStatus.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, statusOptions)

        // ── Spinner tipo de alerta ────────────────────────
        spAlertType.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, alertTypes)
        spAlertType.setSelection(1) // "minutos antes" por default

        // ── Fecha default = hoy ───────────────────────────
        etDate.setText(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))

        // ── Switch muestra/oculta opciones ───────────────
        switchAlert.setOnCheckedChangeListener { _, isChecked ->
            layoutAlertOptions.visibility = if (isChecked) View.VISIBLE else View.GONE
            updateAlertSummary()
        }

        // ── Actualiza resumen al cambiar cantidad ─────────
        etAlertAmount.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { updateAlertSummary() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // ── Actualiza resumen al cambiar tipo ─────────────
        spAlertType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                updateAlertSummary()
                // Si es "en el momento" ocultamos el campo de cantidad
                etAlertAmount.visibility = if (pos == 0) View.GONE else View.VISIBLE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // ── Precargar si es edición ───────────────────────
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
            // Precargar alerta
            switchAlert.isChecked = event.alertEnabled
            layoutAlertOptions.visibility = if (event.alertEnabled) View.VISIBLE else View.GONE
            etAlertAmount.setText(event.alertAmount.toString())
            spAlertType.setSelection(alertTypes.indexOf(event.alertType).coerceAtLeast(0))
            updateAlertSummary()

            supportActionBar?.title = "Editar registro"
        }

        // ── Guardar ───────────────────────────────────────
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

            val alertEnabled = switchAlert.isChecked
            val alertType    = spAlertType.selectedItem.toString()
            val alertAmount  = etAlertAmount.text.toString().toIntOrNull() ?: 15

            val event = HealthEvent(
                id           = if (existingId != -1) existingId else 0,
                title        = title,
                description  = desc,
                category     = category,
                date         = date,
                status       = status,
                alertEnabled = alertEnabled,
                alertType    = alertType,
                alertAmount  = alertAmount
            )

            val savedId = if (existingId != -1) {
                db.updateEvent(event)
                existingId
            } else {
                db.insertEvent(event).toInt()
            }

            // ── Programar alarma ──────────────────────────
            if (alertEnabled) {
                scheduleAlert(savedId, title, date, alertType, alertAmount)
            } else {
                cancelAlert(savedId)
            }

            Toast.makeText(this, "Registro guardado ✅", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    // ── Calcula el tiempo de la alarma y la programa ──────
    private fun scheduleAlert(
        eventId: Int,
        title: String,
        date: String,
        alertType: String,
        alertAmount: Int
    ) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val eventDate = sdf.parse(date) ?: return

        // Usamos mediodía del día del evento como hora base
        val cal = Calendar.getInstance().apply {
            time = eventDate
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        val triggerMs = when (alertType) {
            "en el momento"  -> cal.timeInMillis
            "minutos antes"  -> cal.timeInMillis - alertAmount * 60 * 1000L
            "horas antes"    -> cal.timeInMillis - alertAmount * 60 * 60 * 1000L
            "días antes"     -> cal.timeInMillis - alertAmount * 24 * 60 * 60 * 1000L
            "semanas antes"  -> cal.timeInMillis - alertAmount * 7 * 24 * 60 * 60 * 1000L
            else             -> cal.timeInMillis
        }

        if (triggerMs <= System.currentTimeMillis()) {
            Toast.makeText(this, "⚠️ La fecha de alerta ya pasó", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, AlertReceiver::class.java).apply {
            putExtra(AlertReceiver.EXTRA_TITLE,   "🐾 $title")
            putExtra(AlertReceiver.EXTRA_MESSAGE, buildMessage(alertType, alertAmount))
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this, eventId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)

        Toast.makeText(this, "🔔 Alerta programada", Toast.LENGTH_SHORT).show()
    }

    private fun cancelAlert(eventId: Int) {
        val intent = Intent(this, AlertReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, eventId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        (getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
    }

    private fun updateAlertSummary() {
        if (!switchAlert.isChecked) return
        val amount = etAlertAmount.text.toString().toIntOrNull() ?: 15
        val type   = spAlertType.selectedItem?.toString() ?: "minutos antes"
        tvAlertSummary.text = buildMessage(type, amount)
    }

    private fun buildMessage(alertType: String, amount: Int): String {
        return when (alertType) {
            "en el momento" -> "Se notificará en el momento del evento"
            "minutos antes" -> "Se notificará $amount minuto(s) antes del evento"
            "horas antes"   -> "Se notificará $amount hora(s) antes del evento"
            "días antes"    -> "Se notificará $amount día(s) antes del evento"
            "semanas antes" -> "Se notificará $amount semana(s) antes del evento"
            else            -> ""
        }
    }
}