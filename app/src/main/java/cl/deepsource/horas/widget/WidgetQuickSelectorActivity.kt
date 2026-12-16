package cl.deepsource.horas.widget

import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import cl.deepsource.horas.MainActivity
import cl.deepsource.horas.appContainer

/** Selección de proyecto y tarea también disponible cuando el widget está compacto. */
class WidgetQuickSelectorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (appContainer().authRepository.currentUser.value == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        val repo = appContainer().projectRepository
        val projects = repo.projects.value
        if (projects.isEmpty()) {
            Toast.makeText(this, "Primero crea un proyecto en DeepSource", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Selecciona un proyecto")
            .setItems(projects.map { it.name }.toTypedArray()) { _, index ->
                val project = projects[index]
                val prefs = DeepSourceAppWidget.widgetPrefs(this)
                prefs.edit().putString("project_$widgetId", project.id)
                    .remove("task_$widgetId").apply()
                val tasks = repo.projectTasks.value.filter { it.projectId == project.id }
                if (tasks.isEmpty()) {
                    DeepSourceAppWidget.refreshAll(this)
                    Toast.makeText(this, "No hay tareas en este proyecto", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("Selecciona una tarea")
                        .setItems(tasks.map { it.name }.toTypedArray()) { _, taskIndex ->
                            prefs.edit().putString("task_$widgetId", tasks[taskIndex].id).apply()
                            DeepSourceAppWidget.refreshAll(this)
                            finish()
                        }
                        .setNegativeButton("Cancelar") { _, _ ->
                            DeepSourceAppWidget.refreshAll(this)
                            finish()
                        }
                        .setOnCancelListener {
                            DeepSourceAppWidget.refreshAll(this)
                            finish()
                        }
                        .show()
                }
            }
            .setNegativeButton("Cancelar") { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .show()
    }
}
