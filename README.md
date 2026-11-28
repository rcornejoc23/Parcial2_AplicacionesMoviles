# Gestión de Ventas · Registro y validación

**Caso 004D – Gestión móvil del registro y validación de ventas**
DSY1105 Desarrollo de Aplicaciones Móviles

App Android para registrar ventas con su comprobante y validarlas. Hecha con Kotlin, Jetpack Compose, MVVM, Room, Navigation, StateFlow, CameraX/ML Kit, una API REST externa y un microservicio propio (solo GET).

| Contenido de la entrega | Dónde está |
|---|---|
| Código fuente de la app móvil | Este repositorio: https://github.com/rcornejoc23/Parcial3_AplicacionesMoviles |
| Código fuente del microservicio | https://github.com/rcornejoc23/GestionVentas-API |
| APK firmado y llave `.jks` | Archivo de la evaluación (la llave no se sube al repositorio, ver [punto 6](#6-captura-del-apk-firmado-y-jks)) |

---

## 1. Nombre del proyecto

**Gestión de Ventas – Registro y validación de ventas** (paquete `com.example.evparcial2`).

## 2. Integrantes

| Integrante | GitHub |
|---|---|
| Renato Cornejo | [@rcornejoc23](https://github.com/rcornejoc23) |
| Eliot Ibacache | |

Los commits de cada integrante se pueden ver en el historial de cada repositorio (*Commits*).

## 3. Funcionalidades

```
Login ─┬─ Vendedor ──────── Registrar venta ──── Enviar venta (En revisión) ──┐
       │                                                                      ├─► Room
       └─ Administrador ─── Ventas recibidas ─── Validar operación ───────────┘
                            (filtrar / buscar)   (Aprobar / Observar / Rechazar)
```

| Perfil | Usuario | Contraseña |
|---|---|---|
| Vendedor | `vendedor1` / `vendedor2` | `venta123` |
| Administrador | `admin` | `revisa123` |

Las credenciales son ficticias y se cargan al crear la base de datos (`AppDatabase.kt`). Después del login, cada perfil llega a su **menú**, con burbujas de novedades: el vendedor ve cuántas ventas le observaron y el administrador cuántas esperan revisión.

### Vendedor
- **Registrar venta:** cliente, convenio/servicio, fecha, monto, código de autorización, observaciones y **comprobante** (foto con la cámara o desde la galería).
- **Escanear QR** del comprobante (CameraX + ML Kit): queda como respaldo y, si el código de autorización está vacío, se completa con lo leído.
- **Validaciones:** campos obligatorios, monto mayor que cero, fecha no futura, código de 6 a 10 letras o números y no repetido, comprobante adjunto.
- **Guardar borrador** o **Enviar venta** (queda *En revisión*).
- **Mis ventas:** lista con el estado de cada venta. Si el administrador la **observa**, el vendedor ve el motivo, la corrige y la reenvía.
- **Comisiones:** resumen de sus comisiones simuladas.

### Administrador
- **Ventas recibidas:** filtro por estado y búsqueda por cliente, RUT, convenio, vendedor o código.
- **Detalle:** revisa el comprobante y el QR, y usa **Validar código** (formato y que no esté duplicado).
- **Validar operación:** *Aprobar* (validada), *Observar* (requiere corrección) o *Rechazar* (inválida). Para observar o rechazar hay que escribir el motivo.
- **Comisiones:** resumen de todos los vendedores.

### Base de datos local (Room)
Tablas: `usuarios`, `clientes`, `convenios`, `estados`, `ventas`, `historial` y `comisiones`.
- Cada cambio de estado queda en el **historial**: quién, cuándo, de qué estado a cuál y el comentario.
- Al aprobar una venta se genera la **comisión simulada** según el porcentaje del convenio.
- Los datos se mantienen al cerrar y volver a abrir la app.

## 4. Endpoints utilizados (solo GET)

### API externa: jsonplaceholder (clientes ficticios)
Base: `https://jsonplaceholder.typicode.com/`. Archivo: [`ClientesApi.kt`](app/src/main/java/com/example/evparcial2/model/remote/ClientesApi.kt).

| Endpoint | Uso en la app |
|---|---|
| `GET /users` | Al abrir el formulario y con *Actualizar*: descarga los clientes y los guarda en Room |
| `GET /users/{id}` | Al elegir un cliente: muestra su ficha actualizada |

La API no entrega RUT, así que se asigna uno ficticio con dígito verificador válido (`Rut.kt`).

### Microservicio propio: GestionVentas-API (Kotlin + Ktor)
Repositorio: https://github.com/rcornejoc23/GestionVentas-API. Base desde el emulador: `http://10.0.2.2:8080/`. Archivo en la app: [`CatalogoApi.kt`](app/src/main/java/com/example/evparcial2/model/remote/CatalogoApi.kt).

| Endpoint | Descripción | Uso en la app |
|---|---|---|
| `GET /api/convenios` | Convenios activos con su % de comisión | Sincroniza el catálogo de convenios en Room |
| `GET /api/convenios?categoria={c}` | Convenios de una categoría | Disponible en el microservicio |
| `GET /api/convenios/{id}` | Detalle de un convenio (404 si no existe) | Disponible en el microservicio |
| `GET /api/categorias` | Categorías disponibles | Disponible en el microservicio |
| `GET /api/estados` | Estados del flujo de una venta | Disponible en el microservicio |

Sin conexión, la app sigue funcionando con los datos guardados en Room y muestra un aviso.

<img src="docs/convenios-microservicio.png" width="300" alt="Selector de convenios con los convenios que entrega el microservicio">

## 5. Pasos para ejecutar

**Requisitos:** Android Studio (incluye el JDK) y un emulador o teléfono con Android 8.0 o superior.

1. **Levantar el microservicio** (en otra ventana de terminal):
   ```bash
   git clone https://github.com/rcornejoc23/GestionVentas-API.git
   cd GestionVentas-API
   ./gradlew run
   ```
   Queda en `http://localhost:8080`. Para probarlo, abrir http://localhost:8080/api/convenios en el navegador.
2. **Abrir la app:** clonar este repositorio, abrirlo en Android Studio (*File → Open*) y esperar el *Gradle Sync*.
3. **Ejecutar:** elegir un emulador y presionar **Run ▶**. La app llega al microservicio en `10.0.2.2:8080`.
4. **En un teléfono real** (en la misma red Wi-Fi que el computador), compilar indicando la IP del computador:
   ```bash
   ./gradlew assembleDebug -PurlMicroservicio=http://192.168.1.50:8080/
   ```
   La IP también se agrega en `app/src/main/res/xml/seguridad_red.xml`, porque el microservicio local usa http.
5. **Pruebas:**
   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew connectedDebugAndroidTest
   ```
   La primera corre las pruebas de ViewModel y la segunda las de interfaz (necesita un emulador abierto).

### Flujo de prueba
1. Entrar como vendedor, registrar una venta con foto y enviarla.
2. Cerrar sesión y entrar como administrador: la venta aparece en *En revisión*.
3. Validar el código y **Observar** con un motivo.
4. Volver como vendedor: corregir la venta y reenviarla.
5. Como administrador, **Aprobar**: el historial muestra todos los cambios y la comisión aparece en *Comisiones*.
6. Cerrar la app y volver a abrirla: los datos siguen ahí (Room).

## 6. Captura del APK firmado y .jks

La APK de release se firma con la llave `Firma.jks` (*Build → Generate Signed App Bundle / APK → APK*).

**APK firmado:** `apksigner` confirma que `GestionVentas-app-release.apk` está firmada (esquema v2) con el certificado de Renato Cornejo (RSA 2048).

![Verificación de la firma del APK con apksigner](docs/apk-firmado.png)

**Llave .jks:** `keytool` muestra el almacén `Firma.jks` (PKCS12) con la entrada `key0`. Sin la contraseña no muestra el certificado, por eso la cadena aparece en 0.

![Contenido del almacén Firma.jks con keytool](docs/llave-jks.png)

La llave **no se sube al repositorio** porque el repositorio es público y cualquiera podría firmar apps con ella. Se entrega junto con la APK en el archivo de la evaluación.

---

## Pruebas incluidas

| Tipo | Clase | Qué comprueba |
|---|---|---|
| ViewModel | `LoginViewModelTest` | Credenciales correctas inician sesión / contraseña incorrecta muestra error / campos vacíos marcan "Campo obligatorio" / usuario inexistente |
| ViewModel | `AdminListaViewModelTest` | Por defecto solo *En revisión* / búsqueda combinada con filtro |
| Interfaz | `LoginScreenTest` | Ingresar sin datos marca ambos campos y no navega |
| Interfaz | `VentaItemCardTest` | La tarjeta muestra los datos y responde al botón *Ver detalle* |
| Unitaria | `RutTest` | Dígito verificador del RUT |

## Estructura del código

Cada entidad tiene su DAO en `model/`, hay un repositorio por área en `model/data/repository/` y cada pantalla tiene su `ViewModel`, `UiState` y `UiError` en `ui/`.

```
com.example.evparcial2/
├── MainActivity.kt
├── metodosAux/                  RUT ficticio, formato de pesos y fechas, validaciones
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
    ├── vendedor/                Menú del vendedor, lista/ y form/ (registrar o corregir una venta)
    ├── administrador/           Menú del administrador y lista/ de ventas recibidas
    ├── detalle/                 Detalle, validación e historial
    ├── comisiones/              Comisiones simuladas
    ├── camera/                  Lector QR (CameraX + ML Kit)
    ├── componentes/             Encabezado, tarjeta de venta, opciones de menú, snackbar, etc.
    └── theme/                   Tema "Gestión de Ventas"
```

Solo se usan datos ficticios: clientes, montos, códigos y QR de prueba.
