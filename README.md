# API de órdenes para un taller de laptops

API REST en Java 21, Spring Boot y PostgreSQL para registrar reparaciones, clasificarlas por categoría y consultar su estado. Cada orden empieza en `PENDIENTE` y puede avanzar a `EN_REPARACION` y luego a `LISTA`.

## Configuración local

Necesitas Java 21, PostgreSQL y Git. El proyecto incluye Maven Wrapper.

Clona el repositorio y entra en su carpeta.

```bash
git clone https://github.com/Frankly221/JAvaSpringOrdenes.git
cd JAvaSpringOrdenes
```

En Kubuntu o Ubuntu, comprueba que PostgreSQL acepte conexiones.

```bash
sudo systemctl start postgresql
pg_isready -h localhost
```

Si todavía no tienes la base `taller_db` y el usuario `taller_app`, abre `psql` con `sudo -u postgres psql`. Ejecuta una línea a la vez. Al ejecutar `\password`, ingresa y confirma la contraseña antes de continuar.

```sql
CREATE ROLE taller_app LOGIN;
\password taller_app
CREATE DATABASE taller_db OWNER taller_app;
\q
```

Crea un archivo `.env` junto a `pom.xml`, reemplaza el valor de ejemplo por la contraseña de `taller_app` y guárdalo. Git ignora este archivo.

```properties
DB_PASSWORD=tu_contraseña
```

Arranca la API. Hibernate crea o actualiza las tablas `categorias` y `ordenes` en la base local.

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Uso de la API

1. Crea una categoría y anota el `id` de la respuesta.

   ```bash
   curl -i http://localhost:8080/categorias \
     -H 'Content-Type: application/json' \
     -d '{"nombre":"Hardware"}'
   ```

2. Registra una reparación. En el ejemplo, `categoriaId` es `1`. Usa el ID que recibiste.

   ```bash
   curl -i http://localhost:8080/ordenes \
     -H 'Content-Type: application/json' \
     -d '{"nombreCliente":"Ana","equipo":"Lenovo","problemaReportado":"No enciende","categoriaId":1}'
   ```

3. Consulta las órdenes pendientes y avanza la reparación. Sustituye `1` en la URL por el ID de la orden creada.

   ```bash
   curl 'http://localhost:8080/ordenes?estado=PENDIENTE'

   curl -i -X PATCH http://localhost:8080/ordenes/1/estado \
     -H 'Content-Type: application/json' \
     -d '{"estado":"EN_REPARACION"}'
   ```

| Método y ruta | Operación |
| --- | --- |
| `POST /categorias` | Crea una categoría. |
| `GET /categorias` | Lista las categorías. |
| `GET /categorias/{id}` | Consulta una categoría. |
| `POST /ordenes` | Registra una orden en estado `PENDIENTE`. |
| `GET /ordenes` | Lista órdenes. Acepta el parámetro opcional `estado`. |
| `GET /ordenes/{id}` | Consulta una orden. |
| `PATCH /ordenes/{id}/estado` | Avanza la orden al estado siguiente. |

La API devuelve `400 Bad Request` para datos inválidos, `404 Not Found` para recursos inexistentes y `409 Conflict` cuando el cambio de estado no está permitido.

## Pruebas

Ejecuta la suite completa con PostgreSQL activo y `.env` configurado. La prueba de integración verifica la persistencia y revierte la transacción después de ejecutarse.

```bash
./mvnw test
```

Para ejecutar solo las pruebas unitarias y de los endpoints, usa el siguiente comando. Esas pruebas funcionan sin una conexión a PostgreSQL.

```bash
./mvnw -Dtest=OrdenReparacionTest,OrdenServiceTest,OrdenesApiTest test
```
