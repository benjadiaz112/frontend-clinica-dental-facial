# Clínica Aura

Proyecto académico de Benjamin Diaz y Bikenson Fenelus para la Evaluación Parcial 3 y examen transversal

- [Backend](backend/README.md): Java 21, Spring Boot, cinco microservicios, Gateway, Swagger y MySQL con Docker.
- [Frontend](frontend/README.md): Next.js, React, catálogo, sesión por rol y reservas.
- [Documento de integración](backend/ARQUITECTURA.md): puertos, endpoints, autenticación y flujo de datos.
- [ERS del Parcial 3](frontend/ERS.docx) con los requisitos y el alcance de la aplicación actual.
- [Manual de usuario](frontend/docs/MANUAL-PARCIAL-3.md) con el recorrido y capturas.
- [Pruebas del backend](backend/PRUEBAS.md) con los comandos de JUnit y Mockito.

## Entregables del proyecto

- [Repositorio y carpeta del frontend](frontend/)
- [Repositorio y carpeta del backend](backend/)
- [Descargar proyecto frontend comprimido](entregables/clinica-aura-frontend.zip)
- [Descargar proyecto backend comprimido](entregables/clinica-aura-backend.zip)
- [Documento ERS](frontend/ERS.docx)
- [Manual de usuario con capturas](frontend/docs/Manual-de-usuario-Clinica-Aura.pdf)
- [Informe de cobertura del testing](backend/INFORME-COBERTURA.md)
- [Documentación de las APIs](backend/API.md)
- [Documento de APIs e integración](backend/ARQUITECTURA.md)

Swagger está disponible en [localhost:8080](http://127.0.0.1:8080/swagger-ui.html) cuando el Gateway y los servicios están en ejecución. Los dos enlaces de repositorio apuntan a carpetas del mismo repositorio público.

## Funcionalidades

- Consultar el catálogo de tratamientos y las páginas informativas.
- Iniciar sesión como paciente o administrador con una cuenta de demostración.
- Reservar una evaluación, consultar las reservas propias y cancelarlas.
- Crear, editar y eliminar tratamientos desde la web como administrador.
- Crear profesionales y asociarlos a tratamientos mediante Swagger como administrador.

## Tecnologías utilizadas

| Tecnología | Uso en el proyecto |
| --- | --- |
| React y JSX | Construyen los componentes y las pantallas de la web. |
| Next.js | Organiza las rutas de la web y reenvía las peticiones de la API al Gateway. |
| JavaScript y CSS | Gestionan datos, peticiones y estilos de la interfaz. |
| Node.js y npm | Ejecutan Next.js e instalan las dependencias del frontend. |
| Java 21 y Spring Boot | Implementan las aplicaciones del backend y sus endpoints REST. |
| Spring Cloud Gateway | Recibe las peticiones y las dirige al microservicio correspondiente. |
| Spring Security, JWT y BCrypt | Verifican permisos, autentican peticiones y guardan contraseñas como hashes. |
| Spring JDBC y MySQL | Consultan y guardan los datos de cada microservicio. |
| Docker Compose | Inicia MySQL y conserva los datos en un volumen. |
| Swagger y OpenAPI | Documentan las operaciones REST y permiten probarlas. |
| Maven, JUnit y Mockito | Compilan el backend y ejecutan pruebas Java. |
| QUnit | Ejecuta las pruebas de validación que se conservan en el frontend. |

## Arquitectura y conexión

El navegador abre el frontend en el puerto 3000. La web realiza peticiones con fetch a rutas /api. La configuración rewrites de [next.config.mjs](frontend/next.config.mjs) las reenvía al Gateway en el puerto 8080. El Gateway reconoce la ruta, la envía al microservicio correspondiente y devuelve la respuesta en JSON.

Navegador → Next.js → Gateway → Microservicio → MySQL

Cada microservicio guarda sus datos en una base propia dentro de la instancia local de MySQL.

| Aplicación | Puerto | Función |
| --- | ---: | --- |
| MySQL | 3306 | Guarda las cinco bases de datos. |
| Gateway | 8080 | Recibe y dirige las peticiones a los servicios. |
| Usuarios | 8081 | Gestiona las cuentas, los roles y la sesión. |
| Tratamientos | 8082 | Gestiona el catálogo y su CRUD. |
| Profesionales | 8083 | Consulta, crea y asocia profesionales a tratamientos. |
| Agenda | 8084 | Genera horarios de demostración y controla su disponibilidad. |
| Reservas | 8085 | Guarda, consulta y cancela las reservas de pacientes. |
| Next.js | 3000 | Muestra la web y se comunica con la API. |

El módulo backend/comun contiene configuración compartida, incluida la seguridad. Se incorpora a los microservicios al compilar.

## Datos, sesión y roles

Docker Compose inicia MySQL. Al crear el volumen por primera vez, [iniciar.sh](backend/mysql/iniciar.sh) crea las cinco bases y sus usuarios. Cada servicio configura su conexión en src/main/resources/application.properties y crea sus tablas con schema.sql.

Al iniciar sesión, Usuarios comprueba la contraseña con BCrypt y entrega un JWT firmado con el correo y el rol. El frontend lo usa en las solicitudes protegidas. La sesión se puede renovar al recargar mediante una cookie HttpOnly. La cuenta ADMIN gestiona tratamientos y profesionales, y PACIENTE puede crear y cancelar sus propias reservas.

Al reservar, Reservas valida el tratamiento y el profesional. Agenda ocupa el horario mediante una actualización condicional para que una sola solicitud lo consiga. Al consultar un profesional existente, Agenda prepara los horarios de demostración de los próximos siete días y mantiene los bloques ya ocupados.

## Pruebas

Desde backend, ejecuta las pruebas unitarias Java con `mvn test`.

Con el frontend, el Gateway, los servicios y MySQL activos, y las variables de prueba cargadas, ejecuta la prueba de integración desde backend con `AURA_PRUEBA_INTEGRACION=true mvn -pl gateway test`.

Desde frontend, `npm test` ejecuta las pruebas QUnit. Para verlas en el navegador, usa `npm run test:web` y abre [las pruebas](http://127.0.0.1:4000/tests/index.html).

## Arranque local

Necesitas **JDK 21**, **Maven**, **Docker con Compose** y **Node.js 24 con npm**. Abre la carpeta que contiene `backend/` y `frontend/`.

### 1. MySQL y backend

Si es la primera vez, sigue la [configuración inicial del backend](backend/README.md#arranque-local-sin-xampp) para crear las variables de entorno y las cuentas de prueba. Guarda las variables en `~/.clinica-aura-local.env` para los próximos arranques.

Abre Docker Desktop y ejecuta estos comandos en una terminal Bash:

```bash
cd backend
source ~/.clinica-aura-local.env
docker compose up -d --wait mysql
mvn package
bash iniciar-local.sh
```

Deja abierta la terminal. El Gateway escucha en el puerto `8080` y los cinco microservicios usan los puertos `8081` a `8085`.

Si usas **Spring Boot Dashboard** de VS Code, puedes pulsar **Start** en `gateway`, `usuarios`, `tratamientos`, `profesionales`, `agenda` y `reservas`. Si tienes configurada la tarea de preparación de MySQL en el panel, se ejecuta antes de arrancar los servicios que lo necesitan. De lo contrario, inicia MySQL primero y configura las variables de entorno de cada servicio según la guía del backend. Usa este método como alternativa a `bash iniciar-local.sh`.

### 2. Frontend

Abre otra terminal en la carpeta raíz del proyecto y ejecuta:

```bash
cd frontend
npm ci
npm run dev -- --hostname 127.0.0.1
```

Abre la web con el enlace de la sección de demostración. Ejecuta `npm ci` la primera vez o cuando cambien las dependencias.

SE UTILIZO LA HERRAMIENTA GITHUB COPILOT PARA LAS REDACCIONES DE TEXTO.

## Acceso local para la demostración

- [Web de Clínica Aura](http://127.0.0.1:3000)
- [Swagger del Gateway](http://127.0.0.1:8080/swagger-ui.html)

En la web, abre **Mi sesión** e inicia sesión con una de estas cuentas locales de demostración.

- **Administrador** ` admin@clinica.test ` · Contraseña ` 76caf9c611e51a338b9a6c54b577cefc `
- **Paciente** ` paciente@clinica.test ` · Contraseña ` 042828cd5189840d81e02e78e7b4d695 `

Estas claves corresponden a la base local usada en la demostración. Si creas una base nueva, usa las claves que definas durante su configuración.
