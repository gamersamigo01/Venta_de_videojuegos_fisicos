package com.luciano.venta_videojuegos.model;

public class Cliente {
    private int idCliente;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente(int idCliente, String nombre, String telefono, String correo) {
        this.idCliente = idCliente;
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("El correo del cliente no tiene un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + telefono + ")";
    }
}
