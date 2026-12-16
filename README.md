# DeepSource — Gestión de proyectos, tareas y registro de horas

**Aplicación Android | Kotlin · Jetpack Compose · MVVM · Spring Boot**  
**Duoc UC — Ingeniería en Informática | DSY1105, Desarrollo de Aplicaciones Móviles**  
**Versión:** 1.26-RecoverySigning · **Fecha:** 16 de diciembre de 2026

[Repositorio oficial](https://github.com/CristobalGonzalez1/DeepSource-Respaldo.git) · [Plan de trabajo](PLAN_TRELLO.md)

**Estado del proyecto:** prototipo académico Android funcional con servicios REST Spring Boot y almacenamiento local. La autenticación es local y los servicios no están destinados a despliegue multiusuario público.

## 1. ¿Qué es DeepSource?

DeepSource permite organizar proyectos y tareas, controlar el tiempo dedicado a ellas y consultar un historial de horas. Combina una aplicación Android con un widget de acceso rápido y dos microservicios Spring Boot para gestionar proyectos, tareas y registros.

**Flujo habitual:** iniciar sesión → seleccionar un proyecto y una tarea → usar el cronómetro o registrar tiempo manualmente → consultar el historial → comprobar la sincronización en el servicio REST.

### Funcionalidades principales

| Módulo | Funcionalidad | Persistencia / integración |
|---|---|---|
| Inicio y proyectos | Ver, crear, editar y seleccionar proyectos y tareas; duración estimada | Repositorio local + `projects-service` |
| Cronómetro | Iniciar, pausar, reanudar, extender 30 min y finalizar | Estado local y registro de horas al confirmar |
| Registro manual | Indicar proyecto, tarea, fecha, horas/minutos y observación | Repositorio local + `hours-service` |
| Historial | Consultar horas registradas y filtrar por proyecto | Datos locales y recuperación de registros remotos compatibles |
| Widget | Alternar Cronómetro / Registrar, seleccionar tarea y guardar horas | Mismo repositorio de la app; actualizaciones por `RemoteViews` |
| Evidencias | Capturar fotografías y elegir archivos con el sistema Android | Archivos privados locales; no se suben al backend |
| Perfil | Cambiar nombre visible, mostrar rol/correo y cerrar sesión | Autenticación y perfil locales |
| Recuperación | Generar un código local y restablecer una contraseña | Credenciales locales; no se envían códigos por correo |
| Configuración | Notificaciones, permisos y ajustes disponibles | Recursos nativos Android |
| Feriados en Chile | Consultar la API pública Roison desde el registro de horas | HTTPS / Retrofit; requiere conexión externa |

La navegación administrativa depende del rol local asignado al usuario. **No debe interpretarse como autorización robusta en el backend.**

## 2. Tecnologías y arquitectura

| Capa | Tecnologías |
|---|---|
| Android | Kotlin, Jetpack Compose, Android SDK 35, `minSdk 26` |
| Arquitectura móvil | MVVM, ViewModel, StateFlow, corrutinas |
| Persistencia local | SharedPreferences y almacenamiento privado de la aplicación |
| HTTP | Retrofit, Gson, JSON |
| Servicios | Java, Spring Boot, Spring Data JPA |
| Base de datos de los servicios | H2 persistente para pruebas y demostración |
| Calidad | JUnit, pruebas Spring/MockMvc, JaCoCo |
| Gestión del proyecto | Git/GitHub y Trello |

```text
        Android (Jetpack Compose)          Widget (RemoteViews)
                 |                                  |
                 +----------- Acciones ------------+
                                    |
                           ViewModel / Repository
                                    |
                  +-----------------+-----------------+
                  |                                   |
          Datos y sesión locales                Retrofit + Gson
                                                      |
                                  +-------------------+-----------------+
                                  |                                     |
                        projects-service                        hours-service
                         localhost:8081                          localhost:8082
                                  |                                     |
                               JPA / H2                              JPA / H2

             API externa Roison (feriados) → cliente Retrofit → pantalla Android
```

**Ejemplo de sincronización de horas:** al registrar tiempo, la app valida los datos, crea el registro local, adapta su representación con `HoursSyncMapper` y realiza la operación REST en `hours-service`. El identificador de cliente (`clientId`) ayuda a reconocer reintentos. **Que el registro figure localmente no implica que el servidor lo haya recibido:** debe comprobarse mediante `/api/hours`.

## 3. Organización del proyecto

```text
DeepSource/
├── app/
│   ├── build.gradle.kts               # Configuración Android y firma release
│   └── src/
│       ├── main/java/cl/deepsource/horas/
│       │   ├── feature/               # Inicio, perfil, autenticación y flujos
│       │   ├── data/                  # Repositorios, Retrofit y sincronización
│       │   ├── domain/logic/          # Reglas de negocio
│       │   ├── widget/                # Widget y acciones rápidas
│       │   └── navigation/            # Navegación
│       └── test/                      # Pruebas unitarias
├── backend/
│   ├── projects-service/              # API de proyectos y tareas
│   └── hours-service/                 # API de registros de horas
├── scripts/                            # Utilidades de pruebas y firma
├── docs/                               # Casos de prueba y evidencias técnicas
├── README.md
└── PLAN_TRELLO.md
```

Puntos de entrada útiles:

- `app/src/main/java/cl/deepsource/horas/feature/profile/ProfileScreen.kt`: perfil y recuperación.
- `app/src/main/java/cl/deepsource/horas/feature/auth/data/FakeAuthRepository.kt`: autenticación local de demostración.
- `app/src/main/java/cl/deepsource/horas/feature/auth/domain/PasswordHashing.kt`: derivación de contraseñas.
- `app/src/main/java/cl/deepsource/horas/widget/DeepSourceAppWidget.kt`: renderizado y acciones del widget.
- `app/src/main/java/cl/deepsource/horas/data/repository/LocalProjectRepository.kt`: gestión local y sincronización.
- `app/src/main/java/cl/deepsource/horas/data/remote/RemoteApi.kt`: interfaces de red.
- `app/src/main/java/cl/deepsource/horas/data/remote/HoursSyncMapper.kt`: transformación de registros.

## 4. Instalación y ejecución

### Requisitos

- Android Studio y Android SDK 35.
- Dispositivo Android 8.0 (API 26) o superior, o emulador compatible.
- JDK compatible con la configuración Gradle del proyecto; para los microservicios, JDK 17 o superior.
- Maven para ejecutar Spring Boot.
- Para probar los microservicios desde el teléfono: conexión de red o cable USB con ADB.

### Aplicación Android

1. Descomprimir el proyecto y abrir **la carpeta raíz de V26** en Android Studio (**File → Open**).
2. Esperar a que termine Gradle Sync y seleccionar un emulador o dispositivo.
3. Compilar desde *Run Anything* (doble `Ctrl`):

```text
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

4. Ejecutar la configuración `app`.

El proyecto utiliza la versión de Gradle configurada en Android Studio cuando no se dispone del wrapper ejecutable.

### Microservicios (en dos terminales independientes)

**Terminal 1**

```powershell
cd backend/projects-service
mvn spring-boot:run
```

**Terminal 2**

```powershell
cd backend/hours-service
mvn spring-boot:run
```

Comprobación desde el PC:

```powershell
Invoke-RestMethod http://localhost:8081/api/projects
Invoke-RestMethod http://localhost:8081/api/tasks
Invoke-RestMethod http://localhost:8082/api/hours
```

### Conectar Android con Spring Boot

Para emulador Android, los valores por defecto de la app son:

```properties
API_BASE_URL=http://10.0.2.2:8081/
HOURS_BASE_URL=http://10.0.2.2:8082/
```

Para el **Motorola conectado mediante USB**, en PowerShell:

```powershell
adb devices
adb reverse tcp:8081 tcp:8081
adb reverse tcp:8082 tcp:8082
```

La dirección usada por la app debe corresponder a la configuración de red efectiva. `adb reverse` permite que `localhost` en el teléfono se redirija al PC; **no convierte automáticamente `10.0.2.2` en una dirección válida para un teléfono físico**. Para usar reenvío ADB, configurar las URLs de la app apuntando a `http://127.0.0.1:8081/` y `http://127.0.0.1:8082/`, respectivamente, o usar la IP local del PC si ambos dispositivos están en la misma red.

Puedes especificar URLs mediante propiedades Gradle `API_BASE_URL` y `HOURS_BASE_URL`. No expongas los servicios de prueba públicamente sin autenticación y controles de seguridad.

## 5. API REST

| Microservicio | Método | Endpoint | Propósito |
|---|---|---|---|
| Proyectos (`:8081`) | GET / POST | `/api/projects` | Listar y crear proyectos |
| Proyectos (`:8081`) | GET / PUT / DELETE | `/api/projects/{id}` | Operaciones sobre un proyecto |
| Proyectos (`:8081`) | GET / POST | `/api/tasks` | Listar y crear tareas |
| Proyectos (`:8081`) | GET / PUT / DELETE | `/api/tasks/{id}` | Operaciones sobre una tarea |
| Horas (`:8082`) | GET / POST | `/api/hours` | Listar y crear registros |
| Horas (`:8082`) | GET / PUT / DELETE | `/api/hours/{id}` | Consultar, modificar y eliminar un registro |

**Validación de integración:** se comprobaron operaciones CRUD de horas desde Android y los endpoints REST. La verificación consiste en comparar cada cambio de la aplicación con la respuesta JSON de `/api/hours`, con los dos microservicios en ejecución.

## 6. API externa: feriados chilenos

DeepSource utiliza el servicio [Roison](https://api.roison.cl/feriados.json) para consultar feriados de Chile durante el registro manual de horas.

**Evidencia de prueba funcional:** la pantalla mostró correctamente «Independencia Nacional» para el **18 de septiembre de 2026**, mientras que para otra fecha sin feriado indicó que no había resultados. Esta integración se verificó en el flujo Android posterior a V15; no debe dejarse documentada como «solo declarada».

La consulta depende de Internet y de la disponibilidad de la API externa.

## 7. Perfil, cuentas y recuperación

- Las cuentas, sesiones y permisos de rol son **locales al dispositivo** en este prototipo.
- El nombre visible puede modificarse y el equipo comprobó que se conserva tras cerrar e iniciar sesión nuevamente.
- La recuperación local permite generar un código desde **Mi perfil**, cerrar sesión y establecer una nueva contraseña en **Recuperar contraseña**.
- En V26 se corrigió el fallo Android `Could not generate secret key`: `PasswordHashing.kt` usa PBKDF2-HMAC-SHA256 compatible con los hashes previamente almacenados.
- El código se guarda/utiliza localmente; **no se envía por correo**. Generar uno nuevo invalida el anterior y no está previsto para cuentas de Google.
- **Validación en dispositivo:** generación del código, cierre de sesión, cambio de contraseña e inicio de sesión con la clave nueva.

Si modificaste la contraseña de una cuenta de demostración, deja de aplicar su clave inicial. No publiques códigos de recuperación reales, credenciales personales ni copias de la base local.

## 8. Pruebas y cobertura

### Android

```text
gradle :app:testDebugUnitTest --rerun-tasks --no-build-cache
gradle :app:verifyBusinessLogic80 --rerun-tasks --no-build-cache
```

Reportes JaCoCo dentro de `app/build/reports/jacoco/`, según las tareas configuradas en la versión local.

**Cobertura observada:** 95 % de instrucciones y 85 % de ramas sobre el conjunto específico de reglas de negocio seleccionado en la ejecución de pruebas. La cobertura corresponde a ese alcance, no a todas las clases Android, repositorios, Retrofit y pantallas Compose.

### Backend

En cada microservicio:

```powershell
mvn clean verify
```

La cobertura y los resultados de los servicios backend son independientes de los resultados Android.

### Comprobaciones manuales relevantes

| Prueba | Evidencia que debe conservarse | Situación conocida |
|---|---|---|
| Proyectos y tareas | Interfaz Android + respuesta `/api/projects` y `/api/tasks` | Probado en el entorno del equipo |
| CRUD de horas | Crear, consultar, editar y eliminar + JSON REST | Probado en el entorno del equipo |
| API Roison | Fecha y feriado mostrado en la interfaz | Probado en Android |
| Actualizar nombre | Nombre antes y después de reiniciar sesión | Confirmado en el dispositivo |
| Recuperación local | Código → restablecer → iniciar sesión | Confirmado en V26 en el dispositivo |
| Widget | Capturas de modos, tiempo, selector y registro | Requiere comprobar los casos finales en el dispositivo |
| APK release | Archivo `app-release.apk` + `apksigner` | Firma válida verificada; **procedencia V26 aún no confirmada** |

## 9. APK firmado (release)

DeepSource permite configurar firma release con variables de entorno:

```text
DEEPSOURCE_KEYSTORE_PATH
DEEPSOURCE_STORE_PASSWORD
DEEPSOURCE_KEY_ALIAS
DEEPSOURCE_KEY_PASSWORD
```

**Método recomendado:** Android Studio → **Build → Generate Signed Bundle / APK → APK** → seleccionar el archivo `.jks` → variante **release** → **Create**.

Para verificar un archivo generado:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --verbose --print-certs ".\app\release\app-release.apk"
```

Adaptar la versión de Build Tools y la ruta del APK según la instalación.

**Verificación de firma:** `apksigner` informó `Verifies`, una firma RSA de 2048 bits y `Verified using v2 scheme: true` en un APK de 12 MB. **Trazabilidad del APK:** la verificación de firma se realizó sobre un APK generado en `DeepSource_MVVM_MATERIAL_V5`. La versión del código contenida en ese archivo no quedó acreditada únicamente con la firma. El APK final del repositorio debe construirse desde el código V26 y firmarse con la misma clave privada.

La clave `.jks` debe mantenerse fuera del repositorio, con respaldo seguro. Un release firmado con otra clave no actualiza automáticamente una instalación debug existente.

## 10. Evolución del proyecto

| Etapa | Cambios representativos |
|---|---|
| V3–V10 | Base MVVM, proyectos, tareas, cronómetro, historial, interfaz y widget. |
| V11–V13 | Integración inicial de microservicios, catálogo conectado y adjuntos. |
| V14–V15 | Pruebas de reglas y sincronización REST de horas. |
| V16 | Ajustes del proyecto respecto de la pauta EFT. |
| V17–V24 | Evolución del widget: registro, marca, diseño compacto, pestañas, sesión y cronómetro. |
| V25 | Rediseño de «Mi perfil» manteniendo acciones reales. |
| **V26** | Corrección criptográfica de recuperación y preparación de firma release. |

El historial de versiones describe los hitos técnicos del proyecto; los commits se consultan directamente en GitHub.

## 11. Equipo de desarrollo y gestión del proyecto

| Integrante | Responsabilidad principal | Contacto académico |
|---|---|---|
| **Felipe Galarce** | Diseño visual, propuestas funcionales y preparación de archivos base | `Feli.Galarce@duocuc.cl` |
| **Valentina Saavedra** | Pruebas unitarias, control de calidad y análisis de cobertura JaCoCo | `Valen.Saavedrac@duocuc.cl` |
| **Fernando Guajardo** | Pruebas funcionales, comprobación de flujos y organización del proyecto | `fe.giajardog@duocuc.cl` |
| **Cristóbal González** | Desarrollo de microservicios Spring Boot e integración de APIs | `cri.gonzalez5@duocuc.cl` |

El equipo utiliza GitHub para versionamiento del código y Trello para planificación, revisión y seguimiento de las actividades. La distribución de responsabilidades, las tarjetas y los criterios de aceptación se encuentran en [PLAN_TRELLO.md](PLAN_TRELLO.md).

**Repositorio:** [CristobalGonzalez1/DeepSource-Respaldo](https://github.com/CristobalGonzalez1/DeepSource-Respaldo)

## 12. Alcance y limitaciones

- **Seguridad:** la autenticación y los permisos se gestionan localmente. Los microservicios carecen de garantías suficientes para uso multiusuario público; no almacenar información sensible real.
- **Persistencia:** H2 y almacenamiento local están orientados a pruebas. No se incluye una estrategia completa de respaldo, resolución de conflictos ni sincronización bidireccional multiusuario.
- **Evidencias:** las fotografías y archivos adjuntos permanecen en el dispositivo.
- **API externa:** su disponibilidad y conectividad son independientes del proyecto.
- **Cobertura:** el porcentaje JaCoCo comunicado corresponde a reglas seleccionadas, no a toda la aplicación.
- **APK:** la firma fue verificada en un artefacto release, pero aún debe demostrarse que el release entregado fue compilado exactamente desde V26.

---

**DeepSource — Proyecto académico DSY1105, Duoc UC · Ingeniería en Informática.**
