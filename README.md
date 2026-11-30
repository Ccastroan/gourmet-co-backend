# Gourmet & Co. - Backend

API REST de la tienda Gourmet & Co. Proyecto académico para DSY1104.

Frontend: https://github.com/Ccastroan/gourmet-co

## Tecnologías
- Spring Boot 4.1.2 (compila para Java 17)
- MongoDB Atlas
- Spring Security con JWT y BCrypt
- Swagger UI

## Funciones
- Registro e inicio de sesión
- Renovación del token (sesión de 8 horas como máximo)
- Roles: ADMIN, VENDEDOR y CLIENTE
- CRUD de productos (escritura solo para ADMIN)
- Creación de pedidos (CLIENTE y ADMIN)
- Consulta de órdenes (ADMIN y VENDEDOR)

## Cómo ejecutarlo
Se necesita un JDK 17 o superior y una base de datos en MongoDB Atlas.

1. Definir `JAVA_HOME`.
2. Definir `MONGODB_URI` con la cadena de conexión. No se debe subir al repositorio.
3. Opcional: definir `JWT_SECRET` (32 caracteres o más). La clave por defecto es solo para desarrollo.
4. Ejecutar en Git Bash:

```bash
./mvnw spring-boot:run
```
La base se llama `gourmet-co`. La colección `productos` necesita un índice único en `id`.

- API: http://localhost:8081/api/v1/productos
- Swagger: http://localhost:8081/swagger-ui.html

## Pruebas
11 pruebas con JUnit: 4 unitarias de las reglas de pedidos y 7 de integración de la API, la seguridad y el JWT. El acceso a usuarios se simula, así que no necesitan MongoDB; solo hay que definir `JAVA_HOME`.

    ./mvnw test

## Pendientes
- Pruebas de integración con una base de datos real
- Publicación en un servidor