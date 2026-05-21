package com.mercashop.util;

public class Validaciones {

    public static void validarCadenaNoVacia(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede estar vacío.");
        }
    }

    public static void validarNumeroPositivo(double valor, String nombreCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser mayor a cero.");
        }
    }

    public static void validarEnteroPositivo(int valor, String nombreCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser mayor a cero.");
        }
    }
}
