# TaskFlow API

API REST para gestionar tareas y categorías, desarrollada con Spring Boot como proyecto integrador del curso. Guarda los datos en MySQL, se documenta con Swagger UI y protege sus endpoints con JWT.

## Tecnologías

- Java 17
- Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security)
- MySQL 8
- JJWT 0.13
- springdoc-openapi (Swagger UI)
- Lombok
- JUnit 5 y MockMvc
- Docker

## Cómo ejecutarlo

### Requisitos

- JDK 17 o superior
- MySQL en `localhost:3306`

No hace falta instalar Maven, porque el proyecto incluye el wrapper. La base de datos `taskflowdb` se crea sola al arrancar.

### Pasos

```bash
git clone https://github.com/ARSCIAND/taller_API.git
cd taller_API
./mvnw spring-boot:run
```

En Windows usa `.\mvnw.cmd spring-boot:run`.

La API queda en `http://localhost:8081` y Swagger UI en `http://localhost:8081/swagger-ui.html`.

### Configuración

Estos son los valores por defecto. Se cambian con variables de entorno:

| Variable | Valor por defecto | Uso |
|---|---|---|
| `MYSQL_URL` | `jdbc:mysql://localhost:3306/taskflowdb?...` | URL de conexión |
| `MYSQL_USER` | `root` | Usuario de MySQL |
| `MYSQL_PASSWORD` | `1234` | Contraseña de MySQL |
| `TASKFLOW_JWT_SECRET` | clave de desarrollo | Firma de los tokens |
| `TASKFLOW_JWT_EXPIRATION_MS` | `28800000` (8 horas) | Duración del token |
| `TASKFLOW_AUTH_USERNAME` | `admin` | Usuario de acceso |
| `TASKFLOW_AUTH_PASSWORD` | `admin123` | Contraseña de acceso |
| `TASKFLOW_CORS_ALLOWED_ORIGINS` | `http://localhost:3000,http://localhost:5173` | Orígenes permitidos, separados por comas |

> Las credenciales por defecto son solo para desarrollo local. En un despliegue real hay que reemplazarlas.

## Cómo usar la API

1. Inicia sesión para obtener un token:

   ```bash
   curl -X POST http://localhost:8081/api/v1/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}'
   ```

2. Envía el token en las demás peticiones:

   ```bash
   curl http://localhost:8081/api/v1/tasks -H "Authorization: Bearer <token>"
   ```

En Swagger UI, pega el token en el botón **Authorize**.

## Endpoints

Todos requieren token, excepto el login y la documentación.

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Iniciar sesión y obtener un token |
| `GET` | `/api/v1/tasks` | Listar tareas (filtros `completed` y `search`) |
| `GET` | `/api/v1/tasks/{id}` | Consultar una tarea |
| `POST` | `/api/v1/tasks` | Crear una tarea |
| `PUT` | `/api/v1/tasks/{id}` | Actualizar una tarea |
| `PATCH` | `/api/v1/tasks/{id}/complete` | Marcar una tarea como completada |
| `DELETE` | `/api/v1/tasks/{id}` | Eliminar una tarea |
| `GET` | `/api/v1/categories` | Listar categorías |
| `GET` | `/api/v1/categories/{id}` | Consultar una categoría |
| `POST` | `/api/v1/categories` | Crear una categoría |
| `PUT` | `/api/v1/categories/{id}` | Actualizar una categoría |
| `DELETE` | `/api/v1/categories/{id}` | Eliminar una categoría |
| `GET` | `/api/v1/stats` | Estadísticas de las tareas |
| `GET` | `/api/v1/health` | Estado del servicio |
| `GET` | `/api/v1/health/mensaje` | Devolver el texto recibido en `mensaje` |

Los errores usan siempre el mismo formato JSON: `status`, `error`, `message`, `path`, `timestamp` y, si falla la validación, `validationErrors`.

## Estructura

```
src/main/java/com/taskflow/api/
├── config/       Seguridad, CORS y OpenAPI
├── controller/   Endpoints REST
├── dto/          Objetos de entrada y salida
├── exception/    Excepciones y manejo global de errores
├── model/        Entidades JPA
├── repository/   Acceso a datos
├── security/     Generación y validación de JWT
└── service/      Lógica de negocio
```

## Talleres

El historial se organizó por taller al publicar el repositorio: cada uno tiene su commit y su etiqueta, y el proyecto compila y pasa sus tests en todos ellos.

| Taller | Tema | Etiqueta |
|---|---|---|
| 1.1 | Configuración inicial y health check | [`taller-1.1`](https://github.com/ARSCIAND/taller_API/tree/taller-1.1) |
| 1.2 | Inyección de dependencias y estadísticas | [`taller-1.2`](https://github.com/ARSCIAND/taller_API/tree/taller-1.2) |
| 2.1 | Entidades JPA con H2 | [`taller-2.1`](https://github.com/ARSCIAND/taller_API/tree/taller-2.1) |
| 2.2 | MySQL y repositorios JPA | [`taller-2.2`](https://github.com/ARSCIAND/taller_API/tree/taller-2.2) |
| 3.1 | Diseño REST, DTOs y `ResponseEntity` | [`taller-3.1`](https://github.com/ARSCIAND/taller_API/tree/taller-3.1) |
| 3.2 | Documentación con Swagger / OpenAPI 3 | [`taller-3.2`](https://github.com/ARSCIAND/taller_API/tree/taller-3.2) |
| 4.1 | Manejo global de excepciones y validaciones | [`taller-4.1`](https://github.com/ARSCIAND/taller_API/tree/taller-4.1) |
| 5.1 | Spring Security y JWT | [`taller-5.1`](https://github.com/ARSCIAND/taller_API/tree/taller-5.1) |
| 5.2 | Políticas CORS | [`taller-5.2`](https://github.com/ARSCIAND/taller_API/tree/taller-5.2) |
| 6.1 | Despliegue con Docker, Render y Aiven | [`taller-6.1`](https://github.com/ARSCIAND/taller_API/tree/taller-6.1) |

Para ver el código de un taller: `git checkout taller-3.1`. Para volver al final: `git checkout main`.

## Tests

```bash
./mvnw test
```

Necesitan MySQL en marcha. Los que escriben datos revierten sus cambios al terminar.

## API publicada

La API está desplegada en Render y usa una base de datos MySQL en Aiven.

| Recurso | Enlace |
|---|---|
| Swagger UI | https://taskflow-api-prod-a0xa.onrender.com/swagger-ui.html |
| API en Render | https://taskflow-api-prod-a0xa.onrender.com |
| Base de datos MySQL en Aiven | `mysql-taskflow-db-andrescamiloanayag-6bea.b.aivencloud.com:26580` (base de datos `defaultdb`, conexión SSL) |

Para probar los endpoints protegidos en Swagger:

1. Ejecuta `POST /api/v1/auth/login` con el usuario `admin` y la contraseña de producción. Es distinta de `admin123`.
2. Copia el `token` de la respuesta.
3. Pulsa **Authorize**, pega solo el token (sin la palabra `Bearer`) y confirma.
4. Prueba `GET /api/v1/tasks` y `POST /api/v1/tasks`.

En el plan gratuito, Render apaga la API tras 15 minutos sin uso. La primera petición después de eso tarda cerca de un minuto en responder.

## Despliegue en Render y Aiven

El `Dockerfile` compila la aplicación y la ejecuta con la memoria limitada para el plan gratuito de Render (512 MB). El perfil `prod` (`application-prod.yaml`) lee las credenciales del entorno.

1. Crea un servicio MySQL en [Aiven](https://aiven.io) y copia sus datos de conexión. Aiven ya no ofrece plan gratuito para MySQL; el plan **Developer** se paga con los créditos de prueba, sin tarjeta.
2. En [Render](https://render.com), crea un **Web Service** a partir de este repositorio, con runtime **Docker** e instancia **Free**.
3. Agrega estas variables de entorno:

   | Variable | Valor |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `SPRING_DB_URL` | `jdbc:mysql://<host>:<puerto>/defaultdb?sslmode=require` |
   | `SPRING_DB_USER` | Usuario de Aiven |
   | `SPRING_DB_PASSWORD` | Contraseña de Aiven |
   | `TASKFLOW_JWT_SECRET` | Texto aleatorio de 32 caracteres o más |
   | `TASKFLOW_AUTH_PASSWORD` | Contraseña del usuario `admin` |
   | `TASKFLOW_CORS_ALLOWED_ORIGINS` | Opcional: orígenes del frontend, separados por comas |

4. Cuando termine el despliegue, abre `/swagger-ui.html` en la URL pública.

Si falta una variable obligatoria, la aplicación no arranca. En el plan gratuito, la primera petición después de un rato de inactividad puede tardar cerca de un minuto.

## Licencia

[Apache License 2.0](LICENSE)
