# API de franquicias

API REST para manejar franquicias, sus sucursales y los productos de cada sucursal. La hice como prueba técnica para desarrollador backend.

Está hecha con Java 21, Spring Boot 4.2 y WebFlux, guarda los datos en MongoDB y se puede levantar con Docker.

## Cómo correrlo en local

### Opción 1: todo con Docker (recomendada)

Solo necesitas Docker Desktop. Desde la raíz del proyecto:

```bash
docker compose up --build
```

Esto levanta MongoDB y la API. La primera vez se demora unos minutos descargando dependencias. Para saber si ya está arriba:

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP", ...}
```

Ese endpoint viene de Spring Boot Actuator, y también lo voy a usar como health check en la nube.

Para apagarlo: `docker compose down`, o `docker compose down -v` si también quieres borrar los datos.

### Opción 2: correr la app con Maven

Necesitas JDK 21 y un MongoDB corriendo en `localhost:27017`. Si no tienes Mongo instalado, puedes levantar solo ese contenedor:

```bash
docker compose up -d mongo
```

Y después la app:

```bash
./mvnw spring-boot:run        # Linux / Mac / Git Bash
mvnw.cmd spring-boot:run      # Windows
```

La conexión se configura con la variable de entorno `MONGODB_URI` (por defecto `mongodb://localhost:27017/franquicias`). Para conectarse a MongoDB Atlas se usa la misma variable con la cadena de conexión del clúster, que nunca va en el repositorio.

Ojo: si tienes varias versiones de Java, `JAVA_HOME` tiene que apuntar a la 21. Me pasó que tenía Java 11 por defecto y Maven fallaba con `release version 21 not supported`.

### Pruebas

```bash
./mvnw test
```

Son 62 pruebas y no necesitan MongoDB.

## Endpoints

| Método | Ruta | Qué hace | Respuesta |
|---|---|---|---|
| POST | `/api/franquicias` | Crea una franquicia | 201 |
| PATCH | `/api/franquicias/{franquiciaId}` | Cambia el nombre de la franquicia | 200 |
| POST | `/api/franquicias/{franquiciaId}/sucursales` | Agrega una sucursal | 201 |
| PATCH | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}` | Cambia el nombre de la sucursal | 200 |
| POST | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos` | Agrega un producto | 201 |
| DELETE | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}` | Elimina un producto | 204 |
| PATCH | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}/stock` | Modifica el stock | 200 |
| PATCH | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}` | Cambia el nombre del producto | 200 |
| GET | `/api/franquicias/{franquiciaId}/productos/top-stock` | Producto con más stock de cada sucursal | 200 |

### Ejemplo

Crear una franquicia:

```bash
curl -X POST http://localhost:8080/api/franquicias \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Frisby"}'
```
```json
{"id":"e1c07694-...","nombre":"Frisby","sucursales":[]}
```

Con el id que devuelve, agregar una sucursal:

```bash
curl -X POST http://localhost:8080/api/franquicias/{franquiciaId}/sucursales \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Norte"}'
```

Agregar un producto a esa sucursal:

```bash
curl -X POST http://localhost:8080/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Papas","stock":40}'
```

Cambiar el stock:

```bash
curl -X PATCH http://localhost:8080/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock":15}'
```

Y consultar el producto con más stock de cada sucursal:

```bash
curl http://localhost:8080/api/franquicias/{franquiciaId}/productos/top-stock
```
```json
[
  {"sucursalId":"78536781-...","sucursalNombre":"Norte","productoId":"4cd884d6-...","productoNombre":"Papas","stock":40},
  {"sucursalId":"12c664a7-...","sucursalNombre":"Sur","productoId":"cbfbb7eb-...","productoNombre":"Gaseosa","stock":25}
]
```

Las sucursales sin productos no salen en la lista, y si hay empate en una sucursal se devuelve solo uno.

### Errores

Los errores siempre vienen con este formato:

```json
{"estado":409,"mensaje":"Ya existe una franquicia con el nombre frisby"}
```

Devuelve 400 si los datos no son válidos (nombre vacío o de más de 50 caracteres, stock negativo o faltante, JSON mal formado), 404 si la franquicia, sucursal o producto no existe, y 409 si el nombre ya está en uso. Los nombres se comparan sin importar mayúsculas.

Si pruebas desde Windows, en PowerShell usa `curl.exe` en vez de `curl`. Desde Git Bash, curl no manda bien las tildes y la API responde 400; con Postman no pasa.

## Arquitectura

Usé arquitectura hexagonal (puertos y adaptadores):

```
src/main/java/com/franquicias
├── domain             modelo, reglas de negocio, excepciones y puertos (sin Spring)
│   ├── model
│   ├── exception
│   └── port
│       ├── in         un puerto por caso de uso
│       └── out        FranquiciaRepositoryPort
├── application        FranquiciaService: implementa los casos de uso
└── infrastructure
    ├── adapter
    │   ├── in/web     controladores REST, DTOs y manejo de errores
    │   └── out/mongo  documento, mapper y adaptador de MongoDB
    └── config         registro de beans
```

El dominio y el servicio no dependen de Spring; el servicio se registra como bean en `infrastructure/config`.

Antes de programar hice el [diagrama de clases](docs/diagrama-clases.png) y escribí las [reglas de negocio](docs/reglas-negocio.md). Las pruebas del dominio siguen esas reglas (RN-01 a RN-08).

## Decisiones de diseño

Elegí MongoDB porque una franquicia con sus sucursales y productos es básicamente un árbol, y se guarda mejor como un documento que repartida en tres tablas. Cada franquicia es un solo documento con todo adentro. Como todas las reglas (por ejemplo, no repetir nombres de sucursal) se validan desde la franquicia, solo hay un repositorio.

Las validaciones están en el dominio y no en los DTOs. No usé `@Valid` para no tener las mismas reglas en dos sitios: si llega un nombre vacío o un stock negativo, el dominio lanza la excepción y el manejador de errores la convierte en 400.

Para revisar si un nombre de franquicia ya existe uso una regex anclada (`^...$`) y escapada con `Pattern.quote`, con la opción de no distinguir mayúsculas. Sin el anclaje, "Fris" coincidiría con "Frisby", y sin escaparla un nombre con paréntesis o puntos rompería la búsqueda.

La programación reactiva era uno de los puntos extra y quería aplicarla de punta a punta: desde el controlador hasta Mongo todo devuelve `Mono` o `Flux`.

## Lo que quedó pendiente

- La unicidad del nombre de la franquicia se revisa desde la aplicación, así que dos peticiones al mismo tiempo con el mismo nombre podrían pasar las dos. Lo correcto sería un índice único en Mongo con collation que no distinga mayúsculas.
- Si dos peticiones modifican la misma franquicia a la vez, la última pisa a la primera. Se arregla con bloqueo optimista (`@Version`).
- El adaptador de Mongo lo probé a mano; faltaría automatizarlo con Testcontainers.
- No hay endpoints para listar o consultar una franquicia, porque la prueba no los pedía.

## Flujo de trabajo con Git

Cada cambio lo hice en su propia rama (`feature/*` o `docs/*`) y lo integré a `develop` con un pull request. `develop` pasa a `main` cuando hay una versión lista. Los commits siguen el formato de commits convencionales (`feat:`, `chore:`, `docs:`).