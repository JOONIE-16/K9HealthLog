package com.yoonie.k9healthlog.ui

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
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

    // Variables de la base de datos y control de edición
    private lateinit var db: DatabaseHelper
    private var existingId: Int = -1

    // Variables de la interfaz de usuario (UI)
    private lateinit var switchAlert: SwitchMaterial
    private lateinit var layoutAlertOptions: View
    private lateinit var etAlertAmount: TextInputEditText
    private lateinit var spAlertType: Spinner
    private lateinit var tvAlertSummary: TextView
    private lateinit var etTime: TextInputEditText // Añadido para la hora

    // Lista de opciones para el menú desplegable de alertas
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

        // Inicializamos la base de datos y verificamos si venimos a editar un evento existente
        db = DatabaseHelper(this)
        existingId = intent.getIntExtra("event_id", -1)

        // Vinculamos las vistas de XML con nuestras variables en Kotlin
        val etTitle       = findViewById<TextInputEditText>(R.id.etTitle)
        val etDescription = findViewById<TextInputEditText>(R.id.etDescription)
        val rgCategory    = findViewById<RadioGroup>(R.id.rgCategory)
        val spStatus      = findViewById<Spinner>(R.id.spStatus)
        val etDate        = findViewById<TextInputEditText>(R.id.etDate)
        etTime            = findViewById(R.id.etTime) // Vinculamos la nueva vista de hora

        switchAlert       = findViewById(R.id.switchAlert)
        layoutAlertOptions= findViewById(R.id.layoutAlertOptions)
        etAlertAmount     = findViewById(R.id.etAlertAmount)
        spAlertType       = findViewById(R.id.spAlertType)
        tvAlertSummary    = findViewById(R.id.tvAlertSummary)

        // ── 1. Configuración de Spinners (Menús desplegables) ───────
        val statusOptions = listOf("Activo", "En mejora", "Resuelto")
        spStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statusOptions)

        spAlertType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, alertTypes)
        spAlertType.setSelection(1) // Selecciona "minutos antes" por default

        // ── 2. Configuración de Fecha y Hora por defecto ────────────
        // Si es un registro nuevo, ponemos la fecha y hora actuales del sistema
        etDate.setText(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
        etTime.setText(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))

        // Eventos click para abrir los diálogos nativos de Android
        etDate.setOnClickListener { showDatePicker(etDate) }
        etTime.setOnClickListener { showTimePicker(etTime) }

        // ── 3. Lógica visual de la sección de Alertas ───────────────
        // Muestra u oculta las opciones de alerta dependiendo del switch
        switchAlert.setOnCheckedChangeListener { _, isChecked ->
            layoutAlertOptions.visibility = if (isChecked) View.VISIBLE else View.GONE
            updateAlertSummary()
        }

        // Escucha si el usuario cambia el número (ej. de 15 a 10) para actualizar el texto de resumen
        etAlertAmount.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { updateAlertSummary() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Escucha si el usuario cambia el tipo (ej. "minutos" a "horas") para actualizar el resumen
        spAlertType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                updateAlertSummary()
                // Si elige "en el momento", ocultamos el campo numérico porque no se necesita
                etAlertAmount.visibility = if (pos == 0) View.GONE else View.VISIBLE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // ── 4. Precarga de datos (Modo Edición) ─────────────────────
        // Si existingId no es -1, significa que hicimos clic en un registro viejo y queremos editarlo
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

            // Precargamos la configuración de su alerta
            switchAlert.isChecked = event.alertEnabled
            layoutAlertOptions.visibility = if (event.alertEnabled) View.VISIBLE else View.GONE
            etAlertAmount.setText(event.alertAmount.toString())
            spAlertType.setSelection(alertTypes.indexOf(event.alertType).coerceAtLeast(0))
            updateAlertSummary()

            supportActionBar?.title = "Editar registro"
        }

        // ── 5. Botón de Guardar (La Magia) ──────────────────────────
        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val title  = etTitle.text.toString().trim()
            val desc   = etDescription.text.toString().trim()
            val date   = etDate.text.toString().trim()
            val time   = etTime.text.toString().trim() // Sacamos la hora para la alarma
            val status = spStatus.selectedItem.toString()

            val category = when (rgCategory.checkedRadioButtonId) {
                R.id.rbMedico   -> "Médico"
                R.id.rbDieta    -> "Dieta"
                R.id.rbSintomas -> "Síntomas"
                else -> {
                    Toast.makeText(this, "Selecciona una categoría", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener // Detiene el guardado si no hay categoría
                }
            }

            if (title.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Título, fecha y hora son requeridos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val alertEnabled = switchAlert.isChecked
            val alertType    = spAlertType.selectedItem.toString()
            val alertAmount  = etAlertAmount.text.toString().toIntOrNull() ?: 15

            // Empaquetamos los datos en nuestro modelo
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

            // AQUÍ ES DONDE SE GUARDA EN SQLITE:
            val savedId = if (existingId != -1) {
                db.updateEvent(event) // Actualiza si ya existía
                existingId
            } else {
                db.insertEvent(event).toInt() // Crea uno nuevo
            }

            // ── 6. Lógica de programación de la Alarma ──────────────
            if (alertEnabled) {
                // AQUÍ ESTÁ LA CORRECCIÓN: Le pasamos 'desc' en lugar de omitirlo
                scheduleAlert(savedId, title, desc, date, time, alertType, alertAmount)
            } else {
                cancelAlert(savedId) // Si apagó el switch, matamos la alarma previa
            }

            Toast.makeText(this, "Registro guardado ✅", Toast.LENGTH_SHORT).show()
            finish() // Cierra esta pantalla y regresa al inicio
        }
    }

    // ── FUNCIONES AUXILIARES ─────────────────────────────────────────

    // Lanza el calendario nativo de Android
    private fun showDatePicker(etDate: TextInputEditText) {
        val cal = Calendar.getInstance()
        val picker = DatePickerDialog(this, { _, year, month, day ->
            val formattedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)
            etDate.setText(formattedDate)
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        picker.show()
    }

    // Lanza el relojito nativo de Android
    private fun showTimePicker(etTime: TextInputEditText) {
        val cal = Calendar.getInstance()
        val picker = TimePickerDialog(this, { _, hour, minute ->
            val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
            etTime.setText(formattedTime)
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true) // 'true' es para usar formato 24hrs
        picker.show()
    }

    // Calcula los milisegundos exactos y le avisa al sistema operativo que despierte a la app
    private fun scheduleAlert(
        eventId: Int,
        title: String,
        description: String, // AQUÍ RECIBIMOS LA DESCRIPCIÓN
        date: String,
        time: String, // Recibimos la hora
        alertType: String,
        alertAmount: Int
    ) {
        // Juntamos fecha y hora en un solo texto (ej: "2026-04-08 14:30")
        val dateTimeString = "$date $time"
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val eventDate = sdf.parse(dateTimeString) ?: return

        // Configuramos el calendario con ese momento exacto
        val cal = Calendar.getInstance().apply {
            this.time = eventDate
        }

        // Restamos el tiempo según lo que el usuario eligió en el spinner
        val triggerMs = when (alertType) {
            "en el momento"  -> cal.timeInMillis
            "minutos antes"  -> cal.timeInMillis - alertAmount * 60 * 1000L
            "horas antes"    -> cal.timeInMillis - alertAmount * 60 * 60 * 1000L
            "días antes"     -> cal.timeInMillis - alertAmount * 24 * 60 * 60 * 1000L
            "semanas antes"  -> cal.timeInMillis - alertAmount * 7 * 24 * 60 * 60 * 1000L
            else             -> cal.timeInMillis
        }

        // Validación: No podemos programar una alarma en el pasado
        if (triggerMs <= System.currentTimeMillis()) {
            Toast.makeText(this, "⚠️ La fecha/hora de alerta ya pasó", Toast.LENGTH_SHORT).show()
            return
        }

        // Preparamos el "mensaje" que viajará hacia nuestro AlertReceiver
        val intent = Intent(this, AlertReceiver::class.java).apply {
            putExtra(AlertReceiver.EXTRA_TITLE,   "🐾 $title")
            // AQUÍ INYECTAMOS LA DESCRIPCIÓN REAL DEL EVENTO A LA NOTIFICACIÓN
            val finalMessage = description.ifBlank { "Tienes un evento programado" }
            putExtra(AlertReceiver.EXTRA_MESSAGE, finalMessage)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this, eventId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Inyectamos la alarma en el sistema de Android
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)

        Toast.makeText(this, "🔔 Alerta programada", Toast.LENGTH_SHORT).show()
    }

    // Mata una alarma si el usuario decide desactivarla
    private fun cancelAlert(eventId: Int) {
        val intent = Intent(this, AlertReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, eventId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        (getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
    }

    // Actualiza el texto gris chiquito que resume cuándo sonará la alarma
    private fun updateAlertSummary() {
        if (!switchAlert.isChecked) return
        val amount = etAlertAmount.text.toString().toIntOrNull() ?: 15
        val type   = spAlertType.selectedItem?.toString() ?: "minutos antes"
        tvAlertSummary.text = buildMessage(type, amount)
    }

    // Construye el texto en lenguaje humano para el resumen en la pantalla (ya no va a la notificación)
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