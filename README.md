# Gestión de Ventas · Registro y validación

**Caso 004D – Gestión móvil del registro y validación de ventas** (DSY1105 Desarrollo de Aplicaciones Móviles).

App Android para registrar ventas con su comprobante y validarlas. Hecha con Kotlin, Jetpack Compose, MVVM, Room, Navigation, StateFlow, CameraX/ML Kit, una API REST externa y un microservicio propio (solo GET).

## Integrantes

| Integrante | GitHub |
|---|---|
| Renato Cornejo | [@rcornejoc23](https://github.com/rcornejoc23) |
| Eliot Ibacache | |

## Repositorios

| Proyecto | Repositorio |
|---|---|
| App móvil (este repo) | https://github.com/rcornejoc23/Parcial2_AplicacionesMoviles |
| Microservicio (Ktor) | https://github.com/rcornejoc23/GestionVentas-API |

## Funcionalidades

```
Login ─┬─ 1. Vendedor ──── Registrar venta ──── Enviar venta (En revisión) ──┐
       │                                                                     ├─► Room
       └─ 2. Administrador ─ Lista de ventas ── Validar operación ───────────┘
                              (filtrar/buscar)   (Aprobar / Observar / Rechazar)
```

| Perfil | Usuario | Contraseña |
|---|---|---|
| Vendedor | `vendedor1` / `vendedor2` | `venta123` |
| Administrador | `admin` | `revisa123` |

Las credenciales son ficticias y se cargan al crear la base (`AppDatabase.kt`).

Después del login cada perfil llega a su **menú** (como en el Caso Semestral), con burbujas de novedades: el vendedor ve cuántas ventas le observaron y el administrador cuántas esperan revisión.

### Vendedor
- **Mis ventas:** lista de sus ventas con el estado de cada una.
- **Registrar venta:** cliente, convenio/servicio, fecha, monto, código de autorización, observaciones y **comprobante** (foto con la cámara o desde la galería).
- **Escanear QR** del comprobante (CameraX + ML Kit): queda como respaldo y, si el código de autorización está vacío, se completa con lo leído.
- **Validaciones:** campos obligatorios, monto mayor que cero, fecha no futura, código de 6 a 10 caracteres y no repetido, comprobante adjunto.
- **Guardar borrador** o **Enviar venta** → estado *En revisión*.
- Si el administrador la **observa**, ve el motivo, la corrige y la reenvía.
- **Comisiones:** resumen de comisiones simuladas por vendedor.

### Administrador
- **Ventas recibidas:** filtro por estado y búsqueda por cliente, RUT, convenio, vendedor o código.
- **Detalle:** revisa el comprobante y el QR, y usa **Validar código** (formato y que no esté duplicado).
- **Validar operación:** *Aprobar* (validada), *Observar* (requiere corrección) o *Rechazar* (inválida). Observar y rechazar exigen escribir el motivo.

### Room (base de datos local)
Tablas: `usuarios`, `clientes`, `convenios`, `estados`, `ventas`, `historial` y `comisiones`.
- Cada cambio de estado queda en el **historial**: quién, cuándo, de qué estado a cuál y el comentario.
- Al aprobar una venta se genera la **comisión simulada** según el porcentaje del convenio.

## Endpoints utilizados (solo GET)

### API externa: jsonplaceholder (clientes ficticios)
Base: `https://jsonplaceholder.typicode.com/`. Archivo: [`ClientesApi.kt`](app/src/main/java/com/example/evparcial2/data/remote/ClientesApi.kt).

| Endpoint | Uso en la app |
|---|---|
| `GET /users` | Al abrir el formulario y con *Actualizar*: descarga los clientes y los guarda en Room |
| `GET /users/{id}` | Al elegir un cliente: muestra su ficha actualizada |

La API no entrega RUT, así que se asigna uno ficticio con dígito verificador válido (`Rut.kt`).

### Microservicio propio: GestionVentas-API (Ktor)
Base: `http://10.0.2.2:8080/` desde el emulador. Archivo: [`CatalogoApi.kt`](app/src/main/java/com/example/evparcial2/data/remote/CatalogoApi.kt). Código en [GestionVentas-API](https://github.com/rcornejoc23/GestionVentas-API).

| Endpoint | Descripción | Uso en la app |
|---|---|---|
| `GET /api/convenios` | Convenios activos con su % de comisión | Sincroniza el catálogo de convenios en Room |
| `GET /api/convenios?categoria={c}` | Filtra por categoría | |
| `GET /api/convenios/{id}` | Detalle de un convenio (404 si no existe) | |
| `GET /api/categorias` | Categorías disponibles | |
| `GET /api/estados` | Estados del flujo de una venta | |

Sin conexión, la app sigue funcionando con los datos guardados en Room y muestra un aviso.

<img src="docs/convenios-microservicio.png" width="300" alt="Selector de convenios con los 8 convenios que entrega el microservicio">

## Pasos para ejecutar

**Requisitos:** Android Studio (con su JDK incluido) y un emulador o teléfono con Android 8.0 o superior.

1. **Microservicio** (en otra ventana):
   ```bash
   git clone https://github.com/rcornejoc23/GestionVentas-API.git
   cd GestionVentas-API
   ./gradlew run
   ```
   Queda en `http://localhost:8080`. Para probarlo, abre http://localhost:8080/api/convenios en el navegador.
2. **App:** clonar este repo y abrirlo en Android Studio (*File → Open*). Esperar el *Gradle Sync*.
3. Elegir un emulador y presionar **Run ▶**. La app llega al microservicio en `10.0.2.2:8080`.
4. **En un teléfono real** (en la misma red Wi-Fi que el computador), compilar indicando la IP del PC:
   ```bash
   ./gradlew assembleDebug -PurlMicroservicio=http://192.168.1.50:8080/
   ```
   La IP se agrega también en `app/src/main/res/xml/seguridad_red.xml`, porque el microservicio local usa http.
5. **Pruebas:**
   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew connectedDebugAndroidTest
   ```
   La primera corre las pruebas de ViewModel y la segunda las de interfaz (necesita un emulador abierto).

### Flujo de prueba
1. Entrar como vendedor, registrar una venta con foto y enviarla.
2. Salir y entrar como administrador: la venta aparece en *En revisión*.
3. Validar el código y **Observar** con un motivo.
4. Volver como vendedor: corregir y reenviar.
5. Como administrador, **Aprobar**: el historial muestra todos los cambios y la comisión aparece en *Comisiones*.
6. Cerrar la app y volver a abrirla: los datos siguen ahí (Room).

## APK firmado y llave (.jks)

La APK de release se firma con la llave `Firma.jks` (*Build → Generate Signed App Bundle / APK → APK*).

**APK firmado:** `apksigner` confirma que `GestionVentas-app-release.apk` está firmada (esquema v2) con el certificado de Renato Cornejo (RSA 2048).

![Verificación de la firma del APK con apksigner](docs/apk-firmado.png)

**Llave .jks:** `keytool` muestra el almacén `Firma.jks` (PKCS12) con la entrada `key0`. Sin la contraseña no muestra el certificado, por eso la cadena aparece en 0.

![Contenido del almacén Firma.jks con keytool](docs/llave-jks.png)

La llave **no se sube al repositorio** porque el repo es público y cualquiera podría firmar apps con ella. Se entrega junto con la APK en el archivo de la evaluación.

## Pruebas

| Tipo | Clase | Qué comprueba |
|---|---|---|
| ViewModel | `LoginViewModelTest` | Credenciales correctas inician sesión / contraseña incorrecta muestra error / campos vacíos marcan "Campo obligatorio" / el repositorio distingue usuario inexistente |
| ViewModel | `AdminListaViewModelTest` | Por defecto solo *En revisión* / búsqueda combinada con filtro |
| Vista | `LoginScreenTest` | Ingresar sin datos marca ambos campos y no navega |
| Vista | `VentaItemCardTest` | La tarjeta muestra los datos y responde al botón *Ver detalle* |
| Unitaria | `RutTest` | Dígito verificador del RUT |

## Estructura

Organizada igual que el Caso Semestral: cada entidad con su DAO en `model/`, un repositorio por área en `model/data/repository/` y cada pantalla con su `ViewModel`, `UiState` y `UiError` en `ui/`.

```
com.example.evparcial2/
├── MainActivity.kt
├── metodosAux/                  Rut ficticio, formato de pesos/fechas y validaciones
├── utils/                       CameraPermissionHelper
├── model/
│   ├── usuario/ cliente/ convenio/ estado/ venta/ historial/ comision/
│   │                            Entity + Dao de cada tabla (Room)
│   ├── remote/                  RetrofitInstance, ClientesApi (jsonplaceholder) y CatalogoApi (microservicio)
│   └── data/
│       ├── local/AppDatabase.kt Base Room, datos iniciales y migraciones
│       └── repository/          Login, Venta, Cliente, Convenio y Comision
└── ui/
    ├── login/                   LoginScreen, LoginViewModel, LoginUiState, LoginUiError, LoginResult
    ├── navigation/AppNav.kt     Rutas con el id del usuario (los ViewModel lo leen del SavedStateHandle)
    ├── vendedor/                Menú del vendedor, lista/ y form/ (registrar o corregir venta)
    ├── administrador/           Menú del administrador y lista/ de ventas recibidas
    ├── detalle/                 Detalle, validación e historial
    ├── comisiones/              Comisiones simuladas
    ├── camera/                  Lector QR (CameraX + ML Kit)
    ├── componentes/             Encabezado, tarjeta de venta, opciones de menú, snackbar, etc.
    └── theme/                   Tema "Gestión de Ventas"
```

Solo se usan datos ficticios: clientes, montos, códigos y QR de prueba.
