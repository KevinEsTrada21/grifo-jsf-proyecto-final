# Sistema de Cierre de Turno — E.S. RUBY & BK S.A.C (JSF 4.0)

Proyecto Final del curso **Desarrollo Web Integrado (UTP)**: reingeniería completa de la aplicación web de **Cierre de Turno** (anteriormente en JSP/Servlets) a **Jakarta Faces (JSF 4.0)** con plantillas Facelets, internacionalización en tiempo de ejecución (ES/EN), CRUD completo sobre SQLite e integración con una **API REST externa (Decolecta: RENIEC DNI y Tipo de Cambio SUNAT)**.

---

## Características principales

- **Plantillas Facelets sin código duplicado:** plantilla maestra (`WEB-INF/templates/plantilla.xhtml`) y fragmentos reutilizables (`navbar`, `mensajes`, `footer`, `formulario-cierre`) aplicados a **todas** las vistas `.xhtml`.
- **Internacionalización completa (i18n):** 100 % de textos externalizados en `messages_es.properties` (por defecto) y `messages_en.properties`, con cambio de idioma en vivo desde el navbar mediante `LocaleBean` (`@SessionScoped`), incluyendo fechas, formatos numéricos, turnos, estados de caja y reglas de bonos.
- **Expression Language y AJAX (`f:ajax`):** recálculo en vivo en servidor contra `CalculoService` (sin lógica en JavaScript), validaciones declarativas (`required`, `f:validateDoubleRange`, `f:validateLongRange`, `f:validateRegex`) y patrón **Post-Redirect-Get** (`faces-redirect=true`).
- **CRUD completo con transacciones ACID:**
  - **Cierres de turno:** Crear, Listar con filtros, Ver detalle, **Editar/Actualizar** (transacción atómica sobre `cierre_turno` y `lectura_manguera`) y Eliminar (`ON DELETE CASCADE`).
  - **Catálogo de Gríferos:** Crear, Listar, Editar y Eliminar, integrado con el selector de grífero del cierre de turno.
- **Integración con API REST real (Decolecta):**
  - **RENIEC por DNI** (`GET https://api.decolecta.com/v1/reniec/dni?numero={dni}`): autocompleta nombres y apellidos al registrar gríferos, con manejo visible de errores (DNI inválido, DNI no encontrado, token faltante/inválido, límite de peticiones y sin conexión/timeout) y respaldo de ingreso manual.
  - **Tipo de Cambio SUNAT** (`GET https://api.decolecta.com/v1/tipo-cambio/sunat`): widget informativo USD/PEN en la vista de cierre con refresco por AJAX.
- **Interfaz moderna y responsive:** Bootstrap 5.3.3 y Bootstrap Icons 1.11.3 servidos localmente vía WebJars + hoja de estilos unificada `resources/css/grifo.css`.

---

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 (LTS) |
| Presentación | Jakarta Faces 4.0 (Mojarra 4.0.30) + Facelets |
| Inyección y Scopes | CDI 4.0 (Weld Servlet Shaded 5.1.2.Final) |
| Contenedor Web | Apache Tomcat 10.1 (ejecutado con `cargo-maven3-plugin`) |
| Interfaz | Bootstrap 5.3.3 + Bootstrap Icons 1.11.3 (WebJars) + CSS unificado |
| Persistencia | SQLite (`sqlite-jdbc 3.46.0.0`) con JDBC y `PreparedStatement` |
| Cliente REST / JSON | `java.net.http.HttpClient` (JDK 17) + Google Gson 2.11.0 |
| Construcción | Apache Maven 3.9+ |

---

## Arquitectura del proyecto

```text
src/main/
├── java/com/utp/
│   ├── bean/        # Managed Beans CDI (@ViewScoped, @SessionScoped)
│   ├── controller/  # InicioAppListener (inicialización de tablas SQLite)
│   ├── dao/         # Acceso a datos JDBC + transacciones (CierreTurnoDAO, GriferoDAO)
│   ├── dto/         # Objetos de transferencia (CierreTurnoDTO, GriferoDTO, etc.)
│   ├── facade/      # Fachadas (CierreFacade, GriferoFacade)
│   ├── service/     # Reglas de negocio (CalculoService) y clientes REST (ReniecService, TipoCambioService)
│   └── util/        # ConexionBD, MensajesUtil
├── resources/
│   ├── db.properties
│   └── i18n/        # messages_es.properties y messages_en.properties
└── webapp/
    ├── cierre.xhtml, editar.xhtml, historial.xhtml, detalle.xhtml, griferos.xhtml
    ├── resources/   # css/grifo.css e img/estacion_ruby_bk.jpg
    ├── META-INF/    # context.xml (BeanManager de Weld para Tomcat 10.1)
    └── WEB-INF/     # web.xml, faces-config.xml, beans.xml y templates/
```

---

## Requisitos previos

- **JDK 17** o superior (`java -version`).
- **Apache Maven 3.9+** (`mvn -version`) o **IntelliJ IDEA** (incluye Maven integrado).
- Conexión a internet la primera vez para descargar dependencias y Tomcat 10.1 (y para consultar la API externa de Decolecta).

---

## Configuración del token de la API REST (Decolecta)

El token nunca se guarda en el repositorio ni en el código fuente:

1. Crea una cuenta gratuita en [https://decolecta.com](https://decolecta.com) y genera tu token en tu perfil (`https://decolecta.com/profile`).
2. Copia el archivo `config.example.properties` de la raíz del proyecto y renómbralo a `config.properties`.
3. Coloca tu token dentro de `config.properties`:
   ```properties
   decolecta.token=sk_TU_TOKEN_REAL
   ```
4. El archivo `config.properties` está incluido en `.gitignore` para proteger tu credencial. Si no se configura token o no hay conexión, el sistema muestra un aviso controlado y permite ingresar los datos del grífero manualmente.

---

## Base de datos y datos de ejemplo

Al iniciar la aplicación, `InicioAppListener` crea automáticamente las tablas necesarias en `database/grifo.db`.

Si deseas precargar los **4 gríferos y 4 cierres de demostración** (cuadrada, sobrante nocturno, tolerancia y faltante descuadrado), ejecuta el script `database/script.sql` sobre `database/grifo.db` (por ejemplo con SQLite CLI o DB Browser for SQLite):

```bash
sqlite3 database/grifo.db < database/script.sql
```

---

## Cómo ejecutar el proyecto (un solo comando)

Desde la raíz del proyecto:

```bash
mvn clean package cargo:run
```

> **Nota (Windows con IntelliJ IDEA):** Si `mvn` no está en el `PATH` del sistema, puedes ejecutar el mismo comando desde la pestaña **Maven** de IntelliJ o invocando el `mvn.cmd` incluido en IntelliJ.

El plugin **Cargo** descarga automáticamente Apache Tomcat 10.1 (solo la primera vez, en `~/.cargo/downloads`), despliega `grifo-jsf.war` y levanta el servidor en el puerto **8081**.

---

## URLs de la aplicación

| Pantalla | URL |
|---|---|
| Nuevo Cierre de Turno (inicio) | `http://localhost:8081/grifo-jsf/cierre.xhtml` |
| Historial de Cierres | `http://localhost:8081/grifo-jsf/historial.xhtml` |
| Gestión de Gríferos (API RENIEC) | `http://localhost:8081/grifo-jsf/griferos.xhtml` |
| Detalle de Cierre | `http://localhost:8081/grifo-jsf/detalle.xhtml?id=1` |
| Editar Cierre | `http://localhost:8081/grifo-jsf/editar.xhtml?id=1` |

Para detener el servidor presiona `Ctrl + C` en la consola.
