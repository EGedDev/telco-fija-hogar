# Arquitectura

La aplicación está dividida en tres partes principales:

- Frontend: React + TypeScript
- Backend: Java 21 + Spring Boot
- Base de datos: PostgreSQL

El frontend se comunica con el backend mediante una API REST. El backend contiene la lógica del sistema, la seguridad y el acceso a la base de datos.

## Diagrama

```text
                 ┌──────────────────────┐
                 │       Frontend       │
                 │   React + TypeScript │
                 │   localhost:5173     │
                 └──────────┬───────────┘
                            │
                         HTTP / JWT
                            │
                            ▼
                 ┌──────────────────────┐
                 │       Backend        │
                 │   Spring Boot :8080  │
                 └──────────┬───────────┘
                            │
                         JPA / JDBC
                            │
                            ▼
                 ┌──────────────────────┐
                 │      PostgreSQL      │
                 │        :5432         │
                 └──────────────────────┘

Backend

El backend está organizado por responsabilidades:

Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL





Los controllers reciben las peticiones HTTP.

Los services contienen las reglas de negocio, como el registro, aprobación y rechazo de ventas y la generación de reportes.

Los repositories se encargan del acceso a PostgreSQL mediante Spring Data JPA.





Seguridad

El acceso se realiza mediante JWT.

El login se realiza mediante: POST /api/v1/auth/login


Cuando las credenciales son correctas, el backend devuelve un token JWT.

Las siguientes peticiones protegidas utilizan:
Authorization: Bearer <token>

Los roles utilizados son:
ADMIN
AGENTE
BACKOFFICE
SUPERVISOR



Flujo de ventas
El flujo principal es:

Agente
   │
   │ registra venta
   ▼
PENDIENTE
   │
   ▼
Backoffice
   ├── Aprobar  → APROBADA
   │
   └── Rechazar → RECHAZADA
                     │
                     └── motivo de rechazo



Una venta nueva queda inicialmente en estado PENDIENTE.

Backoffice puede aprobarla o rechazarla. En caso de rechazo se guarda el motivo correspondiente.

El supervisor puede consultar las ventas de los agentes que tiene asignados y revisar los reportes.


Roles

Agente
Puede registrar nuevas ventas y consultar sus propias ventas.

Backoffice
Puede consultar las ventas pendientes, aprobarlas o rechazarlas indicando el motivo correspondiente.

Supervisor
Puede consultar las ventas de su equipo, aplicar filtros y revisar los reportes.

Admin
El usuario ADMIN está incluido como uno de los roles definidos para el sistema.
La prueba técnica no define operaciones de negocio específicas para este rol, por lo que no se agregaron funcionalidades fuera del alcance solicitado.

Base de datos

La aplicación utiliza PostgreSQL.

Las tablas principales son:
usuarios
ventas


La relación entre supervisor y agente se maneja mediante supervisor_id.

La tabla ventas guarda los datos del cliente utilizados al momento de registrar la operación. De esta forma se conserva el snapshot de la información de esa venta sin depender de una tabla adicional de clientes.

Scripts SQL
Los scripts de base de datos se encuentran en:
backend/src/main/resources/

schema.sql
data.sql

schema.sql crea la estructura de la base de datos.

data.sql carga los usuarios de prueba y las ventas iniciales.



El orden para preparar la base de datos es:
schema.sql
    ↓
data.sql

Endpoints principales
Autenticación
POST /api/v1/auth/login
Agente
POST /api/v1/ventas
GET /api/v1/ventas/mis-ventas
Backoffice
GET /api/v1/ventas/pendientes
POST /api/v1/ventas/{id}/aprobar
POST /api/v1/ventas/{id}/rechazar
Supervisor
GET /api/v1/ventas/equipo
GET /api/v1/reportes/resumen
Paginación y filtros

La consulta de ventas del agente utiliza paginación y permite filtrar por estado y fechas.

También permite ordenar los resultados.

Las consultas del supervisor permiten filtrar por:

estado
agenteId
desde
hasta

Los reportes permiten consultar períodos por día, mes o rango de fechas.

Estados de una venta

Las ventas pueden encontrarse en:

PENDIENTE
APROBADA
RECHAZADA

Una venta nueva se registra como PENDIENTE.

Cuando Backoffice la procesa, puede pasar a APROBADA o RECHAZADA.

Cuando se procesa la venta se registra la fecha de validación.

Las ventas rechazadas guardan además el motivo del rechazo.

Comunicación entre componentes

En ejecución local se utilizan:

Frontend    → http://localhost:5173
Backend     → http://localhost:8080
PostgreSQL  → localhost:5432

El flujo de comunicación es:

React
  ↓
API REST
  ↓
Spring Boot
  ↓
Spring Data JPA
  ↓
PostgreSQL
Decisiones técnicas
Spring Boot

Se utilizó Spring Boot para desarrollar la API REST y manejar la configuración del backend, seguridad y acceso a datos.

PostgreSQL

Se utilizó PostgreSQL para almacenar usuarios y ventas, aprovechando sus relaciones, restricciones e integridad de datos.

Spring Data JPA

Se utilizó Spring Data JPA para trabajar con las entidades y realizar las operaciones de persistencia.

JWT

Se utilizó JWT para manejar la autenticación entre el frontend y el backend.

DTO

Se utilizan DTO para separar los objetos que recibe o devuelve la API de las entidades que representan directamente las tablas de la base de datos.

Separación por capas

Se separaron controllers, services y repositories para mantener organizada la lógica y evitar concentrar todo el código en los controllers.

Validaciones

Los datos recibidos por la API se validan antes de procesarlos. Se validan, entre otros, el DNI/RUC, teléfono, campos obligatorios y código de llamada.

Manejo de errores

Los errores de la API se devuelven como respuestas JSON para que el frontend pueda mostrar mensajes adecuados.

Ejecución local

Para ejecutar el proyecto se necesita:

Java 21
Maven
Node.js y npm
PostgreSQL

Primero se crea la base de datos:

telco_fija_hogar

Después se ejecutan:

schema.sql
data.sql

Luego se configuran las variables necesarias para el backend:

DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET

Ejemplo:

DB_URL=jdbc:postgresql://localhost:5432/telco_fija_hogar
DB_USERNAME=postgres
DB_PASSWORD=TU_PASSWORD
JWT_SECRET=telco-fija-hogar-jwt-secret-local

Para iniciar el backend:

cd backend
mvn spring-boot:run

Para iniciar el frontend:

cd frontend
npm install
npm run dev

Una vez iniciados los servicios:

Frontend:
http://localhost:5173


Backend:
http://localhost:8080
Resumen

La estructura general del proyecto queda:

Frontend
    ↓
REST API
    ↓
Spring Boot
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL

La separación permite mantener cada parte del proyecto con una responsabilidad clara y facilita agregar nuevas funcionalidades sin mezclar la interfaz, la lógica de negocio y el acceso a datos.