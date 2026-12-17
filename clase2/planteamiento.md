    # Clase 1. Diseño del Sistema Backend

## Proyecto oficial del módulo

**API Backend de Gestión de Usuarios, Productos y Ventas**

**Módulo:** Desarrollo Backend con Spring Boot  
**Clase:** 1  
**Tema:** Diseño y planificación del sistema backend.

---

# 1. Objetivos de aprendizaje

Al finalizar esta clase, el estudiante estará en capacidad de:

1. Identificar los requerimientos funcionales de un sistema backend.
2. Reconocer las entidades principales y sus relaciones.
3. Diseñar una estructura de API REST mediante endpoints.
4. Comprender la arquitectura por capas y las responsabilidades de cada componente.
5. Representar el flujo de una solicitud desde el cliente hasta la base de datos.
6. Planificar las etapas necesarias para desarrollar una aplicación backend completa.

# 2. Análisis del sistema

## 2.1. ¿Qué vamos a construir?

Vamos a desarrollar una API REST para administrar las operaciones de un pequeño sistema comercial.

Imaginemos una empresa que necesita una aplicación para gestionar sus usuarios, controlar sus productos y registrar las ventas realizadas.

La empresa requiere que diferentes usuarios puedan acceder al sistema, pero no todos tendrán los mismos permisos.

Por ejemplo:

- Un administrador podrá gestionar usuarios y productos.
- Un vendedor podrá consultar productos y registrar ventas.
- Un usuario no autenticado no podrá acceder a los recursos protegidos.

La API será responsable de recibir las solicitudes, validar la información, ejecutar las operaciones correspondientes, interactuar con la base de datos y devolver respuestas al cliente.

## 2.2. Identificación de los requerimientos funcionales

Antes de programar, debemos identificar qué necesita hacer nuestro sistema.

| Módulo    | Funcionalidad                  |
| --------- | ------------------------------ |
| Usuarios  | Registrar usuarios.            |
| Usuarios  | Autenticar usuarios.           |
| Usuarios  | Consultar usuarios.            |
| Productos | Registrar productos.           |
| Productos | Consultar productos.           |
| Productos | Actualizar productos.          |
| Productos | Eliminar productos.            |
| Ventas    | Registrar ventas.              |
| Ventas    | Consultar ventas.              |
| Seguridad | Controlar el acceso por roles. |
| Seguridad | Proteger endpoints.            |

**Pregunta para reflexionar:**

¿Por qué debemos identificar las funcionalidades antes de comenzar a crear controladores y métodos en Java?

Debemos conocer el comportamiento esperado del sistema para diseñar correctamente sus componentes y establecer las responsabilidades de cada uno.

## 2.3. Identificación de los actores

Nuestro sistema tendrá dos actores principales:

### Administrador

Será el usuario encargado de administrar el sistema.

Sus responsabilidades serán:

- Gestionar usuarios.
- Registrar, consultar, actualizar y eliminar productos.
- Consultar las ventas realizadas.
- Acceder a las funcionalidades administrativas.

### Vendedor

Será el usuario encargado de realizar operaciones comerciales.

Sus responsabilidades serán:

- Consultar productos disponibles.
- Registrar ventas.
- Consultar sus propias ventas.

Esta distinción será importante cuando implementemos Spring Security y el control de acceso basado en roles.

# 3. Definición de las entidades

Una entidad representa un elemento del dominio del negocio que necesitamos almacenar y administrar.

En nuestro proyecto identificaremos cuatro entidades principales:

- Usuario.
- Producto.
- Venta.
- DetalleVenta.

## 3.1. Entidad Usuario

Representa a las personas que tienen acceso al sistema.

| Atributo | Tipo de dato |
| -------- | ------------ |
| id       | Long         |
| nombre   | String       |
| correo   | String       |
| password | String       |
| rol      | Rol          |
| activo   | Boolean      |

**Responsabilidades:**

- Identificar a cada usuario.
- Permitir su registro.
- Permitir su autenticación.
- Determinar sus permisos mediante el rol asignado.

**Consideración de seguridad:** las contraseñas deberán almacenarse utilizando un mecanismo de hash. Nunca deben guardarse como texto plano.

## 3.2. Entidad Producto

Representa los artículos que comercializa la empresa.

| Atributo    | Tipo de dato |
| ----------- | ------------ |
| id          | Long         |
| nombre      | String       |
| descripcion | String       |
| precio      | BigDecimal   |
| stock       | Integer      |
| activo      | Boolean      |

**Responsabilidades:**

- Registrar productos.
- Consultar productos.
- Actualizar precios y existencias.
- Controlar la disponibilidad de productos.

## 3.3. Entidad Venta

Representa una operación comercial realizada por un usuario.

| Atributo | Tipo de dato  |
| -------- | ------------- |
| id       | Long          |
| fecha    | LocalDateTime |
| total    | BigDecimal    |
| usuario  | Usuario       |

**Responsabilidades:**

- Registrar una operación comercial.
- Identificar quién realizó la venta.
- Calcular el importe total.
- Permitir consultar el historial de ventas.

## 3.4. Entidad DetalleVenta

Una venta puede contener varios productos. Por eso necesitamos una entidad adicional llamada `DetalleVenta`.

Esta entidad permitirá relacionar cada venta con los productos vendidos y almacenar información específica de cada producto dentro de la operación.

| Atributo       | Tipo de dato |
| -------------- | ------------ |
| id             | Long         |
| venta          | Venta        |
| producto       | Producto     |
| cantidad       | Integer      |
| precioUnitario | BigDecimal   |
| subtotal       | BigDecimal   |

**¿Por qué no guardar directamente una lista de productos dentro de Venta?**

Porque necesitamos representar la cantidad vendida de cada producto y conservar el precio aplicado en el momento de la compra.

Por ejemplo, si un cliente compra tres unidades del mismo producto, debemos registrar la cantidad y el precio unitario correspondiente.

## 3.5. Relaciones entre las entidades

Nuestro modelo conceptual tendrá las siguientes relaciones:

- Un usuario puede realizar muchas ventas.
- Una venta pertenece a un usuario.
- Una venta puede tener muchos detalles.
- Cada detalle corresponde a un producto.
- Un producto puede aparecer en muchos detalles de venta.

Representación conceptual:

```text
USUARIO
   |
   | 1:N
   |
 VENTA
   |
   | 1:N
   |
DETALLE_VENTA
   |
   | N:1
   |
PRODUCTO
```

Las relaciones entre entidades permiten representar cómo se conectan los datos dentro de nuestro negocio.

Estas relaciones serán implementadas posteriormente utilizando JPA y PostgreSQL.

# 4. Diseño de endpoints

Ahora que conocemos las funcionalidades y las entidades, podemos definir cómo los clientes se comunicarán con nuestro backend.

Un endpoint es una dirección que permite acceder a una funcionalidad específica de nuestra API.

En una API REST utilizaremos métodos HTTP para expresar qué operación queremos realizar.

## 4.1. Endpoints de usuarios

| Método HTTP | Endpoint             | Funcionalidad      |
| ----------- | -------------------- | ------------------ |
| POST        | `/api/auth/register` | Registrar usuario  |
| POST        | `/api/auth/login`    | Autenticar usuario |
| GET         | `/api/usuarios`      | Listar usuarios    |
| GET         | `/api/usuarios/{id}` | Consultar usuario  |
| PUT         | `/api/usuarios/{id}` | Actualizar usuario |
| DELETE      | `/api/usuarios/{id}` | Eliminar usuario   |

## 4.2. Endpoints de productos

| Método HTTP | Endpoint              | Funcionalidad       |
| ----------- | --------------------- | ------------------- |
| POST        | `/api/productos`      | Registrar producto  |
| GET         | `/api/productos`      | Listar productos    |
| GET         | `/api/productos/{id}` | Consultar producto  |
| PUT         | `/api/productos/{id}` | Actualizar producto |
| DELETE      | `/api/productos/{id}` | Eliminar producto   |

## 4.3. Endpoints de ventas

| Método HTTP | Endpoint                   | Funcionalidad                  |
| ----------- | -------------------------- | ------------------------------ |
| POST        | `/api/ventas`              | Registrar venta                |
| GET         | `/api/ventas`              | Consultar ventas               |
| GET         | `/api/ventas/{id}`         | Consultar una venta            |
| GET         | `/api/ventas/usuario/{id}` | Consultar ventas de un usuario |

## 4.4. Métodos HTTP

Los métodos HTTP permiten indicar qué tipo de operación queremos realizar sobre un recurso.

| Método | Operación                | Ejemplo             |
| ------ | ------------------------ | ------------------- |
| GET    | Consultar                | Obtener productos   |
| POST   | Crear                    | Registrar producto  |
| PUT    | Actualizar completamente | Actualizar producto |
| PATCH  | Actualizar parcialmente  | Cambiar precio      |
| DELETE | Eliminar                 | Eliminar producto   |

Es importante comprender que el endpoint representa el recurso o la operación disponible, mientras que el método HTTP determina el tipo de acción que queremos realizar.

## 4.5. Definición de permisos por roles

Desde el diseño debemos considerar qué usuarios pueden utilizar cada endpoint.

| Funcionalidad                | Administrador | Vendedor |
| ---------------------------- | ------------- | -------- |
| Registrar usuarios           | Sí            | No       |
| Consultar usuarios           | Sí            | No       |
| Gestionar productos          | Sí            | No       |
| Consultar productos          | Sí            | Sí       |
| Registrar ventas             | Sí            | Sí       |
| Consultar todas las ventas   | Sí            | No       |
| Consultar sus propias ventas | Sí            | Sí       |

Esta matriz será nuestra referencia cuando implementemos la autorización mediante Spring Security.

# 5. Estructura del proyecto

Nuestro backend será desarrollado con Java y Spring Boot, utilizando una arquitectura por capas.

¿Por qué no colocar todo el código dentro de un único controlador?

Porque necesitamos separar las responsabilidades para conseguir una aplicación organizada, mantenible y escalable.

## 5.1. Arquitectura por capas

Trabajaremos con los siguientes componentes:

### Controller

Es la capa encargada de recibir las solicitudes HTTP y devolver las respuestas al cliente.

Responsabilidades:

- Recibir las solicitudes.
- Obtener los datos enviados por el cliente.
- Invocar los métodos correspondientes del Service.
- Construir las respuestas HTTP.

### Service

Es la capa encargada de implementar la lógica de negocio.

Responsabilidades:

- Procesar las operaciones del sistema.
- Aplicar las reglas del negocio.
- Validar condiciones necesarias.
- Coordinar las operaciones entre diferentes componentes.

### Repository

Es la capa encargada de gestionar el acceso a los datos.

Responsabilidades:

- Consultar información.
- Guardar registros.
- Actualizar registros.
- Eliminar registros.

Posteriormente utilizaremos Spring Data JPA para facilitar estas operaciones.

### Entity

Representa las entidades que conforman nuestro modelo de datos.

Ejemplos:

- Usuario.
- Producto.
- Venta.
- DetalleVenta.

### DTO

Los DTO (Data Transfer Object) permiten definir los datos que recibimos y enviamos a través de nuestra API.

Nos ayudan a separar la información que utiliza internamente nuestro sistema de la información que exponemos al cliente.

### Security

Es el componente encargado de gestionar la seguridad de nuestra aplicación.

Responsabilidades:

- Autenticar usuarios.
- Verificar permisos.
- Proteger endpoints.
- Gestionar los mecanismos de autenticación mediante JWT.

### Config

Contendrá las configuraciones generales de nuestra aplicación.

## 5.2. Representación de la arquitectura

![Texto alternativo](/assets/1arquitectura.jpeg)

Spring Security actuará como una capa de protección que interviene en el procesamiento de las solicitudes antes de que estas lleguen a los controladores.

Los componentes Entity, DTO y Config complementarán la arquitectura.

## 5.3. Organización de paquetes

Esta será nuestra estructura inicial de referencia:

```text
gestion-backend/
│
├── src/
│   └── main/
│       │
│       ├── java/
│       │   └── com/devsenior/gestion/
│       │       │
│       │       ├── controller/
│       │       │
│       │       ├── service/
│       │       │
│       │       ├── repository/
│       │       │
│       │       ├── entity/
│       │       │
│       │       ├── dto/
│       │       │
│       │       ├── security/
│       │       │
│       │       └── config/
│       │
│       └── resources/
│           └── application.properties
│
└── pom.xml
```

Esta estructura nos permitirá separar claramente las responsabilidades y desarrollar cada módulo sin mezclar su lógica.

# 6. Flujo completo del backend

Este es uno de los conceptos más importantes de la clase.

Debemos comprender que cuando un cliente realiza una solicitud, esta atraviesa diferentes componentes antes de obtener una respuesta.

Tomemos como ejemplo el registro de una venta.

## 6.1. Escenario práctico

Un vendedor quiere registrar una venta que contiene dos productos.

El cliente envía una solicitud:

```http
POST /api/ventas
```

Con un cuerpo JSON similar a este:

```json
{
  "productos": [
    {
      "productoId": 1,
      "cantidad": 2
    },
    {
      "productoId": 3,
      "cantidad": 1
    }
  ]
}
```

Este JSON representa los productos que el vendedor desea incluir en la venta.

## 6.2. ¿Qué sucede dentro del backend?

El proceso general será el siguiente:

**1. Cliente**

Envía una solicitud HTTP con los datos de la venta.

**2. Spring Security**

Comprueba que el usuario esté autenticado y tenga autorización para registrar ventas.

**3. Controller**

Recibe la solicitud y entrega los datos al Service.

**4. Service**

Ejecuta las reglas de negocio:

- Verifica que los productos existan.
- Comprueba las existencias.
- Valida las cantidades.
- Calcula el total de la venta.
- Coordina el registro de la venta y sus detalles.

**5. Repository**

Consulta y guarda la información necesaria en la base de datos.

**6. PostgreSQL**

Almacena la venta y sus detalles.

**7. Respuesta HTTP**

El backend devuelve el resultado al cliente, por ejemplo, con el código HTTP `201 Created`.

## 6.3. Diagrama del flujo

![Texto alternativo](/assets/2flujo.jpeg)

## 6.4. ¿Qué papel cumple Spring Security?

Spring Security funciona como una capa de seguridad que interviene en el procesamiento de las solicitudes.

No reemplaza al Controller, Service ni Repository.

Su responsabilidad es verificar quién está realizando la solicitud y si tiene permisos para acceder al recurso solicitado.

Posteriormente, cuando implementemos JWT, utilizaremos el token para identificar al usuario y determinar sus permisos.

# 7. Planificación del desarrollo del proyecto

Antes de comenzar a programar, debemos establecer un orden de construcción.

Desarrollaremos el proyecto por etapas, aumentando progresivamente su complejidad.

## Hoja de ruta del proyecto

| Etapa | Actividad                  | Resultado esperado                                               |
| ----- | -------------------------- | ---------------------------------------------------------------- |
| 1     | Diseño y planificación     | Requerimientos, entidades, relaciones, endpoints y arquitectura. |
| 2     | Configuración del proyecto | Proyecto Spring Boot y dependencias iniciales.                   |
| 3     | Persistencia de datos      | PostgreSQL, entidades, relaciones, repositorios y JPA.           |
| 4     | Módulo de productos        | CRUD completo de productos.                                      |
| 5     | Módulo de usuarios         | Registro de usuarios y asignación de roles.                      |
| 6     | Autenticación y seguridad  | Spring Security, contraseñas cifradas y JWT.                     |
| 7     | Módulo de ventas           | Registro de ventas, detalles y lógica de negocio.                |
| 8     | Pruebas e integración      | Pruebas de endpoints, permisos e integración del sistema.        |

## Descripción de las etapas

### Etapa 1. Diseño y planificación

Analizaremos los requerimientos, identificaremos las entidades y diseñaremos la arquitectura del sistema.

### Etapa 2. Configuración del proyecto

Crearemos el proyecto Spring Boot, configuraremos las dependencias y prepararemos la estructura inicial.

### Etapa 3. Persistencia de datos

Integraremos PostgreSQL y trabajaremos con JPA, entidades, relaciones y repositorios.

### Etapa 4. Módulo de productos

Construiremos las operaciones CRUD para administrar los productos.

### Etapa 5. Módulo de usuarios

Implementaremos el registro de usuarios y la asignación de roles.

### Etapa 6. Autenticación y seguridad

Integraremos Spring Security, el almacenamiento seguro de contraseñas y la autenticación mediante JWT.

### Etapa 7. Módulo de ventas

Implementaremos el registro de ventas, los detalles de venta, las relaciones y las reglas de negocio.

### Etapa 8. Pruebas e integración

Realizaremos pruebas con Postman para verificar el funcionamiento de los endpoints, la autenticación y los permisos de los usuarios.
