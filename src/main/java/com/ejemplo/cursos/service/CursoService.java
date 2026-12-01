package com.ejemplo.cursos.service;

import com.ejemplo.cursos.model.Curso;
import com.ejemplo.cursos.model.EstadoCurso;
import com.ejemplo.cursos.repository.CursoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
            curso.setEstado(EstadoCurso.VIGENTE);
        }
        return cursoRepository.save(curso);
    }

    @Transactional(readOnly = true)
    public Map<EstadoCurso, Long> contarPorEstado() {
        Map<EstadoCurso, Long> reporte = new LinkedHashMap<>();
        for (EstadoCurso estado : EstadoCurso.values()) {
            reporte.put(estado, cursoRepository.countByEstado(estado));
        }
        return reporte;
    }

    @Transactional(readOnly = true)
    public long contarTotal() {
        return cursoRepository.count();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> generarReporte() {
        Map<String, Object> reporte = new LinkedHashMap<>();
        reporte.put("total", contarTotal());
        reporte.put("porEstado", contarPorEstado());
        return reporte;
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
