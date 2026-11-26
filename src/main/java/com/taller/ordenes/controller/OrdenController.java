package com.taller.ordenes.controller;

import java.net.URI;
import java.util.List;

import com.taller.ordenes.entity.EstadoOrden;
import com.taller.ordenes.service.OrdenService;
import com.taller.ordenes.service.OrdenService.Orden;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ordenes")
public class OrdenController {

    private final OrdenService service;

    public OrdenController(OrdenService service) {
        this.service = service;
    }

    @GetMapping
    public List<Orden> listar(@RequestParam(required = false) EstadoOrden estado) {
        return service.listar(estado);
    }

    @GetMapping("/{id}")
    public Orden obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Orden> crear(@RequestBody CrearOrden solicitud) {
        Orden orden = service.crear(solicitud.nombreCliente(), solicitud.equipo(),
                solicitud.problemaReportado(), solicitud.categoriaId());
        return ResponseEntity.created(URI.create("/ordenes/" + orden.id())).body(orden);
    }

    @PatchMapping("/{id}/estado")
    public Orden cambiarEstado(@PathVariable Long id, @RequestBody CambiarEstado solicitud) {
        return service.cambiarEstado(id, solicitud.estado());
    }

    public record CrearOrden(String nombreCliente, String equipo, String problemaReportado, Long categoriaId) {
    }

    public record CambiarEstado(EstadoOrden estado) {
    }
}
