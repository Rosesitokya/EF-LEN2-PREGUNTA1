package com.ejemplo.cursos.controller;

import com.ejemplo.cursos.model.Curso;
import com.ejemplo.cursos.model.EstadoCurso;
import com.ejemplo.cursos.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @ModelAttribute("estados")
    public EstadoCurso[] estados() {
        return EstadoCurso.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cursos", cursoService.listar());
        model.addAttribute("porEstado", cursoService.contarPorEstado());
        model.addAttribute("totalCursos", cursoService.contarTotal());
        return "cursos/lista";
    }

    @GetMapping("/reporte")
    public String reporte(Model model) {
        model.addAttribute("reporte", cursoService.generarReporte());
        model.addAttribute("porEstado", cursoService.contarPorEstado());
        model.addAttribute("totalCursos", cursoService.contarTotal());
        return "cursos/reporte";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("curso", new Curso());
        return "cursos/formulario";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("curso") Curso curso,
                            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "cursos/formulario";
        }
        cursoService.registrar(curso);
        return "redirect:/cursos";
    }

    @PostMapping("/{id}/estado")
    public String actualizarEstado(@PathVariable Long id,
                                   @RequestParam EstadoCurso estado,
                                   RedirectAttributes redirectAttributes) {
        cursoService.actualizarEstado(id, estado);
        redirectAttributes.addFlashAttribute("mensaje", "Estado del curso actualizado.");
        return "redirect:/cursos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        cursoService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Curso eliminado.");
        return "redirect:/cursos";
    }
}
