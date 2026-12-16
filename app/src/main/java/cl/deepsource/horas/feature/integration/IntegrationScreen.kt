package cl.deepsource.horas.feature.integration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.deepsource.horas.appContainer
import java.time.Instant
import java.time.ZoneId
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.deepsource.horas.data.remote.*
import kotlinx.coroutines.launch

/** Dedicated EP4 real-backend screen; independent of the original offline timer/widget. */
@Composable fun IntegrationScreen(onBack: () -> Unit) {
 val scope = rememberCoroutineScope()
 val localRepository = LocalContext.current.appContainer().projectRepository
 val localProjects by localRepository.projects.collectAsStateWithLifecycle()
 val localTasks by localRepository.projectTasks.collectAsStateWithLifecycle()
 val localLogs by localRepository.timeLogs.collectAsStateWithLifecycle()
 var projects by remember { mutableStateOf<List<RemoteProject>>(emptyList()) }
 var tasks by remember { mutableStateOf<List<RemoteTask>>(emptyList()) }
 var hours by remember { mutableStateOf<List<RemoteHours>>(emptyList()) }
 var holidays by remember { mutableStateOf<List<Holiday>>(emptyList()) }
 var status by remember { mutableStateOf("Consultando servicios...") }
 var projectName by remember { mutableStateOf("") }
 var taskName by remember { mutableStateOf("") }
 var duration by remember { mutableStateOf("60") }
 var date by remember { mutableStateOf("2026-11-26") }
 var chosenId by remember { mutableStateOf<Long?>(null) }
 suspend fun refresh() {
  projects = RemoteApi.projects.projects()
  tasks = RemoteApi.projects.tasks()
  hours = RemoteApi.hours.hours()
  if (chosenId == null || projects.none { it.id == chosenId }) chosenId = projects.firstOrNull()?.id
 }
 fun run(action: suspend () -> Unit) { scope.launch { try { action(); status = "Operación correcta"; refresh() } catch (ex: Exception) { status = "Error de conexión: ${ex.message}" } } }
 LaunchedEffect(Unit) { try { refresh(); status = "Servicios conectados" } catch (ex: Exception) { status = "Backend no disponible: ${ex.message}" } }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
  Text("DeepSource · Integración EP4", style = MaterialTheme.typography.titleLarge)
  OutlinedButton(onClick=onBack) { Text("Volver a Perfil") }
  Text(status)
  // One-way, idempotent import from existing offline repository. Local features remain intact.
  Button(onClick={run {
    var remoteProjects = RemoteApi.projects.projects()
    val ids = mutableMapOf<String, Long>()
    for (local in localProjects) {
      val existing = remoteProjects.firstOrNull { it.clientId == local.id }
      val remote = existing ?: RemoteApi.projects.addProject(RemoteProject(name=local.name, description=local.description, clientId=local.id))
      remote.id?.let { ids[local.id] = it }
      if (existing == null) remoteProjects = remoteProjects + remote
    }
    val remoteTasks = RemoteApi.projects.tasks()
    for (local in localTasks) {
      val id=ids[local.projectId] ?: continue
      if (remoteTasks.none { it.clientId == local.id }) {
        RemoteApi.projects.addTask(RemoteTask(projectId=id,name=local.name, clientId=local.id))
      }
    }
    val remoteLogs=RemoteApi.hours.hours()
    for (local in localLogs) {
      val id=ids[local.projectId] ?: continue
      if (remoteLogs.none { it.clientId == local.id }) {
        val day=Instant.ofEpochMilli(local.timestampEpochMs).atZone(ZoneId.systemDefault()).toLocalDate().toString()
        RemoteApi.hours.addHours(RemoteHours(projectId=id,taskName=local.taskName,durationMinutes=local.durationMinutes,workedOn=day,note=local.note,clientId=local.id))
      }
    }
  }}) { Text("Enviar mis proyectos, tareas y horas al backend") }
  Text("La copia es unidireccional: tus datos locales no se borran.")
  Text("Proyectos en Spring Boot", style = MaterialTheme.typography.titleMedium)
  OutlinedTextField(projectName,{projectName=it}, label={Text("Nombre proyecto")}, modifier=Modifier.fillMaxWidth())
  Button(onClick={run { if (projectName.isNotBlank()) RemoteApi.projects.addProject(RemoteProject(name=projectName)); projectName="" }}) { Text("Crear proyecto remoto") }
  projects.forEach { project ->
   Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
    TextButton(onClick={chosenId=project.id}, modifier=Modifier.weight(1f)) { Text((if(chosenId==project.id) "✓ " else "")+project.name) }
    TextButton(onClick={run { project.id?.let { RemoteApi.projects.updateProject(it,project.copy(name=project.name+" (editado)")) } }}) { Text("Editar") }
    TextButton(onClick={run { project.id?.let { RemoteApi.projects.deleteProject(it) } }}) { Text("Borrar") }
   }
  }
  HorizontalDivider()
  Text("Tareas del proyecto seleccionado", style=MaterialTheme.typography.titleMedium)
  OutlinedTextField(taskName,{taskName=it},label={Text("Nueva tarea")},modifier=Modifier.fillMaxWidth())
  Button(onClick={run { val p=chosenId ?: error("Selecciona proyecto"); if(taskName.isNotBlank()) RemoteApi.projects.addTask(RemoteTask(projectId=p,name=taskName)); taskName="" }}) {Text("Crear tarea remota")}
  tasks.filter { it.projectId==chosenId }.forEach { task ->
   Row { Text(task.name,Modifier.weight(1f)); TextButton(onClick={run { task.id?.let { RemoteApi.projects.updateTask(it,task.copy(status="DONE")) } }}) {Text("Completar")}; TextButton(onClick={run {task.id?.let {RemoteApi.projects.deleteTask(it)} }}) {Text("Borrar")} }
  }
  HorizontalDivider()
  Text("Registrar horas en microservicio", style=MaterialTheme.typography.titleMedium)
  OutlinedTextField(duration,{duration=it},label={Text("Minutos trabajados")})
  OutlinedTextField(date,{date=it},label={Text("Fecha AAAA-MM-DD")})
  Button(onClick={run { val p=chosenId?:error("Selecciona proyecto"); val min=duration.toLongOrNull()?.takeIf{it>0}?:error("Minutos inválidos"); require(Regex("\\d{4}-\\d{2}-\\d{2}").matches(date)); RemoteApi.hours.addHours(RemoteHours(projectId=p,taskName=taskName.ifBlank { "Registro manual" }, durationMinutes=min,workedOn=date)) }}) {Text("Guardar horas remotas")}
  hours.filter { it.projectId==chosenId }.forEach { h ->
   Row { Text("${h.workedOn}: ${h.durationMinutes} min",Modifier.weight(1f)); TextButton(onClick={run {h.id?.let{ RemoteApi.hours.updateHours(it,h.copy(durationMinutes=h.durationMinutes+15))}}}){Text("+15")};TextButton(onClick={run {h.id?.let{RemoteApi.hours.deleteHours(it)}}}){Text("Borrar")} }
  }
  HorizontalDivider()
  Text("API externa de feriados (Chile)",style=MaterialTheme.typography.titleMedium)
  Button(onClick={scope.launch { try { holidays=RemoteApi.holidays.list().data.filter { it.date?.startsWith("2026-")==true };status="Feriados cargados" } catch(e:Exception) { status="API externa no disponible: ${e.message}" } }}) {Text("Consultar feriados 2026")}
  holidays.take(8).forEach { Text("${it.date ?: "?"} · ${it.title ?: "Feriado"}") }
 }
}
