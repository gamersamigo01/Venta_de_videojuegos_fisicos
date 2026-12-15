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

    public abstract String getTipo();

    public abstract double getCalculoPrecio();
}
