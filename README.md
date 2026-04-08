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
        ├── AddEditActivity.kt      ← Formulario crear / editar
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

---

## ⚙️ Operaciones CRUD

| Operación | Descripción |
|---|---|
| **Create** | Registrar un nuevo evento desde el botón ➕ |
| **Read** | Ver el historial completo o filtrado por categoría |
| **Update** | Editar un registro existente para actualizar su estado |
| **Delete** | Eliminar un registro con confirmación mediante AlertDialog |

---

## 🚀 Cómo ejecutar el proyecto

1. Clona el repositorio:
```bash
git clone https://github.com/JOONIE-16/K9HealthLog.git
```

2. Ábrelo en **Android Studio**.

3. Sincroniza Gradle (**Sync Now**).

4. Ejecuta la app en un emulador o dispositivo físico con **API 26+**.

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
```

---

## 👨‍💻 Autor

**Yoonie** — Proyecto académico de desarrollo móvil.
