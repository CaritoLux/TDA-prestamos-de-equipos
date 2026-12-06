package com.uthh.edd.unidad1.tda;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Autor: Cesar Jose Hernandez Caro
 * Grupo: 4C
 * Matricula: 20251035
 * Descripción: TDA Prestamos de Equipos. Hereda de equipo, codigo y nombre, y
 * agrega el control del prestamo: a quien se presto, cuando y hasta cuando,
 * y si esta disponible.
 */
public class PrestamoEquipo extends Equipo {
    //Constantes
    public static final double MULTA_POR_DIA = 25.0;//Pesos por cada día de retraso
    public static final double CARGO_POR_DANIO = 500.0;//Cargo si se devuelve dañado
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    //Atributos encapsulados con private
    private String usuarioAsignado;//Persona al que se le presta
    private LocalDate fechaPrestamo;//Dia en que se presto ele equipo
    private LocalDate fechaDevolucionEsperada;//Dia en que se debe devolver el equipo
    private boolean disponible;//true = si el equipo esta en el inventario

    //Constructor
    public PrestamoEquipo(String codigoEquipo, String nombreEquipo) {
        super(codigoEquipo, nombreEquipo);//valida codigo y nombre del equipo
        this.usuarioAsignado = null;
        this.fechaPrestamo = null;
        this.fechaDevolucionEsperada = null;
        this.disponible = true;
    }

    //metodos de Acceso Getters
    public String getUsuarioAsignado() {
        return usuarioAsignado;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaDevolucionEsperada() {
        return fechaDevolucionEsperada;
    }

    //presta el equipo a un usuario hasta una fecha limite
    public void prestar(String usuario, LocalDate fechaLimite) {
        if (!disponible) {
            throw new IllegalStateException("El equipo ya está prestado a " + usuarioAsignado + ".");
        }
        String usuarioValido = validarTexto(usuario, "El usuario");
        LocalDate hoy = LocalDate.now();
        if (fechaLimite == null || fechaLimite.isBefore(hoy)) {
            throw new IllegalArgumentException("La fecha límite no puede ser anterior a hoy.");
        }
        this.usuarioAsignado = usuarioValido;
        this.fechaPrestamo = hoy;
        this.fechaDevolucionEsperada = fechaLimite;
        this.disponible = false;
    }

    //recibe el equipo de vuelta y devuelve cuanto hay que pagar
    // multa por dias de retraso mas el cargo si viene dañado
    public double registrarDevolucion(String estadoEquipo) {
        if (disponible) {
            throw new IllegalStateException("El equipo no está prestado; no hay nada que devolver.");
        }
        String estado = validarTexto(estadoEquipo, "El estado del equipo");

        int diasRetraso = (int) -diasRestantes();
        double total = calcularMulta(diasRetraso);
        if (estado.equalsIgnoreCase("Dañado")) {
            total += CARGO_POR_DANIO;
        }

        //El equipo vuelve al inventario
        this.usuarioAsignado = null;
        this.fechaPrestamo = null;
        this.fechaDevolucionEsperada = null;
        this.disponible = true;
        return total;
    }

    //  extiende el prestamo a una nueva fecha
    public void renovarPrestamo(LocalDate nuevaFecha) {
        if (disponible) {
            throw new IllegalStateException("El equipo no está prestado; no se puede renovar.");
        }
        if (nuevaFecha == null || !nuevaFecha.isAfter(fechaDevolucionEsperada)
                || nuevaFecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La nueva fecha debe ser posterior al "
                    + fechaDevolucionEsperada.format(FORMATO_FECHA) + " y no puede ser anterior a hoy.");
        }
        this.fechaDevolucionEsperada = nuevaFecha;
    }

    //indica si el equipo esta en el inventario para prestarse
    public boolean verificarDisponibilidad() {
        return disponible;
    }

    //dias que faltan para la fecha de devolucion
    public long diasRestantes() {
        if (disponible) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaDevolucionEsperada);
    }

    //calcula la multa sumando MULTA_POR_DIA por cada dia de retraso
    public double calcularMulta(int diasRetraso) {
        if (diasRetraso <= 0) {
            return 0;
        }
        return MULTA_POR_DIA + calcularMulta(diasRetraso - 1);
    }
}
