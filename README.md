# Telco Fija Hogar

Proyecto de prueba técnica para gestionar un flujo básico de ventas de Telco Fija Hogar.

La aplicación tiene un backend en Java/Spring Boot y un frontend en React. El flujo principal es:

1. El agente registra una venta.
2. La venta queda en estado `PENDIENTE`.
3. Backoffice revisa la venta y la aprueba o rechaza.
4. El supervisor consulta las ventas de sus agentes y revisa reportes.

## Tecnologías

### Backend

- Java 21
- Spring Boot 3
- Spring Security
- JWT
- Spring Data JPA / Hibernate
- PostgreSQL 17
- Maven

### Frontend

- React
- TypeScript
- Vite
- Axios

## Estructura del proyecto


```text
telco-fija-hogar/
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── ...
│
├── frontend/
│   ├── src/
│   ├── package.json
│   └── ...
│
├── docs/
│   ├── arquitectura.md
│   └── decisiones-tecnicas.md
│
├── postman/
│   └── Telco-Fija-Hogar.postman_collection.json
│
└── README.md

```

## Usuarios de prueba

Estas son las cuentas indicadas en la prueba técnica:

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `Admin*123` | ADMIN |
| `agente1` | `Agente*123` | AGENTE |
| `back1` | `Back*123` | BACKOFFICE |
| `supervisor1` | `Sup*123` | SUPERVISOR |

Son credenciales para pruebas locales. No usar en producción.

---

# 1. Qué necesitas instalar

Antes de empezar, necesitas tener instalados:

- Java 21
- Maven
- Node.js + npm
- PostgreSQL 17 o compatible
- Git

Puedes comprobarlos desde una terminal:

```bash
java -version
mvn -version
node -v
npm -v
psql --version
git --version
```

No importa si algunos comandos muestran una versión distinta mientras sea compatible con el proyecto. Para el backend se recomienda Java 21 y PostgreSQL 17.

---

# 2. Descargar el proyecto

Si el proyecto viene de Git:

```bash
git clone URL_DEL_REPOSITORIO
```

Después entra al proyecto:

```bash
cd telco-fija-hogar
```

En este proyecto existen dos carpetas:

```text
backend/
frontend/
```

---

# 3. Crear la base de datos PostgreSQL

Abre PostgreSQL con pgAdmin o con `psql`.

Crea una base de datos llamada:

```sql
CREATE DATABASE telco_fija_hogar;
```

Después conéctate a esa base.

> La base de datos no viene como un archivo `.backup`. La estructura y los datos de prueba están incluidos en `schema.sql` y `data.sql`.

Los archivos están aquí:

```text
backend/src/main/resources/schema.sql
backend/src/main/resources/data.sql
```

---

# 4. Crear las tablas y cargar los datos

Este proyecto usa:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.sql.init.mode=never
```

Por eso los scripts se ejecutan manualmente.

## 4.1 Ejecutar schema.sql

Primero ejecuta:

```text
backend/src/main/resources/schema.sql
```

Este archivo crea las tablas, relaciones, restricciones e índices.

## 4.2 Ejecutar data.sql

Después ejecuta:

```text
backend/src/main/resources/data.sql
```

Este archivo crea los usuarios de prueba y carga las ventas iniciales.

El orden es importante:

```text
schema.sql
    ↓
data.sql
    ↓
iniciar backend
```

---

# 5. Configurar las variables del backend

El backend no guarda en el código la contraseña de PostgreSQL ni el secreto JWT.

Necesita estas cuatro variables:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
```

La URL normalmente será:

```text
jdbc:postgresql://localhost:5432/telco_fija_hogar
```

## Windows PowerShell

Desde una terminal:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/telco_fija_hogar"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="TU_PASSWORD_DE_POSTGRES"
$env:JWT_SECRET="telco-fija-hogar-jwt-secret-local-2026"
```

Comprueba la URL:

```powershell
echo $env:DB_URL
```

Debe aparecer:

```text
jdbc:postgresql://localhost:5432/telco_fija_hogar
```

> Si cierras esa ventana de PowerShell, las variables de esa sesión se pierden y tendrás que volver a definirlas.

## Linux

En una terminal:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/telco_fija_hogar"
export DB_USERNAME="postgres"
export DB_PASSWORD="TU_PASSWORD_DE_POSTGRES"
export JWT_SECRET="telco-fija-hogar-jwt-secret-local-2026"
```

Puedes comprobar:

```bash
echo $DB_URL
```

Debe mostrar:

```text
jdbc:postgresql://localhost:5432/telco_fija_hogar
```

---

# 6. Ejecutar el backend

Abre una terminal y entra en `backend`:

```bash
cd telco-fija-hogar/backend
```

Primero puedes comprobar que compila:

```bash
mvn clean compile
```

Después ejecuta:

```bash
mvn spring-boot:run
```

Si todo está correcto, Spring Boot queda disponible en:

```text
http://localhost:8080
```

El puerto del backend es:

```text
8080
```

No cierres esta terminal mientras uses la aplicación.

---

# 7. Ejecutar el frontend

Abre otra terminal.

Entra en `frontend`:

```bash
cd telco-fija-hogar/frontend
```

La primera vez instala las dependencias:

```bash
npm install
```

Después inicia Vite:

```bash
npm run dev
```

Normalmente quedará disponible en:

```text
http://localhost:5173
```

El puerto del frontend es:

```text
5173
```

Abre en el navegador:

```text
http://localhost:5173
```

---

# 8. Cómo probar el sistema

## Agente

Inicia sesión con:

```text
Usuario: agente1
Contraseña: Agente*123
```

El agente puede:

- Registrar ventas.
- Consultar sus propias ventas.

## Backoffice

Inicia sesión con:

```text
Usuario: back1
Contraseña: Back*123
```

Backoffice puede:

- Ver ventas `PENDIENTE`.
- Aprobar una venta.
- Rechazar una venta indicando el motivo.

## Supervisor

Inicia sesión con:

```text
Usuario: supervisor1
Contraseña: Sup*123
```

El supervisor puede:

- Ver las ventas de sus agentes.
- Filtrar por estado.
- Filtrar por agente.
- Filtrar por fecha desde/hasta.
- Consultar reportes por día.
- Consultar reportes por mes.
- Consultar reportes por rango.
- Revisar conteos por estado.
- Revisar el monto total de ventas aprobadas.
- Revisar la serie de ventas por día.

## Admin

Inicia sesión con:

```text
Usuario: admin
Contraseña: Admin*123
```

El rol `ADMIN` está incluido en la prueba como rol de usuario. La prueba no define operaciones de negocio específicas para este rol.

---

# 9. Puertos

| Servicio | Puerto |
|---|---:|
| PostgreSQL | `5432` |
| Backend Spring Boot | `8080` |
| Frontend Vite | `5173` |

La comunicación local es:

```text
Frontend
http://localhost:5173
        |
        | HTTP + JWT
        v
Backend
http://localhost:8080
        |
        | JDBC
        v
PostgreSQL
localhost:5432
```

---

# 10. Autenticación

El login del frontend llama al backend:

```http
POST http://localhost:8080/api/v1/auth/login
```

Ejemplo:

```json
{
  "username": "agente1",
  "password": "Agente*123"
}
```

El backend devuelve un JWT con el usuario y el rol.

Las siguientes peticiones protegidas envían:

```http
Authorization: Bearer <TOKEN>
```

---

# 11. Endpoints principales

## Auth

```http
POST /api/v1/auth/login
```

## Agente

```http
POST /api/v1/ventas
GET /api/v1/ventas/mis-ventas
```

`mis-ventas` permite filtros por estado, fecha desde, fecha hasta, paginación y orden.

## Backoffice

```http
GET /api/v1/ventas/pendientes
POST /api/v1/ventas/{id}/aprobar
POST /api/v1/ventas/{id}/rechazar
```

El rechazo requiere:

```json
{
  "motivoRechazo": "Motivo del rechazo"
}
```

## Supervisor

```http
GET /api/v1/ventas/equipo
GET /api/v1/reportes/resumen
```

---

# 12. Archivos importantes

Los archivos de base de datos están en:

```text
backend/src/main/resources/
├── schema.sql
└── data.sql
```

`schema.sql` crea la estructura.

`data.sql` carga los usuarios y las ventas de prueba.

---

# 13. Problemas comunes

## El backend dice que la URL de la base de datos no es JDBC

La variable debe comenzar con:

```text
jdbc:postgresql://
```

Ejemplo correcto:

```text
jdbc:postgresql://localhost:5432/telco_fija_hogar
```

## El backend dice que falla la contraseña de postgres

Revisa:

```text
DB_USERNAME
DB_PASSWORD
```

y comprueba que sean las mismas credenciales que utilizas para conectarte a PostgreSQL.

## El frontend no abre

Comprueba que esté ejecutándose:

```bash
npm run dev
```

y abre:

```text
http://localhost:5173
```

## El frontend no puede comunicarse con el backend

Comprueba que el backend esté ejecutándose en:

```text
http://localhost:8080
```

y que no haya otro proceso usando ese puerto.

---

# 14. Pruebas

La API fue probada con Postman para comprobar:

- Login y generación del JWT.
- Creación de ventas.
- Consulta de ventas del agente.
- Consulta de ventas pendientes.
- Aprobación.
- Rechazo con motivo.
- Consulta de ventas del equipo.
- Reportes por período.

---

# 15. Construir el backend para entrega

Para compilar:

```bash
cd backend
mvn clean compile
```

Para generar el JAR:

```bash
mvn clean package
```

El archivo generado queda en:

```text
backend/target/
```

---

# 16. Resumen rápido

Si ya tienes PostgreSQL preparado, el flujo normal es:

### Terminal 1 — Backend

Windows:

```powershell
cd D:\projects	elco-fija-hogarackend

$env:DB_URL="jdbc:postgresql://localhost:5432/telco_fija_hogar"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="TU_PASSWORD_DE_POSTGRES"
$env:JWT_SECRET="telco-fija-hogar-jwt-secret-local-2026"

mvn spring-boot:run
```

Linux:

```bash
cd telco-fija-hogar/backend

export DB_URL="jdbc:postgresql://localhost:5432/telco_fija_hogar"
export DB_USERNAME="postgres"
export DB_PASSWORD="TU_PASSWORD_DE_POSTGRES"
export JWT_SECRET="telco-fija-hogar-jwt-secret-local-2026"

mvn spring-boot:run
```

### Terminal 2 — Frontend

Windows o Linux:

```bash
cd telco-fija-hogar/frontend
npm install
npm run dev
```

Después abre:

```text
http://localhost:5173
```

Eso es todo lo necesario para levantar el proyecto localmente.


## Colección Postman

El proyecto incluye una colección de Postman para probar los endpoints principales de la API.

La colección se encuentra en:

```text
postman/Telco-Fija-Hogar.postman_collection.json

Para utilizarla:

Abrir Postman.
Seleccionar Import.
Elegir el archivo Telco-Fija-Hogar.postman_collection.json.
Verificar que el backend esté ejecutándose en http://localhost:8080.
Ejecutar las peticiones de la colección.

La colección incluye pruebas para:

Login.
Crear y consultar ventas del agente.
Consultar ventas pendientes.
Aprobar y rechazar ventas.
Consultar ventas del equipo.
Consultar reportes.

