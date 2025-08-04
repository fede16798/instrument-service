# Instrument Service Backend

Este proyecto implementa un microservicio **REST** en **Java 17** utilizando **Spring Boot 3.x** para gestionar información de instrumentos financieros, usuarios y favoritos. El servicio consume datos de cotizaciones de la API pública de Alpha Vantage y expone endpoints autenticados mediante tokens **JWT**. Todo el código sigue una arquitectura en capas (Clean Architecture) y aplica principios **SOLID** para favorecer la mantenibilidad.

## Características principales

* **Autenticación y gestión de usuarios**: registro, login y CRUD de usuarios. La autenticación se implementa con **JSON Web Tokens**, un estándar que permite transmitir información de forma segura y compacta. Tras autenticarse, el cliente debe enviar el token en la cabecera `Authorization: Bearer $token;`.
* **Instrumentos financieros**: listado de 20 símbolos predefinidos, consulta de detalles individuales y actualización periódica cada 5 minutos desde la API de Alpha Vantage. La documentación oficial indica que el endpoint `GLOBAL_QUOTE` devuelve cotizaciones diarias y se actualiza al final de cada jornada bursátil.
* **Favoritos**: los usuarios autenticados pueden marcar instrumentos como favoritos, eliminarlos y consultar su lista personal.
* **Persistencia**: se utiliza **PostgreSQL** y **JPA/Hibernate**. Incluye soporte opcional de migraciones con Flyway (`db/migration/V1__init.sql`).
* **Caché en memoria**: se habilita un caché usando **Caffeine** para evitar llamadas repetidas a la API externa.
* **Docker**: tanto la aplicación como la base de datos se despliegan con `docker-compose`.

## Estructura del proyecto

El código se organiza siguiendo una arquitectura limpia con las siguientes capas:

```
com.example.instrumentservice
├── api              → Controladores REST y DTOs
├── service          → Lógica de negocio (servicios)
├── domain           → Modelos de dominio y repositorios (interfaces)
├── infrastructure   → Implementaciones técnicas (seguridad, cliente HTTP)
└── InstrumentServiceApplication.java → Clase principal
```

### Diagrama básico

```
      ┌──────────────┐      calls         ┌──────────────────┐
      │   Controllers│ ────────────────▶ │ Service layer    │
      └──────────────┘                    └──────────┬───────┘
                                                    │
                                                    ▼
                                 ┌─────────────────────────────┐
                                 │ Domain (entities & repos)   │
                                 └─────────────────────────────┘
                                                    │
                                                    ▼
                                 ┌─────────────────────────────┐
                                 │ Infrastructure (JPA, Web…)  │
                                 └─────────────────────────────┘
```

* **API**: capas superiores (`api`) exponen los endpoints y convierten entidades a DTOs.
* **Services**: contiene los servicios con la lógica de negocio; no conoce detalles de la infraestructura.
* **Dominio**: define entidades JPA (`User`, `Instrument`) y repositorios como interfaces.
* **Infraestructura**: implementa detalles técnicos como el cliente para Alpha Vantage, seguridad JWT y repositorios JPA.

## Instalación y ejecución

### Prerrequisitos

* Java 17
* Docker y Docker Compose
* Una API key de Alpha Vantage (gratuita en [alphavantage.co/support/#api-key](https://www.alphavantage.co/support/#api-key)).

### Ejecución con Docker

1. Clone el repositorio y sitúese en el directorio `instrument-service`.
2. Cree un archivo `.env` (opcional) para establecer valores sensibles:

   ```env
   ALPHA_VANTAGE_API_KEY=su_clave
   APP_JWT_SECRET=una_clave_secreta_muy_larga
   ```
3. Ejecute:

   ```bash
   docker-compose up --build
   ```

   Esto levantará un contenedor de PostgreSQL y otro con la aplicación en `http://localhost:8080`.

### Ejecución local sin Docker

1. Asegúrese de que PostgreSQL esté disponible en `localhost:5432` con un usuario `postgres` y base de datos `instrument`.
2. Exporte las variables de entorno necesarias:

   ```bash
   export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/instrument
   export SPRING_DATASOURCE_USERNAME=postgres
   export SPRING_DATASOURCE_PASSWORD=postgres
   export ALPHA_VANTAGE_API_KEY=su_clave
   export APP_JWT_SECRET=una_clave_secreta
   ```
3. Construya el proyecto:

   ```bash
   mvn package -DskipTests
   java -jar target/instrument-service-0.0.1-SNAPSHOT.jar
   ```

## Endpoints

| Método | Endpoint | Descripción |
|-------:|----------|------------|
|`POST`|`/auth/register`|Registra un nuevo usuario (retorna JWT).|
|`POST`|`/auth/login`|Autentica a un usuario y devuelve un token JWT.|
|`GET`|`/instruments`|Lista los 20 instrumentos predefinidos con su última cotización.|
|`GET`|`/instruments/{symbol}`|Obtiene detalles de un instrumento específico.|
|`GET`|`/users/me`|Recupera el perfil del usuario autenticado.|
|`PUT`|`/users/me`|Actualiza el nombre, email o contraseña del usuario autenticado.|
|`GET`|`/favorites`|Lista los instrumentos favoritos del usuario.|
|`POST`|`/favorites/{symbol}`|Añade un instrumento a los favoritos del usuario.|
|`DELETE`|`/favorites/{symbol}`|Elimina un instrumento de la lista de favoritos.|
|`GET`|`/users`|Lista todos los usuarios (requiere rol ADMIN).|
|`GET`|`/users/{id}`|Obtiene un usuario por ID (ADMIN).|
|`PUT`|`/users/{id}`|Actualiza usuario (ADMIN).|
|`DELETE`|`/users/{id}`|Elimina usuario (ADMIN).|

Para más ejemplos consulte el archivo `postman_collection.json` incluido en el repositorio.

## Decisiones técnicas destacadas

* **JWT para autenticación**: Se eligió JWT porque es un estándar abierto que permite transferir información de forma compacta y segura. Los JWT son autoverificables gracias a la firma digital, lo que evita consultar la base de datos en cada petición. El token se envía en la cabecera Authorization utilizando el esquema *Bearer* token.
* **Caché con Caffeine**: para reducir el número de llamadas a Alpha Vantage se usa un caché de cinco minutos. Esto es importante dado que la API de cotizaciones se actualiza al final de cada día bursátil.
* **Arquitectura limpia**: separar API, aplicación, dominio e infraestructura permite probar la lógica de negocio de forma aislada y facilita cambiar detalles técnicos (por ejemplo, reemplazar el cliente de Alpha Vantage o la base de datos) sin afectar a otras capas.
* **Actualización periódica**: un `@Scheduled` en `InstrumentService` actualiza las cotizaciones cada 5 minutos y actualiza la caché y la base de datos. Esta estrategia mantiene los datos razonablemente frescos y evita sobrecargar la API externa.

## Notas

* Al arrancar por primera vez, la aplicación inicializa en la base de datos los 20 símbolos especificados. Se pueden ampliar modificando el mapa `PREDEFINED_SYMBOLS` en `InstrumentService`.
* Recuerde que la API de Alpha Vantage tiene límites de uso gratuitos; configure su propia API key para evitar bloqueos.
* El informe de decisiones técnicas (`report.md`) se incluye en el directorio raíz con mayor detalle.