package com.taller.ordenes.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ordenes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrdenReparacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombreCliente;

    @Column(nullable = false)
    private String equipo;

    @Column(nullable = false, length = 1000)
    private String problemaReportado;

    @Column(nullable = false)
    private LocalDate fechaIngreso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoOrden estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaServicio categoria;

    public OrdenReparacion(String nombreCliente, String equipo, String problemaReportado,
            LocalDate fechaIngreso, CategoriaServicio categoria) {
        this.nombreCliente = nombreCliente;
        this.equipo = equipo;
        this.problemaReportado = problemaReportado;
        this.fechaIngreso = fechaIngreso;
        this.categoria = categoria;
        this.estado = EstadoOrden.PENDIENTE;
    }

    public void cambiarEstado(EstadoOrden estado) {
        this.estado = estado;
    }
}
