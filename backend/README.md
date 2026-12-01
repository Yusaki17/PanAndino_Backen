# PanAndino — backend

Servicio REST para registrar y consultar pedidos de producción. Está hecho con Java 21, Spring Boot y Spring Data JPA, siguiendo la separación sencilla que se usa en PharmaSoft. MySQL es la única parte que se ejecuta en Docker; el servicio Spring Boot se inicia desde IntelliJ.

## API

- `GET /api/pedidos?fecha=AAAA-MM-DD`: lista los pedidos del día.
- `POST /api/pedidos`: crea un pedido.
- `PUT /api/pedidos/{id}`: actualiza un pedido que aún no está en horno.
- `DELETE /api/pedidos/{id}`: elimina un pedido que aún no está en horno.

El JSON usa nombres en español y `snake_case`, por ejemplo `fecha_entrega`. La cantidad debe estar entre 1 y 50 unidades y la fecha no puede ser anterior al día actual. El backend no pide autenticación para esta entrega.

## Ejecución local

El servicio usa el puerto `18092`. MySQL publica el puerto `3307` para no ocupar el `3306` habitual: `docker compose up -d mysql`. La URL y credenciales pueden sustituirse con `DB_URL`, `DB_USER` y `DB_PASSWORD`.

```powershell
mvn spring-boot:run
```

Antes de iniciar el servicio, ejecuta el contenedor MySQL con Docker Compose. La aplicación crea o actualiza la tabla al iniciar.
