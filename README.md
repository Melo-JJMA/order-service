# DistriLink · Order Service

API de pedidos de DistriLink. Usa Java 21, Spring Boot, MySQL 8 y Flyway. El servicio escucha en el puerto `8083` y usa su propio esquema `order_db`.

## Ejecutar en local

1. Arranca MySQL 8 y configura las variables de entorno `DB_USER` y `DB_PASSWORD` con las credenciales de desarrollo.
2. Ejecuta `sh mvnw spring-boot:run` en Linux o macOS, o `.\mvnw.cmd spring-boot:run` en PowerShell.
3. Abre Swagger en [localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html) y comprueba la salud en [localhost:8083/actuator/health](http://localhost:8083/actuator/health).

Flyway aplica las migraciones de `src/main/resources/db/migration/`. Hibernate valida que el esquema coincida con la entidad. Se puede configurar la conexión con `SPRING_DATASOURCE_URL`.

## API de pedidos

| Método | Ruta | Resultado |
|---|---|---|
| GET | `/api/orders` | Lista pedidos de más reciente a más antiguo. Admite `customerId`, `distributorId` y `status` como filtros opcionales. |
| GET | `/api/orders/{id}` | Consulta un pedido por ID. |
| POST | `/api/orders` | Crea un pedido en estado `PENDING`. Devuelve `201 Created` y el encabezado `Location`. |
| PATCH | `/api/orders/{id}/cancel` | Cancela un pedido pendiente. Repetir la operación devuelve el pedido cancelado. Un pedido en otro estado devuelve `409 Conflict`. |
| DELETE | `/api/orders/{id}` | Elimina un pedido de la API actual. Devuelve `200 OK` con `data: null`. |

Ejemplo para `POST /api/orders`:

```json
{
  "customerId": 15,
  "distributorId": 20,
  "createdAt": "2026-11-28T12:00:00",
  "status": "PENDING",
  "total": 12500.25
}
```

`OrderRequest` valida los datos de entrada y `OrderResponse` define la salida. El formato común de DistriLink contiene `success`, `data`, `error` y `meta`. CORS admite `http://localhost:5500` y `http://127.0.0.1:5500` por defecto.

La API actual cubre la cabecera del pedido. La autenticación JWT, los ítems, la validación de stock y la publicación de eventos a otros servicios requieren su integración correspondiente.

## Pruebas

Ejecuta `sh mvnw test` o `.\mvnw.cmd test`. Las pruebas unitarias cubren lógica de pedidos, contrato HTTP y CORS, usando dobles de prueba para el repositorio o el servicio.
