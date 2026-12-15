package com.luciano.venta_videojuegos.model;

public enum EstadoVideojuego {
    DISPONIBLE("Disponible"),
    RESERVADO("Reservado"),
    VENDIDO("Vendido"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoVideojuego(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esUltimoEstado() {
        return this == ENTREGADO;
    }

    public EstadoVideojuego siguiente() {
        return switch (this) {
            case DISPONIBLE -> RESERVADO;
            case RESERVADO -> VENDIDO;
            case VENDIDO -> ENTREGADO;
            case ENTREGADO -> throw new IllegalStateException(
                    "El videojuego ya está en estado Entregado y no puede avanzar ni modificarse (R1).");
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
