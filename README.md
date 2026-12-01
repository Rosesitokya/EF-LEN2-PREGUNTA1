# Gestión de cursos

Aplicación MVC para registrar y listar cursos, actualizar su estado y eliminarlos.

## Requisitos

- Java 17 o superior
- Maven 3.6 o superior

## Ejecutar

```bash
mvn spring-boot:run
```

Abra <http://localhost:8080> o <http://localhost:8080/cursos>. La ruta principal redirige al listado. La aplicación usa una base H2 en memoria; los datos se reinician al detenerla.

## Probar

```bash
mvn test
```
