# Gestión de cursos

Aplicación MVC para registrar y listar cursos, actualizar su estado y eliminarlos.

## Requisitos

- Java 17 o superior
- Maven 3.6 o superior

## Ejecutar

```bash
mvn spring-boot:run
```

Abra <http://localhost:8080>. La aplicación solicita iniciar sesión antes de acceder al módulo y luego redirige al listado de cursos. El usuario predeterminado es `user`; Spring Boot genera una contraseña aleatoria y la muestra en el registro de inicio. La aplicación usa una base H2 en memoria; los datos se reinician al detenerla.

Para despliegues reales, configure credenciales y almacenamiento de usuarios seguros; no use la contraseña generada para entornos productivos ni comparta el registro de inicio.

## Probar

```bash
mvn test
```
