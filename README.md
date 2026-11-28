# Clínica Aura

Proyecto académico de Benjamin Diaz y Bikenson Fenelus para la Evaluación Parcial 3.

- [Backend](backend/README.md): Java 21, Spring Boot, cinco microservicios, Gateway, Swagger y MySQL con Docker.
- [Frontend](frontend/README.md): Next.js, React, catálogo, sesión por rol y reservas.
- [Documento de integración](backend/ARQUITECTURA.md): puertos, endpoints, autenticación y flujo de datos.
- [ERS del Parcial 3](frontend/ERS.docx) con los requisitos y el alcance de la aplicación actual.
- [Manual de usuario](frontend/docs/MANUAL-PARCIAL-3.md) con el recorrido y capturas.
- [Pruebas del backend](backend/PRUEBAS.md) con los comandos de JUnit y Mockito.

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
