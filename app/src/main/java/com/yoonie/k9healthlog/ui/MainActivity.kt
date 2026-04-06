package com.yoonie.k9healthlog.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.yoonie.k9healthlog.R
import com.yoonie.k9healthlog.data.DatabaseHelper
import com.yoonie.k9healthlog.data.HealthEvent

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: HealthEventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        val recycler = findViewById<RecyclerView>(R.id.recyclerView)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = HealthEventAdapter(
            db.getAllEvents().toMutableList(),
            onEdit   = { event -> openAddEdit(event) },
            onDelete = { event -> confirmDelete(event) }
        )
        recycler.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            openAddEdit(null)
        }

        findViewById<Button>(R.id.btnAll).setOnClickListener {
            adapter.updateList(db.getAllEvents())
        }
        findViewById<Button>(R.id.btnMedico).setOnClickListener {
            adapter.updateList(db.getEventsByCategory("Médico"))
        }
        findViewById<Button>(R.id.btnDieta).setOnClickListener {
            adapter.updateList(db.getEventsByCategory("Dieta"))
        }
        findViewById<Button>(R.id.btnSintomas).setOnClickListener {
            adapter.updateList(db.getEventsByCategory("Síntomas"))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.updateList(db.getAllEvents())
    }

    private fun openAddEdit(event: HealthEvent?) {
        val intent = Intent(this, AddEditActivity::class.java)
        event?.let { intent.putExtra("event_id", it.id) }
        startActivity(intent)
    }

    private fun confirmDelete(event: HealthEvent) {
        AlertDialog.Builder(this)
            .setTitle("¿Eliminar registro?")
            .setMessage("\"${event.title}\" será eliminado permanentemente.")
            .setPositiveButton("Eliminar") { _, _ ->
                db.deleteEvent(event.id)
                adapter.updateList(db.getAllEvents())
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}