# UrbanRide Logistics Platform 🚀

¡Bienvenido a **UrbanRide Logistics**, un ecosistema full-stack e híbrido diseñado para optimizar el transporte urbano y la logística de última milla en entornos regionales. 

Este proyecto consta de una **aplicación móvil nativa en Android** (desarrollada con Clean Architecture y Jetpack Compose) y un **backend robusto en Node.js** que implementa una arquitectura híbrida de bases de datos junto con analítica de datos en Python.

---

## 🏛️ Arquitectura del Sistema

El ecosistema está diseñado bajo principios de desacoplamiento máximo, alta cohesión y persistencia políglota:

* **Android App:** Implementa **Clean Architecture** (Capas de Data, Domain y Presentation) combinada con el patrón de diseño **MVVM (Model-View-ViewModel)**. La interfaz de usuario es 100% declarativa e interactiva.
* **Backend Híbrido:** Un servidor en **Node.js + Express** distribuye las cargas de trabajo relacionales y no relacionales de forma eficiente. Un script independiente en **Python** procesa tareas asíncronas de analítica sin afectar el hilo principal de la API.

[Ecosistema Móvil Android] <--- HTTP/JSON ---> [API REST Express (Node.js)]
│
├──> [Autenticación/Estructura: MySQL]
└──> [Geolocalización/Viajes: MongoDB]

---

## 📦 Stack Tecnológico

### 📱 Aplicación Móvil (Android)
* **Lenguaje:** Kotlin 2.2.10
* **UI Framework:** Jetpack Compose (Material 3)
* **Conexión de Red:** Retrofit 2 & OkHttp (con interceptores de Log)
* **Persistencia Local:** Room Database 2.8.4 (con soporte reactivo mediante `Flow`)
* **Almacenamiento Seguro:** Jetpack DataStore (Mantenimiento asíncrono de sesión con JWT)
* **Motor de Compilación:** Kotlin Symbol Processing (KSP) para un rendimiento óptimo
* **Cartografía:** OpenStreetMap (OsmDroid) para renderizado de mapas 100% open-source

### ⚙️ Backend & Infraestructura
* **Entorno de Ejecución:** Node.js & Express
* **Persistencia Relacional (Usuarios/Roles):** MySQL
* **Persistencia Documental (Logística/Rutas):** MongoDB & Mongoose
* **Seguridad:** Encriptación con Bcrypt y autenticación mediante JSON Web Tokens (JWT)
* **Analítica Automática:** Script independiente en Python para auditoría de rendimiento diario

---

## 🚀 Últimas Actualizaciones y Refactorización Mayor

Recientemente el proyecto experimentó una migración masiva para cumplir con los estándares técnicos del año 2026:

### 1. Persistencia y Reactividad Local (Room + Flow)
* Se diseñó una estructura de base de datos local con `ServiceEntity` y `ServiceDao` para almacenar los viajes aceptados en el dispositivo del conductor.
* Implementación de mapeadores de datos nativos (`toEntity`, `toResponse`) para mantener la independencia estricta entre la base de datos local y los DTOs de la API de red.
* La interfaz de usuario observa la base de datos en tiempo real mediante corrutinas de Kotlin y `Flow`.

### 2. Geolocalización y Mapas Interactivos Reales (OSM)
* Sustitución de coordenadas simuladas por mapas reales e interactivos mediante **OpenStreetMap**.
* El cliente puede seleccionar dinámicamente sus puntos de Origen y Destino mediante clics táctiles sobre el lienzo del mapa.
* Integración de `FusedLocationProviderClient` para la captura precisa de coordenadas GPS en tiempo real.

### 3. Cierre del Ciclo de Autenticación Completo
* Creación de la pantalla de registro desde cero con un diseño moderno basado en `Card` y componentes avanzados como `ExposedDropdownMenuBox`.
* Mapeo dinámico y seguro de roles (Cliente vs Conductor) vinculados directamente a las llaves foráneas numéricas (`role_id` 1 y 2) requeridas por la base de datos relacional MySQL en el backend.
* Uso de `Jetpack DataStore` para mantener la sesión del usuario abierta de forma persistente.

### 4. Modernización del Sistema de Construcción (Build System)
* Migración completa de la herramienta obsoleta KAPT hacia **KSP (Kotlin Symbol Processing)** garantizando total compatibilidad con Kotlin 2.2.10.
* Centralización exhaustiva de dependencias mediante el archivo de catálogo `libs.versions.toml`.

---

## 🛠️ Instrucciones de Instalación Local

### Requisitos Previos
* Android Studio Ladybug (o superior)
* Node.js v18+
* Instancias locales o en la nube de MySQL y MongoDB

### Lanzamiento del Backend
1. Navega a la carpeta del servidor: `cd urban-mobility-backend`
2. Instala las dependencias: `npm install`
3. Configura tus variables de entorno en un archivo `.env` (Clave JWT, puertos y URIs de bases de datos).
4. Inicia el servidor: `npm start` o `npm run dev`

### Lanzamiento de la App Móvil
1. Abre Android Studio y selecciona la carpeta `UrbanRideLogistics`.
2. Deja que Gradle sincronice las dependencias del catálogo `libs.versions.toml`.
3. Asegúrate de actualizar la IP base en tu clase `RetrofitClient` para que apunte a la IP local de tu máquina en la red Wi-Fi (Ejemplo: `http://192.168.1.X:3001/`).
4. Ejecuta la aplicación en un dispositivo físico o emulador con los servicios de ubicación activados.