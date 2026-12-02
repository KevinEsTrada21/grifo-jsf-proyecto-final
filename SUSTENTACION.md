# Guía de Sustentación — Proyecto Final JSF (E.S. RUBY & BK S.A.C)

Documento de apoyo para la defensa en vivo del Proyecto Final de **Desarrollo Web Integrado (UTP)**.

---

## 1. Guion corto de la demo en vivo (5–7 minutos)

1. **Arranque desde terminal (30 s):**
   - Ejecutar `mvn clean package cargo:run` y abrir `http://localhost:8081/grifo-jsf/cierre.xhtml`.
   - Señalar que ya **no existen vistas JSP ni Servlets**; toda la aplicación corre sobre **Jakarta Faces 4.0 (Mojarra) + CDI (Weld 5) + Apache Tomcat 10.1**.

2. **Módulo Gríferos + API REST RENIEC (`griferos.xhtml`) (1 min 30 s):**
   - Ir a **Gríferos** en el navbar.
   - Demostrar la consulta **exitosa** a la API REST real de Decolecta: ingresar un DNI válido de 8 dígitos y pulsar **Consultar RENIEC** → se autocompletan *Nombres* y *Apellidos* mediante `f:ajax` y `java.net.http.HttpClient` + Gson.
   - Demostrar el **manejo de errores**:
     - Ingresar un DNI inválido (ej. `123`) → validación `f:validateRegex` (`val.dni.formato`).
     - Ingresar un DNI inexistente (`00000000`) → mensaje controlado (`api.reniec.no_encontrado`) indicando que también puede registrarse manualmente.
   - Guardar el grífero y mostrarlo en la tabla CRUD (también se puede editar o eliminar).

3. **Nuevo Cierre de Turno + cálculo en vivo por `f:ajax` (`cierre.xhtml`) (1 min 30 s):**
   - Ir a **Nuevo Cierre**. Señalar el widget complementario de **Tipo de Cambio SUNAT (USD/PEN)** consumido vía API REST.
   - Seleccionar al grífero recién registrado (si tiene turno habitual, se sugiere automáticamente).
   - Ingresar lecturas de una manguera (ej. Gasohol 1.1: Actual `1100`, Anterior `1000`), balones GLP (`20`), Efectivo y Digital.
   - Destacar que **no hay JavaScript para cálculos**: cada cambio dispara `<f:ajax>` contra `CierreBean.recalcular()` → `CalculoService`, actualizando galones, totales, arqueo, estado de caja y reglas de bono en tiempo real.
   - Pulsar **Guardar Cierre** → redirección **Post-Redirect-Get** (`faces-redirect=true`) a `detalle.xhtml?id=...`.

4. **Detalle y Edición — CRUD completo (`detalle.xhtml` → `editar.xhtml`) (1 min):**
   - En `detalle.xhtml`, mostrar la separación correcta de galones **Gasohol** y **Diesel B5**, precios unitarios, GLP y reglas de bonos aplicadas.
   - Pulsar **Editar** (`editar.xhtml?id=...`), modificar balones GLP o efectivo para provocar un cambio de estado/bono y pulsar **Actualizar Cierre** → se ejecuta `CierreTurnoDAO.actualizar(...)` en una transacción ACID (`commit`/`rollback`) y vuelve a `detalle.xhtml`.

5. **Historial y eliminación (`historial.xhtml`) (45 s):**
   - Filtrar por grífero o fecha con AJAX, mostrar las tarjetas de resumen y los 4 estados de caja (Cuadrada, Sobrante, Tolerancia, Faltante).
   - Eliminar el cierre de prueba confirmando el diálogo (`ON DELETE CASCADE` elimina también sus filas en `lectura_manguera`).

6. **Internacionalización ES ↔ EN en vivo (45 s):**
   - Pulsar **EN** en el navbar (`LocaleBean` `@SessionScoped`) → verificar que cambian al instante el menú, títulos, etiquetas, fechas, estados de caja, turnos y reglas de bonos sin recargar ni perder la sesión.
   - Navegar entre *New Closing*, *History* y *Attendants*, y regresar a **ES**.

---

## 2. Mapa de cumplimiento de la rúbrica (archivo y línea)

| Criterio (4 pts c/u) | Evidencia exacta en el proyecto |
|---|---|
| **1. Facelets (Plantilla maestra)** | • Plantilla maestra: `src/main/webapp/WEB-INF/templates/plantilla.xhtml` (L8 `<f:view>`, L13/L30/L38 `<ui:insert>`, L20 `<h:outputStylesheet>`, L25/L29/L34 `<ui:include>`).<br>• Fragmentos reutilizables: `navbar.xhtml`, `mensajes.xhtml`, `footer.xhtml` y `formulario-cierre.xhtml` (compartido por `cierre.xhtml` y `editar.xhtml`).<br>• Todas las 5 vistas (`cierre.xhtml`, `editar.xhtml`, `historial.xhtml`, `detalle.xhtml`, `griferos.xhtml`) usan `<ui:composition template="/WEB-INF/templates/plantilla.xhtml">`. |
| **2. Resource Bundles (ES/EN)** | • Configuración JSF: `src/main/webapp/WEB-INF/faces-config.xml` (L10–L14 `<locale-config>`, L17–L20 `<resource-bundle>` con var `msg`).<br>• Bundles con paridad 100 % (172 claves c/u): `src/main/resources/i18n/messages_es.properties` y `messages_en.properties`.<br>• Cambio en vivo: `src/main/java/com/utp/bean/LocaleBean.java` (L18–L19 `@Named`/`@SessionScoped`, L42 `cambiarIdioma(...)`).<br>• Reglas de bonos externalizadas: `CalculoService.java` devuelve `List<ReglaBonoDTO>` (claves + parámetros) formateados por `LocaleBean.formatearRegla(...)`. |
| **3. EL + Managed Beans + Scopes** | • `CierreBean.java` (L19–L20 `@ViewScoped`, L63 `recalcular()` con `f:ajax`).<br>• `EditarCierreBean.java` (L18–L19 `@ViewScoped`, L70 `actualizar()`).<br>• `HistorialBean.java` (L16–L17 `@ViewScoped`).<br>• `DetalleBean.java` (L13–L14 `@ViewScoped` + `f:viewParam` / `f:viewAction`).<br>• `GriferoBean.java` (L18–L19 `@ViewScoped`, L52 `consultarReniec()`).<br>• `LocaleBean.java` (L19 `@SessionScoped`) y `TipoCambioBean.java` (L13 `@SessionScoped`).<br>• Validadores JSF (`required`, `f:validateDoubleRange`, `f:validateLongRange`, `f:validateRegex`) y PRG (`faces-redirect=true`). |
| **4. Integración API REST (JSON)** | • `src/main/java/com/utp/service/ReniecService.java` (L19 endpoint Decolecta `/v1/reniec/dni`, L27 `consultarPorDni`, L62 `interpretarRespuesta` con manejo de HTTP 200/401/403/404/422/429 y timeout/sin conexión usando `HttpClient` + Gson).<br>• `src/main/java/com/utp/service/TipoCambioService.java` (consumo complementario de `/v1/tipo-cambio/sunat`).<br>• `src/main/java/com/utp/service/ConfigApiUtil.java` lee `decolecta.token` desde `config.properties` (fuera de Git; plantilla en `config.example.properties`). |
| **5. Reingeniería, CRUD y GitHub** | • 100 % migrado a JSF (0 archivos `.jsp`, 0 Servlets MVC).<br>• CRUD completo de `cierre_turno` en `CierreTurnoDAO.java` (L43 `insertar`, L88 `actualizar` con transacción ACID, L137 `buscarPorId` con corrección de separación Gasohol/Diesel, L186 `eliminar`) + CRUD completo de `grifero` en `GriferoDAO.java`.<br>• CSS unificado en `resources/css/grifo.css` + Bootstrap 5.3 WebJars.<br>• `database/script.sql`, `README.md`, `.gitignore` y repositorio Git limpio. |

---

## 3. Quince posibles preguntas del docente (con respuesta)

1. **¿Cuál es la diferencia entre `@ViewScoped` y `@SessionScoped` y dónde usaste cada uno?**
   `@ViewScoped` mantiene la instancia del bean mientras el usuario permanece interactuando con la misma vista (por ejemplo, en `CierreBean`, `EditarCierreBean`, `GriferoBean` e `HistorialBean` al hacer llamadas `f:ajax`), y se destruye al navegar a otra página. `@SessionScoped` vive durante toda la sesión HTTP del usuario entre distintas páginas; por eso se usa en `LocaleBean` (para recordar el idioma ES/EN en toda la app) y `TipoCambioBean` (para cachear el tipo de cambio del día).

2. **¿Por qué todos los beans `@ViewScoped` y `@SessionScoped` implementan `Serializable`?**
   Porque CDI/Weld puede pasivar o serializar beans de alcances de larga duración (sesión o vista) entre peticiones o reinicios del contenedor. Si no implementan `Serializable`, Weld lanza un error de despliegue.

3. **¿Cómo funciona la plantilla maestra Facelets (`ui:composition`, `ui:insert`, `ui:define`, `ui:include`)?**
   `plantilla.xhtml` define el esqueleto HTML común y marca espacios reemplazables con `<ui:insert name="titulo">`, `contenido` y `scripts`, además de incrustar bloques repetitivos con `<ui:include>` (`navbar`, `mensajes`, `footer`). Cada vista usa `<ui:composition template="/WEB-INF/templates/plantilla.xhtml">` y rellena esos espacios con `<ui:define>`, logrando cero duplicación de `<head>` o barra de navegación.

4. **¿Por qué extrajiste `formulario-cierre.xhtml` como un fragmento con `ui:param`?**
   Porque las pantallas de **Nuevo Cierre** (`cierre.xhtml`) y **Editar Cierre** (`editar.xhtml`) comparten exactamente los mismos campos de mangueras, GLP, arqueo y tarjetas de resumen. Al usar `<ui:include>` pasando `<ui:param name="bean" value="#{cierreBean}"/>` o `#{editarCierreBean}`, evitamos duplicar más de 250 líneas de XHTML.

5. **¿Cómo resuelve JSF el idioma y cómo lograste cambiarlo en tiempo de ejecución sin romper formularios?**
   En `faces-config.xml` declaramos `<locale-config>` (`es` por defecto, `en` soportado) y `<resource-bundle>` (`i18n.messages` como `msg`). En `plantilla.xhtml`, `<f:view locale="#{localeBean.locale}">` enlaza la vista al idioma de sesión. Los botones ES/EN del navbar tienen `immediate="true"`, lo cual ejecuta la acción `cambiarIdioma` antes de la fase de validación para poder cambiar de idioma incluso con un formulario a medio llenar.

6. **¿Por qué refactorizaste `CalculoService` si la consigna pedía reutilizar la lógica de negocio?**
   Las reglas matemáticas y de bonos (meta > S/ 3,000, bono S/ 50, nocturno S/ 20, anulación si faltante > S/ 5) siguen intactas. Solo se eliminaron las cadenas de texto fijas en español de `generarReglas()` y `estadoCaja`, reemplazándolas por claves del Resource Bundle (`ReglaBonoDTO` + parámetros) para que las explicaciones también se traduzcan al inglés en vivo.

7. **¿Cómo reemplazaste el cálculo con JavaScript por JSF puro (`f:ajax`)?**
   Cada campo numérico (precios, lecturas, GLP, efectivo, digital) y el selector de turno tienen `<f:ajax event="change" listener="#{bean.recalcular}" execute="..." render="..."/>`. Al salir del campo, JSF envía solo el bloque numérico al servidor, ejecuta `CalculoService.calcular(...)` y actualiza únicamente las etiquetas de galones, subtotales y resumen sin recargar la página ni disparar validaciones de campos aún vacíos.

8. **¿Qué es el patrón Post-Redirect-Get (PRG) y dónde lo aplicaste?**
   Al guardar o actualizar un cierre, el método de acción devuelve `"/detalle.xhtml?id=" + id + "&faces-redirect=true"` después de marcar `flash.setKeepMessages(true)` en `MensajesUtil`. Esto hace una redirección HTTP 302 hacia un GET limpio, evitando que pulsar F5 duplique el registro en la base de datos y conservando el mensaje de confirmación.

9. **¿Cómo se consume la API REST externa y qué librería usaste para JSON?**
   En `ReniecService` (y `TipoCambioService`) se usa el cliente HTTP nativo de Java 17 (`java.net.http.HttpClient`) enviando una petición `GET` con cabecera `Authorization: Bearer <token>` y timeouts de conexión (6 s) y lectura (8 s). La respuesta JSON se analiza con **Google Gson** (`JsonParser`), soportando tanto nombres de campo de Decolecta v1 (`first_name`, `first_last_name`, `second_last_name`) como equivalentes en español.

10. **¿Cómo manejas los errores de la API externa durante una caída o fallo?**
    `ReniecService` devuelve un `ReniecResultadoDTO` tipado que distingue: DNI inválido (≠ 8 dígitos), token faltante en `config.properties`, token inválido/rechazado (`401`/`403`), DNI no encontrado (`404`/`422`), límite de peticiones (`429`) y sin conexión/timeout (`IOException`). `GriferoBean` traduce cada caso a un `FacesMessage` internacionalizado visible al usuario, y los campos *Nombres* y *Apellidos* siguen editables para ingresar datos a mano sin bloquear la operación.

11. **¿Dónde se guarda el token de la API y por qué no está en el código ni en GitHub?**
    Se guarda en `config.properties` en la raíz del proyecto, listado en `.gitignore`. En tiempo de ejecución lo lee `ConfigApiUtil` (usando la propiedad `-Dgrifo.config.path` o la carpeta raíz). En el repositorio solo se sube `config.example.properties` con un valor de ejemplo (`sk_TU_TOKEN_AQUI`), evitando fugas de credenciales.

12. **¿Por qué se mantienen los patrones DAO y Façade en JSF?**
    **DAO** (`CierreTurnoDAO`, `GriferoDAO`) aísla las consultas SQLite y transacciones ACID de la lógica de negocio; si mañana migramos de SQLite a PostgreSQL, solo cambia la capa DAO. **Façade** (`CierreFacade`, `GriferoFacade`) ofrece un punto único y simple a los Managed Beans para coordinar cálculo + persistencia o DAO + API REST sin que el bean conozca detalles internos.

13. **¿Cómo aseguras integridad al insertar o editar un cierre con varias mangueras?**
    Tanto `CierreTurnoDAO.insertar()` como `CierreTurnoDAO.actualizar()` desactivan `autoCommit`, actualizan la cabecera `cierre_turno` y sus 6 filas en `lectura_manguera` en lote (`executeBatch`), y ejecutan `cn.commit()`. Si cualquier sentencia falla, el bloque `catch` ejecuta `cn.rollback()`, garantizando atomicidad (ACID). Además, la FK tiene `ON DELETE CASCADE` con `PRAGMA foreign_keys = ON`.

14. **¿Qué defecto del APF2 corregiste en `CierreTurnoDAO` al leer un cierre?**
    En el proyecto anterior, `mapearCierre()` asignaba `total_galones` únicamente a `totalGalonesGasohol` y la tabla `cierre_turno` no guardaba precios unitarios ni balones GLP. Ahora se persisten esos campos (con migración automática `ALTER TABLE` si la BD ya existía) y `buscarPorId()` recalcula por separado los galones y soles de Gasohol y Diesel a partir de `lectura_manguera`.

15. **¿Qué medidas de seguridad básica implementa la aplicación?**
    Todas las consultas SQL usan `PreparedStatement` con parámetros `?` (prevención de inyección SQL); JSF escapa automáticamente las salidas HTML en `h:outputText` y expresiones EL (prevención de XSS); los errores de BD o API nunca muestran *stack traces* al usuario; y las credenciales viven fuera de Git en `config.properties`.
