package com.ejemplo.cursos.repository;

import com.ejemplo.cursos.model.Curso;
import com.ejemplo.cursos.model.EstadoCurso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    long countByEstado(EstadoCurso estado);
}
