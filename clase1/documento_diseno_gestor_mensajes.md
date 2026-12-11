# Documento de diseño de la aplicación de ejemplo

**Proyecto:** Gestor de mensajes\
**Versión:** 1.0 --- Borrador didáctico\
**Propósito:** planificar la aplicación antes de implementar el código,
identificando las decisiones funcionales, de seguridad, datos y
arquitectura que guiarán el desarrollo con Spring Boot y Spring
Security.

------------------------------------------------------------------------

## 0. Cómo utilizar este documento

Este documento se construye paso a paso. Cada etapa toma decisiones que
servirán de entrada para la siguiente.

El orden de trabajo es:

1.  Definir el propósito y el alcance de la aplicación.
2.  Identificar actores y roles.
3.  Describir funcionalidades y casos de uso.
4.  Identificar recursos, endpoints y permisos.
5.  Diseñar el proceso de autenticación.
6.  Diseñar el modelo de datos.
7.  Definir la arquitectura y las responsabilidades.
8.  Relacionar las decisiones con los componentes de Spring Security.
9.  Establecer criterios de aceptación y un orden de implementación.

Las decisiones de este documento constituyen una **propuesta inicial
para el ejercicio académico**. Pueden ajustarse antes de programar.
Cuando una decisión sea una simplificación didáctica, se indicará
expresamente.

------------------------------------------------------------------------

# Paso 1. Definir la aplicación

## 1.1. Nombre y propósito

La aplicación se denominará **Gestor de mensajes**.

Su propósito es permitir que personas registradas publiquen y consulten
mensajes. También contará con funciones administrativas para gestionar
usuarios y moderar el contenido.

La aplicación será una API REST desarrollada con:

-   Java y Spring Boot.
-   Spring Web para exponer endpoints HTTP.
-   Spring Security para autenticación y autorización.
-   Spring Data JPA para la persistencia.
-   PostgreSQL como base de datos.

## 1.2. Problema que resuelve

Se necesita un servicio centralizado en el que los usuarios puedan
publicar mensajes y consultar el contenido disponible, mientras que
ciertas operaciones quedan reservadas a usuarios con privilegios
administrativos.

La aplicación debe distinguir entre:

-   Una persona que todavía no ha demostrado su identidad.
-   Una persona autenticada.
-   Una persona autenticada que, además, tiene autorización para
    realizar una operación concreta.

## 1.3. Alcance funcional inicial

La primera versión permitirá:

1.  Registrar una cuenta.
2.  Autenticarse mediante correo electrónico y contraseña.
3.  Consultar mensajes.
4.  Crear mensajes.
5.  Eliminar mensajes según los permisos asignados.
6.  Consultar usuarios mediante una operación administrativa.

## 1.4. Fuera del alcance de la primera versión

Para mantener el ejercicio enfocado, inicialmente no se implementarán:

-   Inicio de sesión con redes sociales.
-   OAuth 2.0 u OpenID Connect.
-   JWT.
-   Autenticación multifactor.
-   Recuperación de contraseñas por correo.
-   Carga de imágenes o archivos.
-   Chat en tiempo real.
-   Filtros de seguridad personalizados.
-   Una interfaz web completa.

**Resultado del paso:** tenemos un propósito y un alcance delimitado.
Esto evita diseñar componentes para funcionalidades que todavía no
necesitamos.

------------------------------------------------------------------------

# Paso 2. Identificar actores y roles

Un actor es quien interactúa con la aplicación. Un rol agrupa permisos
que se asignan a una cuenta.

## 2.1. Actores

  -----------------------------------------------------------------------
  Actor                               Descripción
  ----------------------------------- -----------------------------------
  Visitante                           Persona que todavía no se ha
                                      autenticado. Puede acceder a las
                                      operaciones públicas.

  Usuario registrado                  Persona que posee una cuenta y
                                      puede autenticarse.

  Administrador                       Usuario con privilegios adicionales
                                      para realizar tareas
                                      administrativas.
  -----------------------------------------------------------------------

## 2.2. Roles iniciales

La aplicación tendrá dos roles:

### `USER`

Puede:

-   Consultar mensajes.
-   Crear mensajes.
-   Consultar su propia información de cuenta.

### `ADMIN`

Puede:

-   Realizar las operaciones disponibles para `USER`.
-   Eliminar mensajes de cualquier usuario.
-   Consultar el listado de usuarios.

## 2.3. Relación entre cuentas y roles

En la primera versión, cada cuenta tendrá al menos un rol. El modelo
permitirá que una cuenta tenga más de un rol, aunque el ejercicio puede
comenzar asignando un único rol a cada usuario.

Los roles no son nombres decorativos: se utilizarán para expresar
permisos en las reglas de autorización.

**Resultado del paso:** están identificados los actores y los roles.
Todavía no hemos decidido cómo Spring Security los recuperará o
evaluará.

------------------------------------------------------------------------

# Paso 3. Describir las funcionalidades y los casos de uso

Los casos de uso describen qué intenta conseguir cada actor desde el
punto de vista funcional.

  -----------------------------------------------------------------------
  ID                Caso de uso       Actor principal   Resultado
                                                        esperado
  ----------------- ----------------- ----------------- -----------------
  CU-01             Registrar cuenta  Visitante         Se crea una
                                                        cuenta nueva.

  CU-02             Autenticarse      Usuario           El sistema valida
                                      registrado        las credenciales.

  CU-03             Consultar         Usuario           Se devuelve la
                    mensajes          autenticado       lista de
                                                        mensajes.

  CU-04             Crear mensaje     Usuario           Se almacena un
                                      autenticado       mensaje asociado
                                                        al usuario.

  CU-05             Eliminar mensaje  Usuario           Se elimina un
                    propio            autenticado       mensaje que
                                                        pertenece al
                                                        usuario, si esta
                                                        función se
                                                        habilita.

  CU-06             Eliminar          Administrador     Se elimina el
                    cualquier mensaje                   mensaje indicado.

  CU-07             Consultar         Administrador     Se devuelve
                    usuarios                            información no
                                                        sensible de las
                                                        cuentas.

  CU-08             Consultar cuenta  Usuario           Se devuelve la
                    propia            autenticado       información de su
                                                        propia cuenta.
  -----------------------------------------------------------------------

## 3.1. Reglas funcionales iniciales

-   El correo electrónico debe ser único.
-   Una cuenta debe tener una contraseña almacenada de forma segura.
-   Un mensaje debe tener un autor.
-   Un usuario no debe poder suplantar a otro indicando libremente el
    identificador del autor al crear un mensaje.
-   La respuesta de consulta de usuarios nunca debe incluir contraseñas
    ni hashes de contraseñas.
-   El rol administrativo no debe asignarse libremente desde el
    formulario público de registro.

## 3.2. Decisión sobre el registro

El registro público creará cuentas con el rol `USER`. La creación o
asignación del rol `ADMIN` será una tarea controlada, por ejemplo
mediante datos iniciales de desarrollo o una operación administrativa
protegida.

**Resultado del paso:** las funcionalidades se han convertido en casos
de uso y reglas de negocio comprensibles.

------------------------------------------------------------------------

# Paso 4. Identificar recursos, endpoints y permisos

Ahora traducimos las funcionalidades a recursos HTTP. Esta etapa es la
base para diseñar las reglas de autorización.

## 4.1. Propuesta de endpoints

  ----------------------------------------------------------------------------
  Método            Endpoint               Operación         Acceso requerido
  ----------------- ---------------------- ----------------- -----------------
  `POST`            `/api/auth/register`   Registrar una     Público
                                           cuenta            

  `GET`             `/api/messages`        Consultar         `USER` o `ADMIN`
                                           mensajes          

  `POST`            `/api/messages`        Crear un mensaje  `USER` o `ADMIN`

  `DELETE`          `/api/messages/{id}`   Eliminar un       `ADMIN` en la
                                           mensaje           primera versión

  `GET`             `/api/admin/users`     Consultar         `ADMIN`
                                           usuarios          

  `GET`             `/api/users/me`        Consultar la      `USER` o `ADMIN`
                                           cuenta propia     
  ----------------------------------------------------------------------------

El mecanismo HTTP Basic no necesita necesariamente un endpoint de login
propio: el cliente envía las credenciales en las peticiones protegidas y
Spring Security procesa la autenticación.

## 4.2. Matriz de autorización

  Operación                     Visitante   `USER`   `ADMIN`
  ---------------------------- ----------- -------- ---------
  Registrar cuenta                 Sí         Sí       Sí
  Consultar mensajes               No         Sí       Sí
  Crear mensaje                    No         Sí       Sí
  Eliminar cualquier mensaje       No         No       Sí
  Consultar usuarios               No         No       Sí
  Consultar cuenta propia          No         Sí       Sí

## 4.3. Autorización por rol y autorización por recurso

No todas las decisiones se resuelven comprobando un rol.

Por ejemplo, si en una versión futura se permite que un usuario elimine
sus propios mensajes, la regla no será simplemente «tener rol `USER`».
También habrá que comprobar que el mensaje solicitado pertenece al
usuario autenticado.

Esto introduce dos niveles:

-   **Autorización por rol o autoridad:** determina si el usuario puede
    realizar una categoría de operación.
-   **Autorización por recurso:** determina si puede actuar sobre ese
    registro concreto.

Para mantener simple la primera versión, la eliminación quedará
reservada a `ADMIN`. La autorización por propiedad se puede incorporar
como ampliación didáctica posterior.

**Resultado del paso:** contamos con una matriz de acceso que podrá
convertirse en reglas de autorización de Spring Security.

------------------------------------------------------------------------

# Paso 5. Diseñar la autenticación

La autenticación responde a la pregunta: **¿quién está realizando esta
petición y cómo comprobamos su identidad?**

## 5.1. Identificador y credenciales

  -----------------------------------------------------------------------
  Decisión                            Propuesta
  ----------------------------------- -----------------------------------
  Identificador del usuario           Correo electrónico

  Credencial                          Contraseña

  Mecanismo HTTP inicial              HTTP Basic

  Almacenamiento de contraseña        Hash BCrypt mediante
                                      `PasswordEncoder`

  Fuente de usuarios                  PostgreSQL

  Fuente de roles                     PostgreSQL
  -----------------------------------------------------------------------

## 5.2. Flujo conceptual de autenticación

1.  Un cliente solicita un recurso protegido.
2.  El cliente envía sus credenciales mediante HTTP Basic.
3.  La cadena de filtros de Spring Security procesa la petición.
4.  El filtro correspondiente obtiene las credenciales y construye una
    solicitud de autenticación.
5.  `AuthenticationManager` coordina el proceso.
6.  Un proveedor compatible, en este diseño `DaoAuthenticationProvider`,
    ejecuta la autenticación.
7.  `UserDetailsService` recupera los datos del usuario y sus
    autoridades.
8.  `PasswordEncoder` comprueba la contraseña presentada frente al hash
    almacenado.
9.  Si la autenticación es correcta, se establece la información de
    autenticación en el contexto de seguridad.
10. La petición continúa hacia la evaluación de autorización.

## 5.3. Consideraciones sobre HTTP Basic

HTTP Basic es útil para enseñar el flujo de autenticación porque permite
observar con claridad cómo se presentan las credenciales en cada
petición.

Sin embargo:

-   Debe utilizarse sobre HTTPS fuera de un entorno local controlado.
-   No se deben registrar las contraseñas ni las cabeceras de
    autorización en logs.
-   Las credenciales se envían en cada petición protegida.
-   HTTP Basic no equivale a un sistema de sesiones ni a JWT.

Para el ejercicio, se utilizará en un entorno local y con fines
didácticos. La configuración final debe evitar exponer credenciales en
redes sin cifrado.

## 5.4. Qué no hace cada componente

-   `UserDetailsService` recupera la información del usuario; no compara
    la contraseña.
-   `PasswordEncoder` verifica la contraseña; no busca usuarios en la
    base de datos.
-   `AuthenticationManager` coordina la autenticación; no implementa por
    sí mismo el mecanismo concreto de comprobación.
-   `DaoAuthenticationProvider` implementa el mecanismo basado en los
    datos recuperados por `UserDetailsService` y la verificación
    realizada con `PasswordEncoder`.

**Resultado del paso:** sabemos qué mecanismo de autenticación
utilizaremos y qué información requiere.

------------------------------------------------------------------------

# Paso 6. Diseñar el modelo de datos

El modelo de datos debe representar las entidades que la aplicación
necesita, incluyendo la identidad y los permisos.

## 6.1. Entidades principales

La primera versión tendrá estas entidades:

-   `User`: cuenta de una persona.
-   `Role`: rol asignable a una cuenta.
-   `Message`: mensaje publicado por una cuenta.

## 6.2. Tabla `users`

  Campo        Tipo conceptual          Restricciones
  ------------ ------------------------ -------------------------------
  `id`         Identificador numérico   Clave primaria
  `email`      Texto                    Obligatorio, único
  `password`   Texto                    Obligatorio; almacena el hash
  `enabled`    Booleano                 Obligatorio

La contraseña nunca se almacenará en texto plano.

## 6.3. Tabla `roles`

  Campo    Tipo conceptual          Restricciones
  -------- ------------------------ --------------------
  `id`     Identificador numérico   Clave primaria
  `name`   Texto                    Obligatorio, único

Valores iniciales:

-   `ROLE_USER`
-   `ROLE_ADMIN`

Se recomienda guardar las autoridades con el prefijo `ROLE_` para que
coincidan claramente con las convenciones de Spring Security.

## 6.4. Tabla intermedia `user_roles`

  Campo       Tipo conceptual        Restricciones
  ----------- ---------------------- ---------------
  `user_id`   Referencia a `users`   Clave foránea
  `role_id`   Referencia a `roles`   Clave foránea

La combinación de `user_id` y `role_id` debe ser única para evitar
asignaciones duplicadas.

## 6.5. Tabla `messages`

  Campo          Tipo conceptual          Restricciones
  -------------- ------------------------ ----------------------
  `id`           Identificador numérico   Clave primaria
  `content`      Texto                    Obligatorio
  `created_at`   Fecha y hora             Obligatorio
  `user_id`      Referencia a `users`     Clave foránea; autor

## 6.6. Relaciones

-   Un usuario puede tener varios roles.
-   Un rol puede estar asignado a varios usuarios.
-   Un usuario puede publicar muchos mensajes.
-   Cada mensaje pertenece a un usuario.

Representación conceptual:

``` text
USER  * ───── * ROLE
  |
  | 1
  |
  | *
MESSAGE
```

La relación muchos-a-muchos entre usuarios y roles se implementará
mediante la tabla intermedia `user_roles`.

## 6.7. Datos iniciales

Para facilitar las pruebas, el entorno de desarrollo puede iniciar con:

-   Un usuario de prueba con rol `USER`.
-   Un usuario de prueba con rol `ADMIN`.
-   Los dos registros de roles.

Las contraseñas de prueba deben almacenarse ya codificadas con el
`PasswordEncoder` configurado. No se deben incluir credenciales reales
en el repositorio del proyecto.

**Resultado del paso:** conocemos las entidades, atributos y relaciones
que necesitará la persistencia.

------------------------------------------------------------------------

# Paso 7. Diseñar la arquitectura de la aplicación

La arquitectura organiza las responsabilidades para evitar que toda la
lógica quede concentrada en controladores o configuraciones de
seguridad.

## 7.1. Capas de la aplicación

  -----------------------------------------------------------------------
  Capa                                Responsabilidad
  ----------------------------------- -----------------------------------
  Controller                          Recibir solicitudes HTTP y devolver
                                      respuestas.

  Service                             Ejecutar reglas de negocio.

  Repository                          Consultar y persistir entidades
                                      mediante JPA.

  Model / Entity                      Representar los datos persistidos.

  Security                            Configurar autenticación,
                                      autorización y acceso protegido.
  -----------------------------------------------------------------------

## 7.2. Flujo de una petición protegida

``` text
Cliente HTTP
    |
    v
SecurityFilterChain
    |
    +--> Autenticación, si se requieren credenciales
    |
    +--> Autorización según las reglas configuradas
    |
    v
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
PostgreSQL
```

La seguridad es transversal: controla el acceso antes de que la petición
llegue al controlador protegido. No reemplaza las capas de negocio y
persistencia.

## 7.3. Responsabilidad de la carga de usuarios

Durante la autenticación, `UserDetailsService` necesita recuperar el
usuario y sus roles. Para ello, utilizará la capa de persistencia,
normalmente a través de un repositorio de usuarios.

La recuperación de identidad para Spring Security no debe confundirse
con la lógica de negocio de los mensajes.

## 7.4. Organización de paquetes propuesta

``` text
com.example.messages
├── config
│   └── SecurityConfig
├── controller
│   ├── AuthController
│   ├── MessageController
│   └── UserController
├── service
│   ├── MessageService
│   └── UserService
├── repository
│   ├── MessageRepository
│   ├── UserRepository
│   └── RoleRepository
├── model
│   ├── User
│   ├── Role
│   └── Message
├── security
│   └── CustomUserDetailsService
└── dto
    ├── RegisterRequest
    ├── MessageRequest
    └── MessageResponse
```

Esta es una organización inicial, no una estructura obligatoria de
Spring. Puede ajustarse a medida que el proyecto crezca.

**Resultado del paso:** tenemos una separación de responsabilidades y
una estructura inicial de paquetes.

------------------------------------------------------------------------

# Paso 8. Relacionar el diseño con Spring Security

En esta etapa traducimos las decisiones anteriores a los componentes del
framework.

  -----------------------------------------------------------------------
  Decisión o necesidad                Componente o mecanismo
  ----------------------------------- -----------------------------------
  Definir qué filtros procesan las    `SecurityFilterChain`
  peticiones                          

  Procesar las credenciales HTTP      `BasicAuthenticationFilter`
  Basic                               

  Coordinar la autenticación          `AuthenticationManager`

  Implementar autenticación con       `DaoAuthenticationProvider`
  usuario y contraseña                

  Recuperar usuario y roles desde     `UserDetailsService`
  PostgreSQL                          

  Verificar la contraseña             `PasswordEncoder`

  Representar la autenticación        `Authentication`
  resultante                          

  Mantener disponible el contexto de  `SecurityContextHolder`
  seguridad                           

  Evaluar las reglas de autorización  Mecanismos de autorización de
                                      Spring Security, incluido
                                      `AuthorizationFilter`
  -----------------------------------------------------------------------

## 8.1. Decisiones de configuración que habrá que implementar

La configuración deberá expresar, como mínimo:

1.  Qué endpoints son públicos.
2.  Qué endpoints requieren autenticación.
3.  Qué endpoints requieren el rol `ADMIN`.
4.  Qué mecanismo de autenticación se utilizará.
5.  Qué `AuthenticationProvider` se configurará.
6.  Qué `UserDetailsService` recuperará usuarios.
7.  Qué `PasswordEncoder` verificará contraseñas.

## 8.2. Precisión sobre el flujo interno

La tabla anterior relaciona responsabilidades con componentes, pero no
debe interpretarse como una cadena rígida en la que todos los
componentes se ejecutan siempre uno detrás de otro.

Por ejemplo, `AuthenticationManager` es una abstracción de coordinación.
Una implementación habitual, `ProviderManager`, delega en los
proveedores configurados que admitan el tipo de autenticación recibido.

Además, los filtros concretos que intervienen dependen de la
configuración y del mecanismo de autenticación. La arquitectura de
Spring Security se organiza mediante una cadena de filtros, no mediante
una única secuencia universal para todas las aplicaciones.

**Resultado del paso:** cada decisión funcional y de seguridad tiene una
correspondencia técnica que podremos configurar.

------------------------------------------------------------------------

# Paso 9. Definir criterios de aceptación

Antes de programar, debemos establecer cómo sabremos que la aplicación
funciona correctamente.

## 9.1. Registro

-   [ ] Una persona puede registrar una cuenta con un correo electrónico
    disponible.
-   [ ] El sistema rechaza un correo electrónico duplicado.
-   [ ] La contraseña se almacena como hash, nunca en texto plano.
-   [ ] El registro público asigna el rol `ROLE_USER`.
-   [ ] El registro público no permite asignarse el rol `ROLE_ADMIN`.

## 9.2. Autenticación

-   [ ] Una cuenta existente puede autenticarse con sus credenciales
    correctas.
-   [ ] Una contraseña incorrecta no permite autenticarse.
-   [ ] Un usuario inexistente no puede acceder a recursos protegidos.
-   [ ] La información de autenticación queda disponible para las
    decisiones de autorización.

## 9.3. Autorización

-   [ ] Un visitante no puede consultar mensajes protegidos.
-   [ ] Un usuario autenticado puede consultar mensajes.
-   [ ] Un usuario autenticado puede crear mensajes.
-   [ ] Un usuario con rol `USER` no puede consultar el listado
    administrativo de usuarios.
-   [ ] Un usuario con rol `ADMIN` puede consultar el listado
    administrativo.
-   [ ] Un usuario con rol `USER` no puede eliminar cualquier mensaje si
    esa operación está reservada a `ADMIN`.

## 9.4. Persistencia

-   [ ] Los usuarios se almacenan en PostgreSQL.
-   [ ] Los roles se almacenan y se relacionan con los usuarios.
-   [ ] Los mensajes conservan la referencia a su autor.
-   [ ] Las relaciones se recuperan correctamente al consultar los
    datos.

**Resultado del paso:** tenemos condiciones observables para validar la
implementación, no solo una lista de clases que compilan.

------------------------------------------------------------------------

# Paso 10. Planificar el orden de implementación

El orden de desarrollo debe reducir la cantidad de conceptos nuevos que
se introducen al mismo tiempo.

Se propone dividir el trabajo en incrementos.

## Fase 1. Aplicación funcional sin seguridad persistente

1.  Crear el proyecto Spring Boot.
2.  Configurar PostgreSQL y JPA.
3.  Crear la entidad `Message`.
4.  Crear `MessageRepository`.
5.  Crear `MessageService`.
6.  Crear `MessageController`.
7.  Probar las operaciones básicas.

**Objetivo:** comprender el flujo Controller → Service → Repository →
PostgreSQL.

## Fase 2. Modelo de usuarios y roles

1.  Crear las entidades `User` y `Role`.
2.  Definir la relación entre ambas.
3.  Crear sus repositorios.
4.  Insertar roles iniciales.
5.  Crear usuarios de prueba.

**Objetivo:** tener usuarios y roles persistidos antes de conectarlos
con Spring Security.

## Fase 3. Autenticación con Spring Security

1.  Incorporar Spring Security.
2.  Configurar `SecurityFilterChain`.
3.  Configurar HTTP Basic.
4.  Implementar `UserDetailsService`.
5.  Configurar `PasswordEncoder`.
6.  Configurar `DaoAuthenticationProvider`.
7.  Conectar el proveedor con el `AuthenticationManager`.
8.  Probar credenciales válidas e inválidas.

**Objetivo:** comprender y verificar el proceso de autenticación.

## Fase 4. Autorización

1.  Definir las reglas de acceso a los endpoints.
2.  Permitir el registro público.
3.  Exigir autenticación para consultar y crear mensajes.
4.  Restringir las operaciones administrativas al rol `ADMIN`.
5.  Probar accesos permitidos y denegados.

**Objetivo:** distinguir claramente autenticación de autorización.

## Fase 5. Pruebas y revisión

1.  Probar cada endpoint con un visitante.
2.  Probar cada endpoint con un usuario `USER`.
3.  Probar cada endpoint con un usuario `ADMIN`.
4.  Verificar los códigos HTTP y las respuestas.
5.  Comprobar que no se exponen contraseñas ni información sensible.
6.  Revisar que las reglas de negocio no dependan únicamente de la
    interfaz o del cliente.

**Objetivo:** validar el comportamiento completo de la aplicación.

------------------------------------------------------------------------

# Resumen: qué hemos decidido antes de escribir código

  Área                         Decisión de diseño
  ---------------------------- ---------------------------------------------------
  Aplicación                   API REST de gestión de mensajes
  Framework                    Spring Boot
  Persistencia                 Spring Data JPA y PostgreSQL
  Actores                      Visitante, usuario y administrador
  Roles                        `ROLE_USER`, `ROLE_ADMIN`
  Identificador                Correo electrónico
  Credencial                   Contraseña
  Autenticación inicial        HTTP Basic
  Verificación de contraseña   BCrypt mediante `PasswordEncoder`
  Recuperación del usuario     `UserDetailsService`
  Proveedor concreto           `DaoAuthenticationProvider`
  Coordinación                 `AuthenticationManager`
  Autorización                 Reglas por endpoint y rol
  Arquitectura                 Controller, Service, Repository, Model y Security

------------------------------------------------------------------------

# Preguntas que deben poder responderse antes de programar

1.  ¿Qué problema resuelve la aplicación?
2.  ¿Quiénes la utilizan?
3.  ¿Qué puede hacer cada tipo de usuario?
4.  ¿Qué endpoints representan esas funcionalidades?
5.  ¿Cuáles son públicos y cuáles están protegidos?
6.  ¿Cómo se identifica al usuario?
7.  ¿Dónde se almacenan sus credenciales y roles?
8.  ¿Cómo se verifica la contraseña?
9.  ¿Qué componente recupera los datos del usuario?
10. ¿Qué componente coordina la autenticación?
11. ¿Qué componente implementa el mecanismo concreto?
12. ¿Dónde se aplican las reglas de autorización?
13. ¿Cómo se conecta la seguridad con el resto de la arquitectura?
14. ¿Qué pruebas demostrarán que las reglas funcionan?

Si podemos responder estas preguntas, ya no estaremos empezando a
programar a ciegas: tendremos un diseño que justifica las decisiones
técnicas.

------------------------------------------------------------------------

## Nota didáctica final

La planificación no consiste en dibujar primero todas las clases que
tendrá el proyecto. Consiste en comprender el problema, identificar las
reglas y responsabilidades, y luego elegir los componentes técnicos que
las implementarán.

La secuencia conceptual que queremos que el estudiante interiorice es:

**Necesidad de la aplicación → funcionalidades → actores y permisos →
autenticación → datos → arquitectura → componentes de Spring Security →
implementación → pruebas.**
