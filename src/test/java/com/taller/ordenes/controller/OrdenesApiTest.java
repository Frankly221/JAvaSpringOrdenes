package com.taller.ordenes.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.taller.ordenes.entity.CategoriaServicio;
import com.taller.ordenes.entity.EstadoOrden;
import com.taller.ordenes.entity.OrdenReparacion;
import com.taller.ordenes.repository.CategoriaRepository;
import com.taller.ordenes.repository.OrdenRepository;
import com.taller.ordenes.service.CategoriaService;
import com.taller.ordenes.service.OrdenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({OrdenController.class, CategoriaController.class})
@Import({OrdenService.class, CategoriaService.class})
class OrdenesApiTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrdenRepository ordenRepository;

    @MockitoBean
    private CategoriaRepository categoriaRepository;

    @Test
    void creaUnaCategoriaYDevuelveSuUbicacion() throws Exception {
        when(categoriaRepository.save(any(CategoriaServicio.class))).thenAnswer(invocacion -> {
            CategoriaServicio categoria = invocacion.getArgument(0);
            ReflectionTestUtils.setField(categoria, "id", 4L);
            return categoria;
        });

        mvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":" Hardware "}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/categorias/4"))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nombre").value("Hardware"));
    }

    @Test
    void listaLasCategorias() throws Exception {
        when(categoriaRepository.findAll(Sort.by("id"))).thenReturn(List.of(categoria()));

        mvc.perform(get("/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(4))
                .andExpect(jsonPath("$[0].nombre").value("Hardware"));
    }

    @Test
    void devuelveUnaCategoriaPorId() throws Exception {
        when(categoriaRepository.findById(4L)).thenReturn(Optional.of(categoria()));

        mvc.perform(get("/categorias/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nombre").value("Hardware"));
    }

    @Test
    void rechazaUnaCategoriaSinNombre() throws Exception {
        mvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
        verifyNoInteractions(categoriaRepository);
    }

    @Test
    void responde404SiLaCategoriaNoExiste() throws Exception {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(get("/categorias/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la categoría 99."));
    }

    @Test
    void creaUnaOrdenPendienteYDevuelveSuUbicacion() throws Exception {
        when(categoriaRepository.findById(4L)).thenReturn(Optional.of(categoria()));
        when(ordenRepository.save(any(OrdenReparacion.class))).thenAnswer(invocacion -> {
            OrdenReparacion orden = invocacion.getArgument(0);
            ReflectionTestUtils.setField(orden, "id", 7L);
            return orden;
        });

        mvc.perform(post("/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombreCliente":"Ana","equipo":"Lenovo","problemaReportado":"No enciende","categoriaId":4}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/ordenes/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.categoriaId").value(4));
    }

    @Test
    void listaLasOrdenesSinFiltro() throws Exception {
        when(ordenRepository.findAll(Sort.by("id"))).thenReturn(List.of(ordenPendiente()));

        mvc.perform(get("/ordenes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7));
    }

    @Test
    void filtraOrdenesPorEstado() throws Exception {
        when(ordenRepository.findByEstadoOrderByIdAsc(EstadoOrden.PENDIENTE))
                .thenReturn(List.of(ordenPendiente()));

        mvc.perform(get("/ordenes").param("estado", "PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    @Test
    void devuelveUnaOrdenPorId() throws Exception {
        when(ordenRepository.findById(7L)).thenReturn(Optional.of(ordenPendiente()));

        mvc.perform(get("/ordenes/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.fechaIngreso").value("2026-11-26"));
    }

    @Test
    void responde400SiFaltaElProblemaReportado() throws Exception {
        mvc.perform(post("/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombreCliente":"Ana","equipo":"Lenovo","categoriaId":4}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("problemaReportado debe tener entre 1 y 1000 caracteres."));
        verifyNoInteractions(ordenRepository, categoriaRepository);
    }

    @Test
    void responde404AlCrearUnaOrdenConCategoriaInexistente() throws Exception {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(post("/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombreCliente":"Ana","equipo":"Lenovo","problemaReportado":"No enciende","categoriaId":99}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la categoría 99."));
        verifyNoInteractions(ordenRepository);
    }

    @Test
    void responde404SiLaOrdenNoExiste() throws Exception {
        when(ordenRepository.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(get("/ordenes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la orden 99."));
    }

    @Test
    void cambiaElEstadoDeUnaOrden() throws Exception {
        when(ordenRepository.findForUpdateById(7L)).thenReturn(Optional.of(ordenPendiente()));

        mvc.perform(patch("/ordenes/7/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"EN_REPARACION"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_REPARACION"));
    }

    @Test
    void responde409SiUnaOrdenPendientePasaDirectamenteALista() throws Exception {
        when(ordenRepository.findForUpdateById(7L)).thenReturn(Optional.of(ordenPendiente()));

        mvc.perform(patch("/ordenes/7/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"LISTA"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No se puede cambiar el estado de PENDIENTE a LISTA."));
    }

    @Test
    void responde400SiElFiltroDeEstadoNoEsValido() throws Exception {
        mvc.perform(get("/ordenes").param("estado", "DESCONOCIDO"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(ordenRepository);
    }

    private static OrdenReparacion ordenPendiente() {
        var orden = new OrdenReparacion("Ana", "Lenovo", "No enciende", LocalDate.of(2026, 11, 26), categoria());
        ReflectionTestUtils.setField(orden, "id", 7L);
        return orden;
    }

    private static CategoriaServicio categoria() {
        var categoria = new CategoriaServicio("Hardware");
        ReflectionTestUtils.setField(categoria, "id", 4L);
        return categoria;
    }
}
