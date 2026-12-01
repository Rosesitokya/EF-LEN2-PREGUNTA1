package com.ejemplo.cursos.service;

import com.ejemplo.cursos.model.Curso;
import com.ejemplo.cursos.model.EstadoCurso;
import com.ejemplo.cursos.repository.CursoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @Transactional(readOnly = true)
    public List<Curso> listar() {
        return cursoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    public Curso registrar(Curso curso) {
        curso.setId(null);
        if (curso.getEstado() == null) {
            curso.setEstado(EstadoCurso.ACTIVO);
        }
        return cursoRepository.save(curso);
    }

    public Curso actualizarEstado(Long id, EstadoCurso estado) {
        Curso curso = buscarPorId(id);
        curso.setEstado(estado);
        return cursoRepository.save(curso);
    }

    public void eliminar(Long id) {
        cursoRepository.delete(buscarPorId(id));
    }

    private Curso buscarPorId(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el curso con id " + id));
    }
}
