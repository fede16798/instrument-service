# Informe de decisiones técnicas

## Introducción

El objetivo de este proyecto es desarrollar un microservicio de backend para gestionar instrumentos financieros, usuarios y favoritos. El microservicio se implementó en Java 17 con Spring Boot 3.x y sigue una arquitectura limpia con separación de capas. A continuación se describen las principales decisiones técnicas tomadas durante el diseño e implementación.

## Arquitectura y organización del código

Se eligió **Clean Architecture** para delimitar responsabilidades y facilitar la mantenibilidad. Esta separación define cuatro capas principales:

1. **API**: Contiene los controladores REST y las clases de transferencia de datos (DTO). Su única responsabilidad es gestionar las peticiones HTTP y mapear las entidades a representaciones JSON.
2. **Service**: Alberga los servicios de negocio (por ejemplo, `AuthService`, `InstrumentService`). Estos servicios orquestan flujos, aplican reglas de negocio y utilizan interfaces de repositorio (puertos) sin conocer la tecnología subyacente.
3. **Dominio**: Define las entidades (`User`, `Instrument`) y las interfaces de los repositorios. No depende de Spring ni de bibliotecas externas.
4. **Infraestructura**: Implementa detalles técnicos como los repositorios JPA, el cliente HTTP para Alpha Vantage o la configuración de seguridad JWT. Las clases de esta capa concretan los puertos definidos en el dominio.

El diagrama en el README muestra gráficamente la relación entre capas. Con esta estructura es posible sustituir, por ejemplo, la base de datos, el proveedor de tokens o el cliente de API sin cambiar la lógica de negocio.

## Seguridad y autenticación

El microservicio utiliza **JSON Web Tokens (JWT)** para la autenticación. Un JWT es un estándar abierto que permite transmitir información de forma compacta y auto-contenida. Al iniciar sesión o registrarse, el servidor genera un token que incluye el correo electrónico del usuario y sus roles. Este token se firma con una clave secreta y tiene un tiempo de expiración configurable. En cada solicitud protegida, el cliente debe enviar el token mediante la cabecera `Authorization: Bearer token`. El `JwtAuthenticationFilter` verifica la firma y extrae las credenciales sin necesidad de consultar la base de datos, lo que reduce la latencia en peticiones repetidas.

Se implementaron dos roles: **USER** y **ADMIN**. Los usuarios con rol `ADMIN` pueden acceder a los endpoints de gestión de usuarios (`/users/**`), mientras que `USER` se limita a acciones personales como consultar su perfil y marcar favoritos. La contraseña se almacena hasheada utilizando `BCryptPasswordEncoder`.

## Persistencia y migraciones

Se usa **Spring Data JPA** con **PostgreSQL** para la persistencia. La entidad `Instrument` tiene como clave primaria el símbolo bursátil (por ejemplo `AAPL`), lo que facilita la relación con la entidad `User` a través de una tabla intermedia de favoritos. La creación de tablas y la carga inicial de los 20 símbolos sugeridos se delegan a **Flyway** (`V1__init.sql`) y a un método `@PostConstruct` en `InstrumentService`. Esta estrategia garantiza que el esquema y los datos iniciales sean reproducibles en cualquier entorno.

## Consumo de datos de mercado

Para obtener cotizaciones se utiliza la API **GLOBAL_QUOTE** de Alpha Vantage. La documentación señala que este endpoint devuelve la cotización diaria y se actualiza al final de la jornada bursátil, por lo que no es necesario llamar a la API en cada petición de usuario. Se implementó un cliente `AlphaVantageClient` con **WebClient** de Spring que consulta el endpoint y mapea el JSON a un objeto `Instrument`. Se controlan posibles errores de red o parseo para evitar fallos en cascada.

## Caché y actualización periódica

Dado que la API externa tiene límites de uso, se habilitó un **caché en memoria** con Caffeine. Los métodos de `InstrumentService` que consultan instrumentos están anotados con `@Cacheable` y `@CachePut`; el tiempo de vida de los elementos se configuró en 5 minutos. Adicionalmente, se programó un **job** (`@Scheduled`) que recorre los símbolos predefinidos cada cinco minutos y actualiza sus cotizaciones en la base de datos y en el caché. De esta manera, el servicio ofrece datos razonablemente frescos sin saturar el proveedor externo.

## Contenedorización

Para simplificar el despliegue, el proyecto incluye un `Dockerfile` multietapa que compila la aplicación con Maven en la primera etapa y genera una imagen ligera de Java en la segunda. El archivo `docker-compose.yml` levanta simultáneamente la aplicación y una instancia de PostgreSQL, configurando las variables de entorno necesarias para la base de datos y las claves API.

## Conclusión

El microservicio resultante cumple con los requisitos de gestión de usuarios, autenticación JWT, consumo de datos financieros y funcionalidad de favoritos. La estructura en capas y la adopción de buenas prácticas (separación de preocupaciones, uso de caché, migraciones reproducibles, contenedorización) facilitan su evolución y despliegue. Para extender el servicio en el futuro, por ejemplo añadiendo métricas, monitorización o nuevas fuentes de datos, bastaría con añadir nuevas implementaciones en la capa de infraestructura o nuevas entidades en el dominio sin afectar al resto del código.