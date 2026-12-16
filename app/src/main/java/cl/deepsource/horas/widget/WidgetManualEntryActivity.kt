package cl.deepsource.horas.widget

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import cl.deepsource.horas.MainActivity
import cl.deepsource.horas.R
import cl.deepsource.horas.appContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Registro rápido desde el widget con la misma persistencia que el formulario de la app.
 * El formulario usa un diálogo propio de DeepSource, pero conserva la validación y el
 * método logHours del repositorio (historial local y sincronización con Spring Boot).
 */
class WidgetManualEntryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (appContainer().authRepository.currentUser.value == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val repository = appContainer().projectRepository
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        val project = DeepSourceAppWidget.selectedProject(
            this, widgetId, repository.projects.value, repository.currentProject.value?.id
        )
        val task = project?.let { p ->
            DeepSourceAppWidget.selectedTask(
                this, widgetId, repository.projectTasks.value.filter { it.projectId == p.id }
            )
        }
        if (project == null || task == null) {
            Toast.makeText(this, "Selecciona un proyecto y una tarea en el widget", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val content = LayoutInflater.from(this).inflate(R.layout.dialog_widget_manual_entry, null)
        val projectName = content.findViewById<TextView>(R.id.widget_dialog_project)
        val taskName = content.findViewById<TextView>(R.id.widget_dialog_task)
        val hours = content.findViewById<EditText>(R.id.widget_dialog_hours)
        val minutes = content.findViewById<EditText>(R.id.widget_dialog_minutes)
        val note = content.findViewById<EditText>(R.id.widget_dialog_note)
        val dateLabel = content.findViewById<TextView>(R.id.widget_dialog_date)
        val status = content.findViewById<TextView>(R.id.widget_dialog_status)
        val saveButton = content.findViewById<TextView>(R.id.widget_dialog_save)
        val cancelButton = content.findViewById<TextView>(R.id.widget_dialog_cancel)

        projectName.text = project.name
        taskName.text = "Tarea  ·  ${task.name}"
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val date = Calendar.getInstance()
        fun updateDateLabel() {
            dateLabel.text = "◷  ${formatter.format(date.time)}     ·     Cambiar fecha  ›"
        }
        updateDateLabel()
        dateLabel.setOnClickListener {
            DatePickerDialog(this, { _, year, month, day ->
                date.set(year, month, day, 0, 0, 0)
                date.set(Calendar.MILLISECOND, 0)
                updateDateLabel()
            }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH)).apply {
                datePicker.maxDate = System.currentTimeMillis()
            }.show()
        }

        val dialog = AlertDialog.Builder(this)
            .setView(content)
            .setOnCancelListener { finish() }
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val widthPixels = resources.displayMetrics.widthPixels
            val maxWidthPixels = (430 * resources.displayMetrics.density).toInt()
            dialog.window?.setLayout(
                minOf((widthPixels * 0.94f).toInt(), maxWidthPixels),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        cancelButton.setOnClickListener {
            dialog.dismiss()
            finish()
        }
        var sending = false
        fun showError(message: String) {
            status.visibility = View.VISIBLE
            status.text = message
        }
        saveButton.setOnClickListener {
            if (sending) return@setOnClickListener
            val h = hours.text.toString().toIntOrNull()
            val m = minutes.text.toString().toIntOrNull()
            val total = if (h != null && m != null) h * 60L + m else 0L
            val description = note.text.toString().trim()
            when {
                h == null || h !in 0..23 -> {
                    hours.error = "Introduce entre 0 y 23 horas"
                    showError("Revisa el número de horas")
                }
                m == null || m !in 0..59 -> {
                    minutes.error = "Introduce entre 0 y 59 minutos"
                    showError("Revisa el número de minutos")
                }
                total !in 1..1439 -> showError("El tiempo debe estar entre 1 minuto y 23 h 59 min")
                description.length > 300 -> {
                    note.error = "Máximo 300 caracteres"
                    showError("La descripción es demasiado larga")
                }
                date.timeInMillis > System.currentTimeMillis() -> showError("La fecha no puede estar en el futuro")
                else -> {
                    status.visibility = View.GONE
                    sending = true
                    saveButton.isEnabled = false
                    saveButton.alpha = 0.65f
                    saveButton.text = "Guardando…"
                    CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
                        val result = withContext(Dispatchers.IO) {
                            repository.logHours(
                                project.id, total, description, task.name,
                                "Programada", date.timeInMillis
                            )
                        }
                        result.onSuccess {
                            Toast.makeText(
                                this@WidgetManualEntryActivity,
                                "Horas guardadas en el historial", Toast.LENGTH_SHORT
                            ).show()
                            DeepSourceAppWidget.refreshAll(this@WidgetManualEntryActivity)
                            dialog.dismiss()
                            finish()
                        }.onFailure {
                            showError(it.message ?: "No se pudo guardar el registro")
                            sending = false
                            saveButton.isEnabled = true
                            saveButton.alpha = 1f
                            saveButton.text = "✓ Guardar horas"
                        }
                    }
                }
            }
        }
        dialog.show()
    }
}
