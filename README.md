## Producto 4 - API REST con JWT

En el Producto 4 se amplía la aplicación Spring Library
desarrollada durante los productos anteriores.

Se incorporan endpoints REST públicos y protegidos,
autenticación mediante JWT, control de acceso por roles
y documentación mediante OpenAPI y Swagger UI.

### Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Security
- JWT (HS256)
- Spring Data JPA
- MySQL
- Docker Compose
- Maven
- Swagger UI
- Postman

### Configuración del entorno

Desde CMD en Windows, configurar las variables de entorno:

```cmd
set "BIBLIO_DB_PASSWORD=TU_CONTRASENA_MYSQL"
set "BIBLIO_DB_ROOT_PASSWORD=TU_CONTRASENA_ROOT"
set "BIBLIO_DEMO_ADMIN_PASSWORD=TU_CONTRASENA_ADMIN"
set "BIBLIO_DEMO_USER_PASSWORD=TU_CONTRASENA_USER"
```

Generar una clave JWT aleatoria de 256 bits:

```cmd
for /f "delims=" %i in ('powershell -NoProfile -Command "$b=New-Object byte[] 32; $r=[System.Security.Cryptography.RandomNumberGenerator]::Create(); $r.GetBytes($b); [Convert]::ToBase64String($b); $r.Dispose()"') do @set "BIBLIO_JWT_SECRET=%i"
```

Las contraseñas de demostración son opcionales y permiten
crear las siguientes cuentas si no existen previamente:

- Administrador: admin@biblioteca.local
- Usuario: usuario@biblioteca.local

En una base de datos existente, las credenciales de MySQL
deben coincidir con las configuradas anteriormente.

### Ejecución en local

Desde la misma terminal:

```cmd
docker compose up -d mysql
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

Esperar a que MySQL esté disponible antes de ejecutar Maven.

### Direcciones de acceso

- Aplicación web: http://localhost:8090
- Swagger UI: http://localhost:8090/swagger-ui/index.html
- OpenAPI: http://localhost:8090/v3/api-docs
- MySQL: localhost:3310

### Endpoints REST

| Método | Endpoint | Acceso |
|---|---|---|
| GET | /api/public/libros | Público |
| GET | /api/public/libros/{id} | Público |
| POST | /api/auth/login | Público |
| GET | /api/libros | USER y ADMIN |
| GET | /api/prestamos | USER y ADMIN |
| GET | /api/usuarios | ADMIN |

### Autenticación

Para acceder a los endpoints protegidos es necesario
obtener un token JWT mediante POST /api/auth/login,
proporcionando el correo electrónico y la contraseña.

El token debe incluirse en la cabecera Authorization:

Authorization: Bearer TOKEN_JWT

Los tokens tienen una duración de una hora.

### Seguridad y privacidad

- Contraseñas de usuarios almacenadas mediante BCrypt.
- Tokens JWT firmados mediante HS256.
- Claves y credenciales configuradas mediante variables de entorno.
- API REST sin sesiones.
- Control de acceso mediante roles USER y ADMIN.
- Los usuarios únicamente pueden consultar sus propios préstamos.
- Los administradores pueden consultar todos los préstamos.
- Utilización de DTO para controlar los datos devueltos en JSON.

### Comprobaciones realizadas

- Acceso a endpoints públicos: HTTP 200.
- Acceso protegido sin autenticación: HTTP 401.
- Autenticación correcta mediante JWT: HTTP 200.
- Acceso sin los permisos necesarios: HTTP 403.
- Acceso autorizado mediante JWT: HTTP 200.
- Documentación de seis endpoints mediante Swagger UI.
- Compilación y ejecución de pruebas con Maven.