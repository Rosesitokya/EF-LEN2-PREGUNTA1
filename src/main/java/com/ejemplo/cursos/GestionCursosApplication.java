package com.ejemplo.cursos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import com.ejemplo.cursos.model.Curso;
import com.ejemplo.cursos.model.EstadoCurso;
import com.ejemplo.cursos.repository.CursoRepository;

@SpringBootApplication
public class GestionCursosApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionCursosApplication.class, args);
    }

    @Bean
    ApplicationRunner cargarCursosIniciales(CursoRepository cursoRepository) {
        return args -> {
            if (cursoRepository.count() == 0) {
                cursoRepository.save(new Curso("Programación Java", 4, EstadoCurso.VIGENTE));
                cursoRepository.save(new Curso("Administración de Bases de Datos", 3, EstadoCurso.VIGENTE));
                cursoRepository.save(new Curso("Arquitectura de Software", 4, EstadoCurso.PROYECTADO));
                cursoRepository.save(new Curso("Introducción a la Informática", 2, EstadoCurso.CERRADO));
            }
        };
    }
}
