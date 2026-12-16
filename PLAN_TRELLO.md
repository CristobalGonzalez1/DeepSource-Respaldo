# DeepSource — Plan de trabajo y seguimiento

**Proyecto:** DeepSource · Desarrollo de Aplicaciones Móviles (DSY1105)  
**Institución:** Duoc UC · Ingeniería en Informática  
**Versión del proyecto:** V26 · 16 de diciembre de 2026  
**Repositorio:** https://github.com/CristobalGonzalez1/DeepSource-Respaldo

## 1. Objetivo general

Desarrollar una aplicación Android para la administración de proyectos, tareas y tiempos de trabajo mediante Kotlin, Jetpack Compose y arquitectura MVVM, incorporando persistencia local, comunicación REST con Spring Boot, recursos nativos, pruebas automatizadas y un APK de distribución firmado.

El seguimiento contempla diseño, desarrollo móvil, integración, pruebas y entrega técnica.

## 2. Equipo de trabajo

| Integrante | Responsabilidad |
|---|---|
| **Felipe Galarce** | Diseño de la interfaz, propuestas de funcionalidad y preparación de archivos base. |
| **Valentina Saavedra** | Pruebas unitarias, evaluación de lógica y reportes de cobertura con JaCoCo. |
| **Fernando Guajardo** | Validación de funcionalidades, pruebas de navegación y organización del proyecto. |
| **Cristóbal González** | Desarrollo de microservicios Spring Boot e integración de APIs. |

## 3. Organización del tablero

| Lista de Trello | Propósito |
|---|---|
| **Pendiente** | Requisitos y mejoras identificadas antes de su implementación. |
| **En desarrollo** | Tareas con cambios activos de código o diseño. |
| **En pruebas** | Funcionalidades construidas que se encuentran en validación. |
| **Finalizado** | Actividades que cumplen el criterio funcional y cuentan con evidencia. |
| **Entrega EFT** | Documentación, capturas, resultados de pruebas, APK y presentación final. |

**Etiquetas utilizadas para clasificar el trabajo:** Android/Compose, Diseño UI, Proyectos y tareas, Backend/API, Widget, Seguridad, Recursos nativos, QA/Testing, Documentación y Entrega.

## 4. Desarrollo de la aplicación Android

### 4.1 Autenticación, sesión y perfil

**Tarjeta:** `[Autenticación] Inicio y cierre de sesión`

- Acceso mediante las cuentas locales disponibles.
- Persistencia del usuario autenticado durante la navegación.
- Cierre de sesión con retorno a la pantalla de ingreso.
- Actualización del widget según el estado de sesión.
- **Criterio de aceptación:** el usuario puede ingresar, navegar, cerrar sesión e ingresar nuevamente sin perder datos de perfil guardados.

**Tarjeta:** `[Perfil] Información y actualización del usuario`

- Visualización del nombre, correo y tipo de cuenta.
- Edición y guardado del nombre visible.
- Actualización del contador de proyectos.
- Navegación a configuración y cierre de sesión.
- **Criterio de aceptación:** el nombre actualizado se conserva después de cerrar y volver a iniciar sesión.
- **Validación:** comprobada en un dispositivo Android.

**Tarjeta:** `[Seguridad] Código de recuperación de contraseña`

- Generación local del código de recuperación.
- Verificación de contraseña al generar el código.
- Restablecimiento de contraseña desde la pantalla de recuperación.
- Inicio de sesión con la contraseña nueva.
- Uso de PBKDF2-HMAC-SHA256 para el almacenamiento de hashes.
- **Criterio de aceptación:** generar código, salir de sesión, establecer contraseña nueva y volver a ingresar.
- **Validación:** flujo completo comprobado en la versión V26.

### 4.2 Proyectos y tareas

**Tarjeta:** `[Proyectos] Administración de proyectos`

- Creación, consulta, modificación y eliminación de proyectos.
- Selección del proyecto actual.
- Actualización de la información mostrada en la interfaz.
- **Criterio de aceptación:** los cambios son visibles en Android y consultables mediante `/api/projects`.

**Tarjeta:** `[Tareas] Gestión de tareas por proyecto`

- Creación y administración de tareas vinculadas a un proyecto.
- Duración estimada y selección de tareas.
- Persistencia de cambios y uso desde el cronómetro.
- **Criterio de aceptación:** la tarea seleccionada se corresponde con el proyecto y aparece en `/api/tasks`.

### 4.3 Registro de tiempo

**Tarjeta:** `[Cronómetro] Control del tiempo de trabajo`

- Iniciar una tarea previamente seleccionada.
- Pausar, reanudar y finalizar el cronómetro.
- Extender el tiempo estimado en 30 minutos.
- Mantener el contador en cero cuando no existe tarea activa.
- **Criterio de aceptación:** los cambios de estado del cronómetro se reflejan correctamente en la interfaz y el registro se confirma al finalizar.

**Tarjeta:** `[Registro] Ingreso manual de horas`

- Selección de proyecto y tarea.
- Ingreso de fecha, duración y observaciones.
- Validación de los campos.
- Confirmación y almacenamiento del registro.
- **Criterio de aceptación:** el registro aparece en el historial y se comprueba mediante `/api/hours`.

**Tarjeta:** `[Historial] Consulta y gestión de registros`

- Visualización del historial de horas.
- Agrupación y consulta por proyecto.
- Edición y eliminación cuando corresponde.
- Recuperación de registros sincronizados.
- **Criterio de aceptación:** los registros mostrados coinciden con las operaciones realizadas en la aplicación y el servicio REST.

### 4.4 Interfaz de usuario

**Tarjeta:** `[UI] Identidad visual DeepSource`

- Logotipo integrado en carga, inicio, navegación, perfil e ícono de aplicación.
- Uso de colores azul oscuro, violeta y cian.
- Adaptación de los recursos gráficos a los formatos Android.
- **Criterio de aceptación:** textos legibles, logotipo sin recortes y diseño consistente en distintas pantallas.

**Tarjeta:** `[UI] Rediseño de Mi perfil`

- Información del usuario agrupada en tarjetas.
- Botones de guardar, recuperar contraseña, configurar y cerrar sesión.
- Interfaz desplazable para tamaños de pantalla diferentes.
- **Criterio de aceptación:** los componentes mantienen sus acciones y el resultado de guardar datos se refleja en la interfaz.

## 5. Microservicios y APIs

**Tarjeta:** `[Backend] Servicio de proyectos y tareas`

- Backend independiente mediante Spring Boot y Spring Data JPA.
- Persistencia de prueba en H2.
- Endpoints GET, POST, PUT y DELETE sobre `/api/projects` y `/api/tasks`.
- Puerto de servicio: `8081`.
- **Criterio de aceptación:** los endpoints responden y los cambios realizados desde la aplicación pueden verificarse mediante JSON.

**Tarjeta:** `[Backend] Servicio de registro de horas`

- Gestión de registros mediante API REST y base H2.
- Métodos CRUD sobre `/api/hours`.
- Puerto de servicio: `8082`.
- Identificación de registros para reintentos con `clientId`.
- **Criterio de aceptación:** creación, consulta, modificación y eliminación verificables en la API.

**Tarjeta:** `[Integración] Sincronización de Android con Spring Boot`

- Comunicación HTTP mediante Retrofit y Gson.
- Conexión a servicios de proyectos y horas.
- Transformación de datos con `HoursSyncMapper`.
- Validación de resultados desde Android y PowerShell.
- **Criterio de aceptación:** un cambio generado en el dispositivo tiene correspondencia con la información devuelta por los servicios.

**Tarjeta:** `[API externa] Consulta de feriados en Chile`

- Consumo de la API pública Roison.
- Consulta de feriados según fecha seleccionada.
- Visualización del resultado en el formulario de registro.
- **Criterio de aceptación:** el 18/09/2026 muestra Independencia Nacional y las fechas sin feriado presentan el estado correspondiente.
- **Validación:** funcionalidad comprobada en Android.

## 6. Widget y funcionalidades nativas

**Tarjeta:** `[Widget] Cronómetro y registro rápido`

- Vista compacta para la pantalla principal del dispositivo.
- Pestañas Cronómetro y Registrar con indicador verde del modo activo.
- Selección de proyectos y tareas.
- Inicio, pausa y reanudación del cronómetro.
- Registro de horas y acceso a la aplicación.
- **Criterio de aceptación:** el contenido coincide con la pestaña activa, las acciones mantienen sus funciones y el contador no avanza sin tarea iniciada.

**Tarjeta:** `[Widget] Persistencia de sesión y estado`

- Restauración de las pestañas después del inicio de sesión.
- Comportamiento correcto al cerrar sesión.
- Revisión de estados iniciado, pausado y detenido.
- Adaptación del contenido al tamaño del widget.
- **Criterio de aceptación:** el widget conserva sus controles y muestra el estado actual después de cambios de sesión.

**Tarjeta:** `[Recursos nativos] Cámara y archivos`

- Captura de imágenes mediante funciones del dispositivo.
- Selección de archivos desde Android.
- Asociación de evidencias a registros.
- **Criterio de aceptación:** la evidencia seleccionada queda vinculada al registro local y puede volver a consultarse.

**Tarjeta:** `[Recursos nativos] Notificaciones y alarmas`

- Configuración de permisos de notificaciones.
- Avisos relacionados con los tiempos de trabajo.
- Comportamiento sujeto a las restricciones de Android.
- **Criterio de aceptación:** los avisos se muestran cuando los permisos y condiciones del sistema lo permiten.

## 7. Calidad, pruebas y validación

**Tarjeta:** `[Testing] Pruebas unitarias Android`

- Ejecución de JUnit con `:app:testDebugUnitTest`.
- Verificación de lógica de cronómetro, registro, proyectos, tareas y recuperación.
- **Criterio de aceptación:** ejecución de la suite sin pruebas fallidas.

**Tarjeta:** `[Testing] Cobertura JaCoCo`

- Ejecución de `:app:verifyBusinessLogic80`.
- Revisión del informe de cobertura de reglas de negocio.
- **Resultado registrado:** 95 % de instrucciones y 85 % de ramas sobre el subconjunto medido.
- **Criterio de aceptación:** cobertura documentada con indicación explícita de las clases incluidas en el cálculo.

**Tarjeta:** `[Testing] Pruebas de los microservicios`

- Ejecución de `mvn clean verify` en ambos proyectos Spring Boot.
- Pruebas de controladores, persistencia e idempotencia.
- **Criterio de aceptación:** compilación y pruebas terminadas correctamente en ambos servicios.

**Tarjeta:** `[QA] Pruebas integrales en dispositivo Android`

- Inicio/cierre de sesión y actualización de perfil.
- Creación y edición de proyectos, tareas y horas.
- Inicio, pausa y cierre de cronómetro.
- Registro por widget, permisos y funcionamiento nativo.
- **Criterio de aceptación:** resultados coherentes entre interfaz, almacenamiento local y backend.

## 8. Versión release y entrega

**Tarjeta:** `[Release] Generación y firma del APK`

- Configuración de la variante `release`.
- Creación de keystore local y alias de firma.
- Generación del archivo `app-release.apk`.
- **Criterio de aceptación:** APK release generado y verificable con `apksigner`.
- **Evidencia obtenida:** archivo release de aproximadamente 12 MB, certificado RSA de 2048 bits y esquema v2 verificado.

**Tarjeta:** `[Release] Correspondencia del APK con el código V26`

- Verificación de versión y proyecto utilizado en la compilación.
- Generación del release desde el repositorio actualizado.
- Confirmación de la firma con la misma clave privada.
- **Criterio de aceptación:** el APK final entregado se puede asociar al código fuente V26. La firma digital, por sí sola, no acredita esta correspondencia.

**Tarjeta:** `[Documentación] README y planificación`

- Descripción funcional y técnica de DeepSource.
- Instrucciones de ejecución Android y backend.
- Arquitectura, APIs, pruebas, equipo y limitaciones.
- Registro de actividades en Trello.
- **Criterio de aceptación:** documentación coherente con la versión V26 publicada en GitHub.

**Tarjeta:** `[Entrega] Publicación del proyecto en GitHub`

- Subida de código Android y microservicios.
- Inclusión del README y plan de trabajo.
- Exclusión de `.jks`, claves, bases locales y carpetas de compilación.
- Revisión del historial de commits desde GitHub Desktop.
- **Criterio de aceptación:** repositorio descargable, con estructura completa y sin secretos privados.

## 9. Evidencias técnicas del proyecto

| Área | Evidencia de validación |
|---|---|
| Proyectos y tareas | Operaciones Android y consultas a los endpoints de proyectos/tareas. |
| Registros de horas | CRUD realizado y comprobado en `/api/hours`. |
| Feriados Roison | Independencia Nacional mostrado para el 18 de septiembre de 2026. |
| Perfil | Nombre editado y conservado después de volver a iniciar sesión. |
| Recuperación | Código generado, contraseña restablecida e ingreso con la nueva contraseña. |
| Pruebas Android | Ejecución JUnit y reporte JaCoCo de lógica de negocio. |
| Microservicios | Ejecución y pruebas Maven, más respuestas REST verificadas. |
| Firma digital | `apksigner` confirma una firma válida mediante el esquema v2. |
| Widget | Capturas de desarrollo y correcciones de estados, pestañas y cronómetro. |

## 10. Criterios de cierre del proyecto

La entrega técnica reúne el código Android, los dos microservicios, el historial de versiones en GitHub, la documentación del funcionamiento, los resultados de pruebas y un APK release firmado. El control final de las tareas se realiza con los registros del tablero Trello y con los resultados de compilación y ejecución.

La autenticación local, el almacenamiento H2 de prueba y los archivos adjuntos conservados únicamente en el dispositivo forman parte del alcance académico de la aplicación.
