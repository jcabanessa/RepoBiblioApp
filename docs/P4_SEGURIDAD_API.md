# Producto 4: integración de seguridad JWT (Cinthia)

Adaptación de la autenticación de Cinthia-P4 al modelo de usuarios y roles de master.
Se conserva SecurityConfig.java para el login web. ApiSecurityConfig.java tiene prioridad
para /api/** y no utiliza sesiones. El servicio de usuarios del equipo proporciona las autoridades.

## Arranque local

Antes de arrancar Spring Boot, definir BIBLIO_JWT_SECRET como una clave aleatoria de al menos
32 bytes codificada en Base64. En CMD de Windows (no guardar la clave en Git):

```cmd
for /f "delims=" %i in ('powershell -NoProfile -Command "$b=New-Object byte[] 32; $r=[System.Security.Cryptography.RandomNumberGenerator]::Create(); $r.GetBytes($b); [Convert]::ToBase64String($b); $r.Dispose()"') do @set "BIBLIO_JWT_SECRET=%i"
```

Arrancar desde la misma terminal, con la base de datos configurada por el equipo.
Los tokens previos dejan de ser válidos si se cambia la clave.

## API

- POST /api/auth/login: email y password de una cuenta existente y habilitada.
- GET /api/libros: USER o ADMIN.
- GET /api/prestamos: USER (sus préstamos) o ADMIN (todos).
- GET /api/usuarios: ADMIN.

Enviar `Authorization: Bearer <token>` en las consultas protegidas. La respuesta del login
contiene token, tokenType, rol y expiresIn (3600 segundos). Un usuario puede tener varios roles.
Se espera HTTP 401 sin token válido y 403 si faltan permisos.
Los GET de `/api/public/**` quedan habilitados para los endpoints públicos del equipo;
no se publican datos personales en esas rutas. No se añaden los endpoints públicos ni Swagger
porque corresponden a otros integrantes. La documentación y las pruebas integrales quedan
pendientes de la integración del equipo. Las cuentas y contraseñas de demostración existentes
no se modifican. Para producción se requiere HTTPS y retirar credenciales de demostración;
los cambios de rol o deshabilitación no revocan automáticamente los JWT ya emitidos.
