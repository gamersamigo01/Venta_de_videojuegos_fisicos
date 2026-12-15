package com.luciano.venta_videojuegos.model;

public abstract class Videojuego implements ICalculable{

    private int id;
    private String nombre;
    private int peso_gb;
    private String idioma;

    private String codigo;
    private EstadoVideojuego estado = EstadoVideojuego.DISPONIBLE;
    private Cliente cliente;

    public Videojuego(int id, String nombre, int peso_gb, String idioma){
        setId(id);
        setNombre(nombre);
        setPeso_gb(peso_gb);
        setIdioma(idioma);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if(id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del videojuego no puede estar vacio.");
        }
        this.nombre = nombre;
    }

    public int getPeso_gb() {
        return peso_gb;
    }

    public void setPeso_gb(int peso_gb) {
        if(peso_gb <= 0 || peso_gb > 100){
            throw new IllegalArgumentException("El peso del juego no puede ser 0 ni menor a este y tampoco puede superar los 100 GB.");
        }
        this.peso_gb = peso_gb;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        if(idioma == null || idioma.trim().isEmpty()) {
            throw new IllegalArgumentException("El idioma seleccionado no puede estar vacio.");
        }
        this.idioma = idioma;
    }

    public String getCodigo() {
        return codigo;
    }

    public void asignarCodigoInicial(String codigo) {
        if (this.codigo != null && !this.codigo.isBlank()) {
            throw new IllegalStateException("El código único no puede modificarse después de registrar el videojuego (C5).");
        }
        if (codigo == null || !codigo.matches("^VG-(SW2|XBX|PS5)-\\d{4}$")) {
            throw new IllegalArgumentException("Formato de código inválido. Debe ser VG-XXX-0000.");
        }
        this.codigo = codigo;
    }

    // Gestión de estado y protección R1 (C6 y R1)
    public EstadoVideojuego getEstado() {
        return estado;
    }

    public void inicializarEstadoDesdeBD(EstadoVideojuego estado) {
        this.estado = (estado != null) ? estado : EstadoVideojuego.DISPONIBLE;
    }

    public void avanzarEstado() {
        this.estado = this.estado.siguiente();
    }

    public boolean esEditableOEliminable() {
        return !this.estado.esUltimoEstado();
    }

    // Relación con Cliente (C4)
    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (!esEditableOEliminable()) {
            throw new IllegalStateException("No se puede editar un videojuego en estado Entregado (R1).");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();
    public abstract String getPrefijoPlataforma();

    @Override
    public abstract double calcularPrecio();

}
