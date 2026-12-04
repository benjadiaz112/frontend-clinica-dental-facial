# Documentación de las APIs de Clínica Aura

La API REST recibe y devuelve JSON. El Gateway recibe las peticiones en `http://127.0.0.1:8080` y las envía al microservicio correspondiente. La web usa las rutas `/api` de Next.js, que las reenvía al Gateway. Consulta [Arquitectura e integración](ARQUITECTURA.md) para el flujo entre la web, los servicios y MySQL.

Para preparar MySQL y arrancar las aplicaciones, sigue la [guía de arranque](README.md). Con el Gateway y los cinco servicios activos, abre [Swagger](http://127.0.0.1:8080/swagger-ui.html) y elige el microservicio en **Select a definition**.

## Acceso y autorización

El servicio Usuarios valida el correo y la contraseña. Si son correctos, entrega un token JWT que incluye el rol de la cuenta. El token dura hasta cinco minutos. Los servicios comprueban su firma, vencimiento y rol.

Para probar una operación protegida en Swagger:

1. Selecciona **Usuarios** y abre `POST /api/auth/entrar`.
2. Pulsa **Try it out** y escribe el correo y la clave de una cuenta de demostración. Las cuentas se configuran según la [guía del backend](README.md).
3. Pulsa **Execute** y copia el valor del campo `token` de la respuesta.
4. Elige la definición del servicio que quieres probar, pulsa **Authorize** y pega el token sin comillas ni la palabra `Bearer`.
5. Ejecuta la operación que corresponda al rol. Si el token vence, vuelve a iniciar sesión.

El administrador gestiona tratamientos y profesionales. El paciente consulta y cancela sus propias reservas. Las consultas públicas de catálogo, profesionales y agenda se pueden usar sin token.

## Usuarios

El Gateway reenvía `/api/auth` al servicio Usuarios, en el puerto 8081.

| Método y ruta | Función | Acceso |
| --- | --- | --- |
| `POST /api/auth/entrar` | Comprueba las credenciales y devuelve el JWT, correo y rol. También entrega la cookie de renovación. | Público |
| `POST /api/auth/renovar` | Recibe la cookie de sesión y devuelve un nuevo JWT y una nueva cookie. | Cookie de sesión vigente |
| `POST /api/auth/salir` | Revoca la cookie de renovación y cierra la sesión. | Usa la cookie de sesión |

Ejemplo de cuerpo para iniciar sesión:

```json
{
  "correo": "admin@clinica.test",
  "clave": "CONTRASEÑA_DE_DEMOSTRACIÓN"
}
```

Una respuesta correcta contiene `token`, `correo` y `rol`. El navegador guarda la cookie de renovación con atributos HttpOnly y SameSite Strict. Tras cerrar sesión, un JWT emitido anteriormente sigue siendo válido hasta que vence.

## Tratamientos

El Gateway envía `/api/tratamientos` al servicio Tratamientos, en el puerto 8082.

| Método y ruta | Función | Acceso |
| --- | --- | --- |
| `GET /api/tratamientos` | Lista los tratamientos del catálogo. | Público |
| `GET /api/tratamientos/{id}` | Consulta un tratamiento por ID. | Público |
| `POST /api/tratamientos` | Crea un tratamiento. Devuelve 201 y el registro creado. | ADMIN |
| `PUT /api/tratamientos/{id}` | Actualiza los datos del tratamiento indicado. | ADMIN |
| `DELETE /api/tratamientos/{id}` | Elimina el tratamiento indicado. Devuelve 204. | ADMIN |

Ejemplo de cuerpo para crear o actualizar. En el PUT, el ID se escribe en el parámetro de la ruta:

```json
{
  "nombre": "Limpieza de demostración",
  "descripcion": "Evaluación y limpieza dental de ejemplo.",
  "imagen": "/imagenes/limpieza.jpg",
  "textoAlternativo": "Tratamiento dental",
  "precioDesde": 30000,
  "textoPrecio": "Desde $30.000"
}
```

La imagen debe usar una ruta local bajo `/imagenes/` con extensión jpg, jpeg, png o webp. El monto puede ser `null` si el precio se define por evaluación.

## Profesionales

El Gateway envía `/api/profesionales` al servicio Profesionales, en el puerto 8083.

| Método y ruta | Función | Acceso |
| --- | --- | --- |
| `GET /api/profesionales` | Lista todos los profesionales. El parámetro opcional `tratamientoId` filtra los asociados a ese tratamiento. | Público |
| `GET /api/profesionales/{id}` | Consulta un profesional por ID. | Público |
| `POST /api/profesionales` | Crea un profesional con un ID libre. Devuelve 201. | ADMIN |
| `POST /api/profesionales/{id}/tratamientos` | Asocia un profesional a un tratamiento existente. Devuelve 204. | ADMIN |

Ejemplo para crear un profesional, usando un ID que esté disponible:

```json
{
  "id": 4,
  "nombre": "Dra. Camila Rojas",
  "especialidad": "Odontología general"
}
```

Para asignarle un tratamiento, escribe el ID del profesional en la ruta y envía este cuerpo. El ID del tratamiento se puede consultar en el GET de Tratamientos:

```json
{
  "tratamientoId": 1
}
```

Al volver a consultar `GET /api/profesionales?tratamientoId=1`, aparece el profesional asociado. Si el ID elegido ya existe, la creación responde 409.

## Agenda

El Gateway envía `/api/agenda` al servicio Agenda, en el puerto 8084.

| Método y ruta | Función | Acceso |
| --- | --- | --- |
| `GET /api/agenda?profesionalId=4` | Comprueba que el profesional exista y lista sus horarios futuros libres. | Público |

Para la demostración, al consultar un profesional existente se preparan horarios a las 10:00, 12:00 y 15:00 durante los próximos siete días. Los bloques ya guardados conservan su reserva. Las operaciones `/interno/agenda/...` coordinan la ocupación y liberación entre Reservas y Agenda. Esas rutas requieren el JWT de paciente y la clave interna compartida, y el Gateway no las publica.

## Reservas

El Gateway envía `/api/reservas` al servicio Reservas, en el puerto 8085. Sus operaciones requieren un JWT de paciente.

| Método y ruta | Función | Acceso |
| --- | --- | --- |
| `GET /api/reservas` | Lista las reservas de la cuenta autenticada. | PACIENTE |
| `POST /api/reservas` | Crea una reserva y ocupa el bloque elegido. Devuelve 201. | PACIENTE |
| `DELETE /api/reservas/{id}` | Cancela una reserva propia y libera su bloque. Devuelve 204. | PACIENTE |

Para crear una reserva, primero consulta el ID del tratamiento, el profesional asociado y el ID de un bloque disponible en Agenda. El campo `id` es un UUID generado para el intento:

```json
{
  "id": "123e4567-e89b-42d3-a456-426614174000",
  "tratamientoId": 1,
  "profesionalId": 1,
  "bloqueId": 1
}
```

Usa un UUID nuevo para cada reserva y conserva el mismo si necesitas reintentar esa solicitud. El ID del bloque debe corresponder al profesional y estar disponible. Si dos solicitudes intentan ocupar el mismo bloque, Agenda permite una sola y la otra recibe 409.

## Respuestas frecuentes

| Código | Significado |
| --- | --- |
| 200 | La consulta o actualización se completó. |
| 201 | Se creó el recurso. |
| 204 | La operación se completó sin cuerpo de respuesta. |
| 400 | Los datos de la solicitud no son válidos. |
| 401 | Falta una credencial válida o la sesión venció. |
| 403 | El rol no tiene permiso para esa operación. |
| 404 | No se encontró el recurso solicitado. |
| 409 | La operación entra en conflicto con datos existentes o un horario ocupado. |
| 503 | No se pudo consultar un servicio necesario para completar la operación. |

Las operaciones CRUD se pueden comprobar con Tratamientos. Después de crear o actualizar un registro desde Swagger, recarga la página Tratamientos de la web para volver a consultar el catálogo.
