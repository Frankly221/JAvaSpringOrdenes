package com.taller.ordenes.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taller.ordenes.service.CategoriaService;
import com.taller.ordenes.service.CategoriaService.Categoria;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Categoria> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Categoria obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Categoria> crear(@RequestBody CrearCategoria solicitud) {
        Categoria categoria = service.crear(solicitud.nombre());
        return ResponseEntity.created(URI.create("/categorias/" + categoria.id())).body(categoria);
    }

    public record CrearCategoria(String nombre) {
    }
}
