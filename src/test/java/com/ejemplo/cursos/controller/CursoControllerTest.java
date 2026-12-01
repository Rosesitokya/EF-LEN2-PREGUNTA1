package com.ejemplo.cursos.controller;

import com.ejemplo.cursos.model.Curso;
import com.ejemplo.cursos.model.EstadoCurso;
import com.ejemplo.cursos.repository.CursoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CursoRepository cursoRepository;

    @BeforeEach
    void limpiarCursos() {
        cursoRepository.deleteAll();
    }

    @Test
    @WithMockUser
    void registraListaActualizaEstadoYEliminaCurso() throws Exception {
        mockMvc.perform(post("/cursos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("nombre", "Programación")
                        .param("creditos", "4")
                        .param("estado", "VIGENTE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cursos"));

        Curso curso = cursoRepository.findAll().get(0);
        mockMvc.perform(get("/cursos"))
                .andExpect(status().isOk())
                .andExpect(view().name("cursos/lista"))
                .andExpect(content().string(containsString("Programación")));

        mockMvc.perform(post("/cursos/{id}/estado", curso.getId())
                        .with(csrf())
                        .param("estado", "CERRADO"))
                .andExpect(status().is3xxRedirection());
        org.junit.jupiter.api.Assertions.assertEquals(
                EstadoCurso.CERRADO, cursoRepository.findById(curso.getId()).orElseThrow().getEstado());

        mockMvc.perform(post("/cursos/{id}/eliminar", curso.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        org.junit.jupiter.api.Assertions.assertFalse(cursoRepository.existsById(curso.getId()));
    }

    @Test
    @WithMockUser
    void formularioInformaErroresDeValidacion() throws Exception {
        mockMvc.perform(post("/cursos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("nombre", " ")
                        .param("creditos", "0")
                        .param("estado", "VIGENTE"))
                .andExpect(status().isOk())
                .andExpect(view().name("cursos/formulario"))
                .andExpect(model().attributeHasFieldErrors("curso", "nombre", "creditos"));
    }

    @Test
    @WithMockUser
    void formularioPermiteElegirEstadoYListadoMuestraIdentificador() throws Exception {
        mockMvc.perform(get("/cursos/nuevo"))
                .andExpect(status().isOk())
                .andExpect(view().name("cursos/formulario"))
                .andExpect(content().string(containsString("PROYECTADO")));

        cursoRepository.save(new Curso("Matemáticas", 3, EstadoCurso.VIGENTE));

        mockMvc.perform(get("/cursos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<th>ID</th>")))
                .andExpect(content().string(containsString("Matemáticas")));
    }

    @Test
    @WithMockUser
    void rutaPrincipalRedirigeAlListado() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cursos"));
    }

    @Test
    void rutasDeGestionExigenAutenticacionYLoginEsPublico() throws Exception {
        mockMvc.perform(get("/cursos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("Iniciar sesión")));
    }

    @Test
    void permiteIniciarSesionConCredencialesLocales() throws Exception {
        mockMvc.perform(formLogin("/login")
                        .user("user")
                        .password("password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cursos"));
    }

    @Test
    void recursosDeDisenoSonPublicos() throws Exception {
        mockMvc.perform(get("/css/app.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("--primary")));
    }

    @Test
    @WithMockUser
    void generaReporteConTotalYConteoPorEstado() throws Exception {
        cursoRepository.save(new Curso("Curso vigente", 3, EstadoCurso.VIGENTE));
        cursoRepository.save(new Curso("Curso cerrado", 4, EstadoCurso.CERRADO));
        cursoRepository.save(new Curso("Curso proyectado", 2, EstadoCurso.PROYECTADO));

        mockMvc.perform(get("/cursos/reporte"))
                .andExpect(status().isOk())
                .andExpect(view().name("cursos/reporte"))
                .andExpect(model().attribute("totalCursos", 3L))
                .andExpect(content().string(containsString("VIGENTE")))
                .andExpect(content().string(containsString("CERRADO")))
                .andExpect(content().string(containsString("PROYECTADO")));
    }
}
