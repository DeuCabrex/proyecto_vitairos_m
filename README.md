## Integrantes

- Benjamín — desarrollo del backend y su integración con la aplicación.
- Joan Lara — desarrollo de la aplicación móvil.

## Resumen del proyecto

**VITAIROS-M** es una aplicación Android de apoyo al bienestar emocional. Permite crear una cuenta e iniciar sesión, registrar check-ins emocionales, consultar el historial y acceder a las funciones disponibles según el rol del usuario.

## Funcionalidades implementadas

- Registro e inicio de sesión con roles de usuario.
- Roles de paciente, profesional y administrador, con opciones según sus permisos.
- Check-ins emocionales con estado de ánimo, nota y fecha.
- Consulta del historial de check-ins.
- Gestión de profesionales y citas.
- Panel de administración para editar datos, cambiar roles y eliminar usuarios.
- Frase motivacional con manejo de carga y una alternativa cuando no hay conexión.
- Persistencia en SQLite para los datos gestionados por el backend.
- Aplicación Android conectada al backend mediante una API REST.

## Tecnologías

- **Aplicación móvil:** Android, Kotlin y Jetpack Compose.
- **Comunicación:** Retrofit y API REST.
- **Backend:** Java y Spring Boot.
- **Base de datos:** SQLite.
- **Pruebas:** pruebas unitarias de la aplicación.

## Ejecución

El backend debe estar iniciado para usar las funciones que requieren datos del servidor. La dirección configurada en la aplicación debe corresponder al entorno de ejecución; por ejemplo, el emulador de Android suele acceder al equipo mediante `http://10.0.2.2:8080/`. Para un teléfono conectado por USB, puede usarse `adb reverse tcp:8080 tcp:8080` si ADB está disponible.

> Las credenciales de administración y la configuración de conexión deben manejarse de acuerdo con el entorno de prueba. No se deben publicar contraseñas, llaves de firma ni datos personales en el repositorio.
