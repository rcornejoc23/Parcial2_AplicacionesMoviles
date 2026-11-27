# Gestión de Ventas · Registro y validación

Entrega de DSY1105 (caso 004D): gestión móvil del registro y validación de ventas.
Kotlin + Jetpack Compose, MVVM, Room, Navigation, StateFlow, CameraX/ML Kit y una API REST (solo GET).

## Flujo

```
Login ─┬─ 1. Vendedor ──── Registrar venta ──── Enviar venta (En revisión) ──┐
       │                                                                     ├─► Room
       └─ 2. Encargado ─── Lista de ventas ──── Validar operación ───────────┘
          de digitación     (filtrar/buscar)     (Aprobar / Observar / Rechazar)
```

| Perfil | Usuario | Contraseña |
|---|---|---|
| Vendedor | `vendedor1` / `vendedor2` | `venta123` |
| Encargado de digitación | `digitador` | `revisa123` |

Credenciales ficticias, cargadas al crear la base (`AppDatabase.kt`).

### 1. Vendedor
- **Mis ventas:** lista de sus ventas con el estado de cada una.
- **Registrar venta:** cliente (ficticio), convenio/servicio, fecha, monto, código de autorización,
  observaciones y **comprobante** (foto con la cámara o desde la galería).
- **Escanear QR** del comprobante (CameraX + ML Kit): queda como respaldo y, si el código de
  autorización está vacío, se completa con lo leído.
- **Guardar borrador** o **Enviar venta** → estado *En revisión*.
- Si el encargado la **observa**, ve el motivo, la corrige y la reenvía.

### 2. Encargado de digitación
- **Ventas recibidas:** filtro por estado y búsqueda por cliente, RUT, vendedor o código.
- **Detalle:** revisa el comprobante y el QR, y usa **Validar código** (formato y que no esté duplicado).
- **Validar operación:** *Aprobar* (validada), *Observar* (requiere corrección) o *Rechazar* (inválida).
  Observar y rechazar exigen escribir el motivo.

### Room (base de datos local)
Tablas: `usuarios`, `clientes`, `convenios`, `estados`, `ventas`, `historial` y `comisiones`.
- Cada cambio de estado se guarda en **historial** (quién, cuándo, de qué estado a cuál y comentario).
- Al aprobar una venta se genera la **comisión simulada** según el porcentaje del convenio.

### API REST (solo GET)
Clientes ficticios desde [jsonplaceholder](https://jsonplaceholder.typicode.com) con Retrofit + Gson:
- `GET /users` al abrir el formulario (y con el botón *Actualizar*): se guardan en Room.
- `GET /users/{id}` al elegir un cliente: muestra su ficha actualizada.
- Sin conexión, la app sigue con los clientes guardados. Como la API no trae RUT, se asigna
  uno ficticio con dígito verificador válido (`Rut.kt`).

## Estructura

```
com.example.evparcial2/
├── EvParcialApp.kt              Repositorio y sesión del usuario
├── MainActivity.kt
├── data/
│   ├── VentasRepository.kt      Único acceso a datos (Room + API)
│   ├── Rut.kt                   RUT ficticio con dígito verificador
│   ├── local/                   Entidades, DAOs, estados y AppDatabase (Room)
│   └── remote/ClientesApi.kt    Retrofit: GET /users y GET /users/{id}
└── ui/
    ├── login/                   Login con perfiles
    ├── navegacion/              Rutas según el rol
    ├── vendedor/                Mis ventas, formulario, QrScanner
    ├── digitador/               Ventas recibidas con filtro y búsqueda
    ├── detalle/                 Detalle, validación e historial
    ├── comisiones/              Comisiones simuladas
    ├── comun/                   Componentes compartidos
    └── theme/                   Paleta "Gestión de Ventas"
```

## Cómo probar

1. Entrar como vendedor, registrar una venta con foto y enviarla.
2. Salir y entrar como encargado: la venta aparece en *En revisión*.
3. Validar el código y **Observar** con un motivo.
4. Volver como vendedor: corregir y reenviar.
5. Como encargado, **Aprobar**: el historial muestra todos los cambios y la comisión aparece en *Comisiones*.
6. Cerrar la app y volver a abrirla: los datos siguen ahí (Room).

Solo se usan datos ficticios (clientes, montos, códigos y QR de prueba).
