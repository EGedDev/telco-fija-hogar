# Decisiones técnicas

## Spring Boot

Se utilizó Spring Boot para desarrollar el backend y exponer los endpoints REST. También facilita la integración con Spring Security, JPA y PostgreSQL.

## Arquitectura por capas

Se separó el backend en Controller, Service y Repository.

El Controller recibe las peticiones, el Service concentra la lógica del negocio y el Repository se encarga del acceso a la base de datos.

La idea es mantener las responsabilidades separadas y que la lógica no quede directamente dentro de los controllers.

## PostgreSQL

Se eligió PostgreSQL como base de datos porque el sistema trabaja con información relacionada entre usuarios, supervisores, agentes y ventas.

También permite aplicar restricciones e integridad a los datos desde la propia base de datos.

## Spring Data JPA

Se utilizó Spring Data JPA para manejar la persistencia de las entidades y evitar tener que escribir manualmente las consultas básicas de cada operación.

Para las consultas que necesitan filtros se utilizaron las herramientas de Spring Data correspondientes.

## JWT

Se utilizó JWT para la autenticación.

Después de iniciar sesión, el backend genera un token que contiene la información necesaria para identificar al usuario y su rol. El frontend utiliza ese token en las siguientes peticiones.

## Roles

Se mantuvieron los cuatro roles definidos para la prueba:

- ADMIN
- AGENTE
- BACKOFFICE
- SUPERVISOR

Cada rol tiene permisos diferentes según el flujo solicitado.

El agente registra y consulta sus ventas. Backoffice procesa las ventas pendientes. El supervisor consulta las ventas de su equipo y los reportes.

El rol ADMIN se mantiene porque forma parte de los roles solicitados en la prueba. Como la prueba no define una operación específica para este rol, no se agregaron funcionalidades adicionales fuera del alcance.

## DTO

Se utilizaron DTO para no exponer directamente las entidades de la base de datos en las peticiones y respuestas de la API.

Por ejemplo, el login utiliza `LoginRequest` y `LoginResponse`, mientras que las ventas utilizan sus propios objetos de entrada y respuesta.

## Validaciones

Los datos recibidos desde la API se validan antes de procesarlos.

Se controlan campos obligatorios y formatos como DNI/RUC, teléfono y código de llamada.

Esto evita guardar datos incorrectos y permite devolver errores claros al cliente.

## Estados de las ventas

Se utilizaron los tres estados definidos en la prueba:

- PENDIENTE
- APROBADA
- RECHAZADA

Una venta comienza como `PENDIENTE`.

Backoffice puede aprobarla o rechazarla. Cuando se rechaza, se guarda el motivo correspondiente.

## Snapshot de cliente

No se creó una tabla independiente de clientes.

Los datos del cliente se guardan directamente en la venta porque la prueba solicita conservar el snapshot de los datos utilizados durante esa operación.

De esta manera, si posteriormente cambia información del cliente, la venta mantiene los datos con los que fue registrada.

## Paginación y filtros

Las consultas de ventas utilizan paginación para evitar devolver todos los registros de una sola vez.

También se agregaron los filtros solicitados para agente y supervisor, como estado, fechas y agente.

## Manejo de errores

Los errores se manejan desde el backend y se devuelven como respuestas JSON.

Esto permite que el frontend pueda mostrar mensajes comprensibles en lugar de depender directamente de los mensajes internos de Spring.

## Variables de entorno

Las credenciales de PostgreSQL y el secreto utilizado para JWT no se dejan directamente en el código.

Se utilizan variables de entorno:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Esto permite cambiar la configuración según el ambiente sin modificar el código fuente.

## Scripts de base de datos

La creación de la estructura y los datos iniciales se separó en dos archivos:

- `schema.sql`
- `data.sql`

Primero se crea la estructura y después se cargan los datos de prueba.

Esto facilita preparar nuevamente la base de datos en otra computadora.

## Frontend

Se utilizó React con TypeScript y Vite.

TypeScript ayuda a controlar los tipos de los datos que se reciben desde la API y Vite permite levantar el frontend rápidamente durante el desarrollo.

Para las peticiones al backend se utilizó Axios.

## Alcance

Se intentó mantener la solución dentro del alcance de la prueba, evitando agregar funcionalidades que no fueron solicitadas.
La prioridad fue implementar correctamente el flujo de ventas, autenticación, roles, filtros, reportes y persistencia de datos.