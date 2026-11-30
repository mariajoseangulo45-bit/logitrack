<div align="center">

# 🌸 LogiTrack 🌸

### Sistema de gestión y auditoría de bodegas · LogiTrack SA

*Control de inventarios con trazabilidad total: quién hizo qué, cuándo y con qué valores* 💖

![Java](https://img.shields.io/badge/Java-17-ff69b4?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-e75ea0?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-d63384?style=for-the-badge&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Seguridad-c21874?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3-f48fb1?style=for-the-badge&logo=swagger&logoColor=white)

</div>

---

## 🎀 Sobre el proyecto

**LogiTrack SA** administra varias bodegas en distintas ciudades. Hasta ahora el inventario se llevaba en hojas de cálculo, **sin trazabilidad ni control de accesos**.

Este proyecto es un **backend centralizado en Spring Boot** que permite:

- 📦 Controlar entradas, salidas y transferencias entre bodegas.
- 🕵️ Registrar automáticamente cada cambio (auditoría).
- 🔐 Proteger la información con autenticación **JWT** y roles.
- 📚 Ofrecer una API REST documentada con **Swagger / OpenAPI 3**.
- 🌸 Incluir un frontend básico en HTML, CSS y JS para probarlo todo.

> **Objetivo general:** registrar transacciones de inventario y generar informes auditables de los cambios hechos por cada usuario.

---

## ✨ Funcionalidades

| Módulo | Qué permite |
|---|---|
| 🏢 **Bodegas** | Crear, consultar, actualizar y eliminar (nombre, ubicación, capacidad, encargado) |
| 🧴 **Productos** | CRUD completo (nombre, categoría, stock, precio) y consulta de **stock bajo** (< 10) |
| 🔄 **Movimientos** | Registrar `ENTRADA`, `SALIDA` y `TRANSFERENCIA` con productos y cantidades |
| 🕵️ **Auditoría** | Historial automático de `INSERTAR`, `ACTUALIZAR` y `BORRAR` con valores anteriores y nuevos |
| 🔐 **Autenticación** | Login y registro con JWT, roles `ADMIN` y `EMPLEADO` |
| 👥 **Usuarios** | Crear, editar (rol/contraseña) y eliminar usuarios (solo ADMIN) |
| 📊 **Reportes** | Resumen general y productos más movidos |
| 📚 **Documentación** | Swagger UI con botón *Authorize* para probar con el token |
| 🚨 **Errores y validaciones** | Respuestas JSON uniformes con `@RestControllerAdvice` |

---

## 🧰 Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| ☕ Java | 17 | Lenguaje |
| 🍃 Spring Boot | 3.2.5 | Framework base (Tomcat embebido) |
| 🌐 Spring Web | — | API REST |
| 🗄️ Spring Data JPA + Hibernate | — | Persistencia y consultas |
| 🔒 Spring Security | — | Autenticación y autorización |
| ✅ Spring Validation | — | Validaciones de entrada |
| 🐬 MySQL + Connector/J | 8.x | Base de datos |
| 🎟️ JJWT | 0.11.5 | Generación y validación de tokens |
| 📖 springdoc-openapi | 2.5.0 | Swagger UI |
| 🧩 Lombok | — | Menos código repetitivo |
| 🏗️ Maven | 3.8+ | Gestión de dependencias |
| 🎨 HTML + CSS + JS | — | Frontend de prueba |

---

## 🏗️ Arquitectura

El proyecto sigue una **arquitectura en capas**: cada capa tiene una sola responsabilidad.

```mermaid
flowchart LR
    A[🌸 Frontend / Swagger] -->|HTTP + JWT| B[🛡️ Security<br/>Filtro JWT]
    B --> C[🎮 Controller]
    C --> D[🧠 Service]
    D --> E[🗄️ Repository]
    E --> F[(🐬 MySQL)]
    D -.usa.-> G[🔁 Mapper / DTO]
    E -.eventos JPA.-> H[🕵️ AuditoriaListener]
    H --> F
    C -.errores.-> I[🚨 GlobalExceptionHandler]
```

### 🔄 Recorrido de una petición

> Ejemplo: registrar un movimiento

1. 🌸 El frontend envía `POST /movimientos` con el header `Authorization: Bearer <token>`.
2. 🛡️ `JwtAuthenticationFilter` valida el token y autentica al usuario.
3. 🔒 `SecurityConfig` comprueba que la ruta esté permitida para su rol.
4. 🎮 `MovimientoController` valida el cuerpo con `@Valid`.
5. 🧠 `MovimientoServiceImpl` aplica las reglas y actualiza el stock (dentro de `@Transactional`).
6. 🗄️ Los repositorios guardan en MySQL.
7. 🕵️ `AuditoriaListener` escribe el registro en la tabla `auditorias`.
8. 🚨 Si algo falla, `GlobalExceptionHandler` devuelve un JSON de error con el código correcto.

---

## 📁 Estructura del proyecto

```
logitrack/
├── 📄 pom.xml
├── 📄 README.md
├── 🌸 frontend/
│   ├── index.html
│   ├── estilos.css
│   └── app.js
└── src/main/
    ├── java/com/logitrack/
    │   ├── 🚀 LogiTrackApplication.java
    │   ├── 🔑 auth/
    │   │   ├── LoginRequest · LoginResponse · RegisterRequest
    │   │   └── AuthController
    │   ├── ⚙️ config/
    │   │   ├── ApplicationContextHolder · DataInitializer · OpenApiConfig
    │   ├── 🎮 controller/
    │   │   ├── BodegaController · ProductoController · MovimientoController
    │   │   └── AuditoriaController · ReporteController · UsuarioController
    │   ├── 📨 dto/
    │   │   ├── request/   BodegaRequest · ProductoRequest · MovimientoRequest · UsuarioUpdateRequest
    │   │   └── response/  BodegaResponse · ProductoResponse · MovimientoResponse · UsuarioResponse
    │   ├── 🚨 exception/
    │   │   ├── ResourceNotFoundException · BusinessRuleException
    │   │   └── ErrorResponse · GlobalExceptionHandler
    │   ├── 🔁 mapper/
    │   │   └── BodegaMapper · ProductoMapper · MovimientoMapper
    │   ├── 🧱 model/
    │   │   ├── Rol · TipoMovimiento · TipoOperacion          (enums)
    │   │   ├── Auditable                                     (superclase auditada)
    │   │   ├── Usuario · Bodega · Producto
    │   │   ├── Movimiento · DetalleMovimiento · Auditoria
    │   │   └── listener/AuditoriaListener
    │   ├── 🗄️ repository/
    │   │   └── Usuario · Bodega · Producto · Movimiento · Auditoria Repository
    │   ├── 🛡️ security/
    │   │   ├── JwtUtil · JwtAuthenticationFilter
    │   │   └── CustomUserDetailsService · SecurityConfig
    │   └── 🧠 service/
    │       ├── interfaces: AuthService · BodegaService · ProductoService · MovimientoService
    │       ├── clases:     AuditoriaService · UsuarioService
    │       └── imp/        AuthServiceImpl · BodegaServiceImpl · ProductoServiceImpl · MovimientoServiceImpl
    └── resources/
        ├── application.properties
        ├── schema.sql
        └── data.sql
```

### 📦 Función de cada paquete

| Paquete | Función |
|---|---|
| 🧱 `model` | Las tablas de la base de datos (`@Entity`), los enums y el listener de auditoría |
| 🗄️ `repository` | Acceso a datos: Spring Data JPA genera las consultas a partir del nombre del método |
| 🛡️ `security` | JWT, filtro de autenticación y reglas de acceso por rol |
| 🚨 `exception` | Excepciones propias y el manejador global de errores |
| 📨 `dto` | Objetos de entrada (con validaciones) y de salida de la API |
| 🔁 `mapper` | Conversión entre entidad y DTO |
| 🧠 `service` | **La lógica de negocio** (reglas, transacciones, stock) |
| 🔑 `auth` | Login y registro |
| 🎮 `controller` | Los endpoints REST: reciben, validan y delegan al servicio |
| ⚙️ `config` | Swagger, datos iniciales y utilidades de arranque |

---

## 🗃️ Modelo de datos

```mermaid
erDiagram
    USUARIOS {
        bigint id PK
        varchar username UK
        varchar password "BCrypt"
        enum rol "ADMIN | EMPLEADO"
    }
    BODEGAS {
        bigint id PK
        varchar nombre
        varchar ubicacion
        int capacidad
        varchar encargado
    }
    PRODUCTOS {
        bigint id PK
        varchar nombre
        varchar categoria
        int stock
        double precio
    }
    MOVIMIENTOS {
        bigint id PK
        datetime fecha
        enum tipo "ENTRADA | SALIDA | TRANSFERENCIA"
        varchar usuario_responsable
        bigint bodega_origen_id FK
        bigint bodega_destino_id FK
    }
    DETALLE_MOVIMIENTO {
        bigint id PK
        bigint movimiento_id FK
        bigint producto_id FK
        int cantidad
    }
    AUDITORIAS {
        bigint id PK
        enum tipo_operacion "INSERTAR | ACTUALIZAR | BORRAR"
        datetime fecha_hora
        varchar usuario
        varchar entidad_afectada
        text valores_anteriores
        text valores_nuevos
    }

    BODEGAS ||--o{ MOVIMIENTOS : "origen"
    BODEGAS ||--o{ MOVIMIENTOS : "destino"
    MOVIMIENTOS ||--|{ DETALLE_MOVIMIENTO : "contiene"
    PRODUCTOS ||--o{ DETALLE_MOVIMIENTO : "aparece en"
```

> 💡 `usuario_responsable` y `usuario` (en auditorías) guardan el **nombre** del usuario, no una llave foránea, para conservar el historial aunque el usuario se elimine.

---

## 🔐 Seguridad y roles

### 🎟️ Flujo de autenticación

```mermaid
sequenceDiagram
    participant U as 🌸 Cliente
    participant A as 🔑 /auth/login
    participant F as 🛡️ Filtro JWT
    participant API as 🎮 API protegida
    U->>A: usuario + contraseña
    A-->>U: 🎟️ token JWT (dura 24 h)
    U->>F: petición + Authorization: Bearer token
    F->>F: valida firma y expiración
    F->>API: usuario autenticado + rol
    API-->>U: ✅ respuesta
```

- 🔒 Las contraseñas se guardan con **BCrypt** (nunca en texto plano).
- 🪪 La API es **stateless**: no guarda sesiones, el token lo es todo.
- 🔑 La clave del token está en `app.jwt.secret` (mínimo 32 caracteres).

### 👮 Permisos por rol

| Acción | 🌸 EMPLEADO | 👑 ADMIN |
|---|:---:|:---:|
| Login / registro | ✅ | ✅ |
| Consultar bodegas, productos y movimientos | ✅ | ✅ |
| Crear y editar bodegas y productos | ✅ | ✅ |
| Registrar movimientos | ✅ | ✅ |
| **Eliminar** (cualquier recurso) | ❌ | ✅ |
| Ver **auditorías** | ❌ | ✅ |
| Ver **reportes** | ❌ | ✅ |
| Administrar **usuarios** | ❌ | ✅ |

> 🛡️ Reglas extra: un administrador no puede eliminarse a sí mismo y el sistema no permite quedarse sin ningún ADMIN.

---

## 🕵️ Auditoría automática

La auditoría **no depende de que cada controlador se acuerde de registrar**: se hace con un **listener de JPA** (`@EntityListeners`).

```mermaid
flowchart TD
    A[Entidad Auditable<br/>Bodega · Producto · Movimiento] -->|@PostLoad| B[📸 guarda foto del estado anterior]
    A -->|@PostPersist| C[➕ INSERTAR]
    A -->|@PreUpdate| D[✏️ ACTUALIZAR<br/>anterior vs nuevo]
    A -->|@PreRemove| E[🗑️ BORRAR]
    C & D & E --> F[(📝 tabla auditorias)]
```

Cada registro guarda: **tipo de operación**, **fecha y hora**, **usuario** (tomado del token), **entidad afectada** y **valores anteriores/nuevos**.

Detalles de diseño:

- 🧬 La superclase `Auditable` activa el listener en todas las entidades que la extienden.
- 💾 Se inserta con `JdbcTemplate` para no tocar la sesión de Hibernate en pleno guardado.
- 🚫 `Auditoria` **no** extiende `Auditable` (evita un ciclo infinito).
- 🤖 Si no hay usuario autenticado (ej. carga inicial), se registra como `sistema`.

---

## 📦 Reglas de los movimientos

| Tipo | Bodega origen | Bodega destino | Efecto en el stock |
|---|:---:|:---:|---|
| 📥 `ENTRADA` | — | **obligatoria** | ➕ suma la cantidad |
| 📤 `SALIDA` | **obligatoria** | — | ➖ resta (falla si no alcanza) |
| 🔁 `TRANSFERENCIA` | **obligatoria** | **obligatoria** (distinta) | valida que haya stock; el total no cambia |

- 👤 El **responsable** siempre es el usuario autenticado; el cliente no lo envía.
- ⚛️ Todo el registro corre en una **transacción**: si falla una línea, no queda nada a medias.

**Ejemplo de cuerpo:**

```json
{
  "tipo": "TRANSFERENCIA",
  "bodegaOrigenId": 1,
  "bodegaDestinoId": 2,
  "detalles": [
    { "productoId": 1, "cantidad": 10 },
    { "productoId": 3, "cantidad": 5 }
  ]
}
```

---

## 🌐 Endpoints de la API

> 📚 Documentación interactiva: **http://localhost:8080/swagger-ui.html**

### 🔑 Autenticación (públicos)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/auth/login` | Inicia sesión y devuelve el token |
| `POST` | `/auth/register` | Crea un usuario y devuelve el token |

### 🏢 Bodegas

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `GET` | `/bodegas` | Listar | 🔒 Autenticado |
| `GET` | `/bodegas/{id}` | Consultar una | 🔒 Autenticado |
| `POST` | `/bodegas` | Crear | 🔒 Autenticado |
| `PUT` | `/bodegas/{id}` | Actualizar | 🔒 Autenticado |
| `DELETE` | `/bodegas/{id}` | Eliminar | 👑 ADMIN |

### 🧴 Productos

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `GET` | `/productos` | Listar | 🔒 Autenticado |
| `GET` | `/productos/stock-bajo` | Stock menor a 10 | 🔒 Autenticado |
| `GET` | `/productos/{id}` | Consultar uno | 🔒 Autenticado |
| `POST` | `/productos` | Crear | 🔒 Autenticado |
| `PUT` | `/productos/{id}` | Actualizar | 🔒 Autenticado |
| `DELETE` | `/productos/{id}` | Eliminar | 👑 ADMIN |

### 🔄 Movimientos

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `POST` | `/movimientos` | Registrar movimiento | 🔒 Autenticado |
| `GET` | `/movimientos` | Listar | 🔒 Autenticado |
| `GET` | `/movimientos/{id}` | Consultar uno | 🔒 Autenticado |
| `GET` | `/movimientos/rango?desde=&hasta=` | Filtrar por fechas (`BETWEEN`) | 🔒 Autenticado |

> 🗓️ Formato de fechas: `2024-05-01T09:00:00`

### 🕵️ Auditorías

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `GET` | `/auditorias` | Todo el historial | 👑 ADMIN |
| `GET` | `/auditorias/usuario/{usuario}` | Por usuario | 👑 ADMIN |
| `GET` | `/auditorias/tipo/{tipo}` | Por `INSERTAR`, `ACTUALIZAR` o `BORRAR` | 👑 ADMIN |

### 📊 Reportes

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `GET` | `/reportes/resumen` | Totales, stock bajo y productos más movidos | 👑 ADMIN |
| `GET` | `/reportes/productos-mas-movidos` | Ranking de productos por cantidad movida | 👑 ADMIN |

### 👥 Usuarios

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `GET` | `/usuarios` | Listar usuarios | 👑 ADMIN |
| `PUT` | `/usuarios/{id}` | Cambiar rol y/o contraseña | 👑 ADMIN |
| `DELETE` | `/usuarios/{id}` | Eliminar | 👑 ADMIN |

### 🧪 Probar con Swagger

1. Abre `http://localhost:8080/swagger-ui.html`.
2. Ejecuta `POST /auth/login` y copia el valor de `token`.
3. Pulsa **Authorize** 🔓 y pega el token.
4. ¡Ya puedes probar los endpoints protegidos! 🎉

### 🧪 Probar con curl

```bash
# 1) Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2) Usar el token
curl http://localhost:8080/bodegas \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

---

## 🚨 Manejo de errores

Todos los errores tienen el mismo formato JSON:

```json
{
  "timestamp": "2024-05-01T10:30:00",
  "status": 400,
  "error": "Regla de negocio",
  "mensaje": "Stock insuficiente para 'Cinta Adhesiva': disponible 8, solicitado 20"
}
```

| Código | Cuándo ocurre |
|:---:|---|
| `400` | Validación fallida, regla de negocio rota o cuerpo mal formado |
| `401` | Credenciales inválidas o token ausente/vencido |
| `403` | El rol no tiene permiso para la acción |
| `404` | El recurso no existe |
| `500` | Error interno inesperado |

Validaciones usadas en los DTO: `@NotBlank`, `@NotNull`, `@NotEmpty`, `@Positive`, `@PositiveOrZero`, `@Min` y `@Size`.

---

## 🚀 Instalación y ejecución

### 📋 Requisitos

- ☕ JDK 17
- 🏗️ Maven 3.8+
- 🐬 MySQL corriendo en `localhost:3306`

### 🪄 Pasos

**1️⃣ Configura la base de datos** en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/logitrack?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=TU_CLAVE_AQUI
```

> 🗄️ La base se llama **`logitrack`** y se crea sola. Las tablas también las crea Hibernate (`ddl-auto=update`).

**2️⃣ Compila:**

```bash
mvn clean install
```

**3️⃣ Ejecuta:**

```bash
mvn spring-boot:run
```

(o ejecuta la clase `LogiTrackApplication` desde tu IDE)

**4️⃣ Abre:**

| Qué | Dónde |
|---|---|
| 📚 Swagger | http://localhost:8080/swagger-ui.html |
| 🌸 Frontend | abre `frontend/index.html` en el navegador |

### 🗂️ Scripts SQL

`schema.sql` y `data.sql` están en `src/main/resources/` como **documentación y entrega**. No se ejecutan solos porque `spring.sql.init.mode=never`; Hibernate crea las tablas y `DataInitializer` carga los datos.

> ℹ️ `data.sql` no inserta usuarios a propósito: necesitan hashes BCrypt válidos, que genera `DataInitializer`.

---

## 👤 Usuarios iniciales

Los crea `DataInitializer` la primera vez que arranca la app:

| Usuario | Contraseña | Rol |
|---|---|---|
| 👑 `admin` | `admin123` | ADMIN |
| 🌸 `empleado1` | `empleado123` | EMPLEADO |

También se cargan **3 bodegas** y **5 productos** de ejemplo si las tablas están vacías.

---

## 💻 Frontend

Interfaz en tonos rosa 🌸 hecha con **HTML + CSS + JavaScript puro** (sin frameworks).

| Pestaña | Qué hace | Quién la ve |
|---|---|---|
| 🏢 Bodegas | Formulario, tabla, editar y eliminar | Todos |
| 🧴 Productos | CRUD y filtro de stock bajo | Todos |
| 🔄 Movimientos | Registrar movimientos con varios productos e historial con rango de fechas | Todos |
| 👥 Usuarios | Crear, editar rol/contraseña y eliminar | 👑 ADMIN |
| 🕵️ Auditorías | Historial filtrable por usuario o tipo | 👑 ADMIN |
| 📊 Resumen | Tarjetas con totales y ranking de productos más movidos | 👑 ADMIN |

Detalles:

- 🚪 Botón **Salir** que limpia la sesión.
- 🎟️ El token se guarda en `localStorage` y se envía en cada llamada.
- 🙈 Las pestañas de administrador se ocultan según el rol (**solo visual**: la seguridad real está en el backend).
- 💬 Muestra el mensaje real de error que devuelve la API.

---

## 🛠️ Cómo se construyó

El proyecto se armó **de adentro hacia afuera**: primero lo que no depende de nada y al final lo que depende de todo.

| # | Fase | Qué se hizo |
|:---:|---|---|
| 0️⃣ | **Base** | `pom.xml`, `application.properties` y la clase `LogiTrackApplication` |
| 1️⃣ | **Modelo** | Enums y entidades JPA; `Auditable` y `AuditoriaListener` para la auditoría |
| 2️⃣ | **Repositorios** | Interfaces Spring Data con consultas derivadas y una consulta JPQL |
| 3️⃣ | **Seguridad** | `JwtUtil`, filtro, `UserDetailsService` y `SecurityConfig` |
| 4️⃣ | **Excepciones** | Excepciones propias y `GlobalExceptionHandler` |
| 5️⃣ | **DTOs** | Request con validaciones y Response sin datos sensibles |
| 6️⃣ | **Mappers** | Conversión entidad ↔ DTO |
| 7️⃣ | **Servicios** | Interfaces + implementaciones con las reglas de negocio y `@Transactional` |
| 8️⃣ | **Controladores** | Endpoints REST y `AuthController` |
| 9️⃣ | **Configuración** | Swagger (`OpenApiConfig`) y datos iniciales (`DataInitializer`) |
| 🔟 | **Scripts SQL** | `schema.sql` y `data.sql` |
| 1️⃣1️⃣ | **Frontend** | Login, panel con pestañas, formularios y tablas |

### 💡 Decisiones de diseño

| Decisión | Por qué |
|---|---|
| Capas controller → service → repository | Cada una con una sola responsabilidad |
| DTOs en lugar de entidades | No exponer la contraseña ni sufrir errores de relaciones lazy |
| Interfaces de servicio | El controlador depende de un contrato, no de una clase concreta |
| `@EntityListeners` para auditar | Es automático: nadie puede olvidarse de registrar |
| `JdbcTemplate` en el listener | No modificar la sesión de Hibernate durante el guardado |
| JWT + `STATELESS` | Sin sesiones en el servidor; escala mejor |
| BCrypt | Hash lento y con sal, pensado para contraseñas |
| `@Transactional` en movimientos | Si algo falla, se deshace todo |
| `@Enumerated(STRING)` | Los datos siguen siendo legibles si cambia el orden del enum |

---

<div align="center">

### 🌸 LogiTrack 🌸



</div>
