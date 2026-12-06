package com.uthh.edd.unidad1.tda;

/**
 * Autor: Cesar Jose Hernandez Caro
 * Grupo: 4C
 * Matricula: 20251035
 * Descripción: Clase base que representa un equipo físico del inventario
 * (laptop, proyector, cámara, etc.).
 */
public class Equipo {
    //Atributos encapsulados con private
    private String codigoEquipo;//Codigo del inventario
    private String nombreEquipo;//Nombre del equipo

    //Constructor con validación
    public Equipo(String codigoEquipo, String nombreEquipo) {
        this.codigoEquipo = validarTexto(codigoEquipo, "El código del equipo");
        this.nombreEquipo = validarTexto(nombreEquipo, "El nombre del equipo");
    }
    
    //Metodos de Acceso Getters y Setters
    public String getCodigoEquipo() {
        return codigoEquipo;
    }

    public void setCodigoEquipo(String codigoEquipo) {
        this.codigoEquipo = validarTexto(codigoEquipo, "El código del equipo");
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public void setNombreEquipo(String nombreEquipo) {
        this.nombreEquipo = validarTexto(nombreEquipo, "El nombre del equipo");
    }

    //Revisa que un texto no esté vacío y le quita los espacios de los extremos
    protected static String validarTexto(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío.");
        }
        return texto.trim();
    }

    //Representación del equipo
    @Override
    public String toString() {
        return codigoEquipo + " - " + nombreEquipo;
    }
}
