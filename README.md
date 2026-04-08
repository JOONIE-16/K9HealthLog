# 🐾 K-9 Health & Recovery Log
### Bitácora de Salud Canina

Aplicación Android para el monitoreo y seguimiento de la salud de tu perro. Permite registrar eventos médicos, de dieta y síntomas, llevar un historial cronológico y dar seguimiento a la recuperación de lesiones o enfermedades.

---

## 📱 Características

- **Registrar eventos** de salud: síntomas, visitas al veterinario, vacunas, peso, dieta y más.
- **Historial filtrable** por categoría: Médico, Dieta o Síntomas.
- **Seguimiento de recuperación**: actualiza el estado de un evento de *Activo* → *En mejora* → *Resuelto*.
- **Eliminar registros** erróneos con confirmación previa.
- Ordenamiento cronológico automático por fecha.

---

## 🛠️ Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal |
| SQLite | Base de datos local |
| RecyclerView + CardView | Lista de eventos |
| Material Components | UI / formularios |
| AppCompat | Compatibilidad |

---

## 🗂️ Estructura del proyecto

```
app/
└── java/com/yoonie/k9healthlog/
    ├── data/
    │   ├── HealthEvent.kt          ← Modelo de datos
    │   └── DatabaseHelper.kt       ← CRUD con SQLite
    └── ui/
        ├── MainActivity.kt         ← Pantalla principal con lista y filtros
        ├── AddEditActivity.kt      ← Formulario crear / editar y config. de alarmas
        ├── AlertReceiver.kt        ← Interceptor para disparar notificaciones
        └── HealthEventAdapter.kt   ← Adapter del RecyclerView
```

---

## 🗃️ Modelo de datos

Cada evento de salud contiene los siguientes campos:

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Int | Identificador único (autoincrement) |
| `title` | String | Título del evento |
| `description` | String | Descripción detallada |
| `category` | String | Médico / Dieta / Síntomas |
| `date` | String | Fecha en formato YYYY-MM-DD |
| `status` | String | Activo / En mejora / Resuelto |
| `alertEnabled` | Boolean | Indica si el evento tiene una alarma activa | 
| `alertType` | String |Tipo de antelación (ej. "minutos antes") |
| `alertAmount` | Int |Valor numérico del tiempo de antelación |
---

## ⚙️ Operaciones CRUD

| Operación | Descripción |
|---|---|
| **Create** | Registrar un nuevo evento desde el botón ➕ |
| **Read** | Ver el historial completo o filtrado por categoría |
| **Update** | Editar un registro existente para actualizar su estado o reprogramar su alerta|
| **Delete** | Eliminar un registro con confirmación mediante AlertDialog y cancelar alertas pendientes |

---

## 🚀 Cómo ejecutar el proyecto

1. Clona el repositorio:
```bash
git clone https://github.com/JOONIE-16/K9HealthLog.git
```

2. Ábrelo en **Android Studio**.

3. Sincroniza Gradle (**Sync Now**).

4. Ejecuta la app en un emulador o dispositivo físico con **API 26+**.

Nota sobre notificaciones: En dispositivos con Android 12+ se requiere el permiso de Alarmas Exactas, y en Android 13+ el permiso de Notificaciones (gestionados automáticamente en el Manifest). En capas de personalización agresivas con la batería (como MIUI/HyperOS), se recomienda dar permisos de "Inicio automático" a la app.

---

## 📋 Requisitos

- Android Studio Hedgehog o superior
- SDK mínimo: API 26 (Android 8.0 Oreo)
- Kotlin 1.9+

---

## 📸 Flujo de la aplicación

```
MainActivity
  ├── RecyclerView → lista de eventos ordenados por fecha
  ├── Filtros → Todos | Médico | Dieta | Síntomas
  ├── FAB ➕ → AddEditActivity (modo Crear)
  ├── Botón ✏️ → AddEditActivity (modo Editar)
  └── Botón 🗑️ → AlertDialog de confirmación → eliminar

Proceso en Segundo Plano (AlertReceiver)
  └── AlarmManager detona evento → Construye NotificationCompat → Muestra alerta al usuario
```

---

## 👨‍💻 Autor

**Yoonie** — Proyecto académico de desarrollo móvil.
