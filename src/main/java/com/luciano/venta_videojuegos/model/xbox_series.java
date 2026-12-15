package com.luciano.venta_videojuegos.model;

public class xbox_series extends Videojuego{
    private static final String TIPO = "Xbox Series";
    private static final double COSTO_BASE = 30000;
    private static final double RECARGO_WINDOWS = 0.10;

    private boolean compatibilidadWindows;
    private String resolucion;

    public xbox_series(int id, String nombre, int peso_gb, String idioma, boolean compatibilidadWindows, String resolucion){
        super(id,nombre,peso_gb,idioma);
        setCompatibilidadWindows(compatibilidadWindows);
        setResolucion(resolucion);
    }

    public boolean isCompatibilidadWindows() {
        return compatibilidadWindows;
    }

    public void setCompatibilidadWindows(boolean compatibilidadWindows) {
        this.compatibilidadWindows = compatibilidadWindows;
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        if(resolucion == null || resolucion.trim().isEmpty()){
            throw new IllegalArgumentException("La resolucion del juego no puede estar vacia.");
        }
        this.resolucion = resolucion;
    }

    @Override
    public String getPrefijoPlataforma(){
        return "XBX";
    }

    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularPrecio(){
        double costo = COSTO_BASE;
        if(compatibilidadWindows){
            costo += COSTO_BASE * RECARGO_WINDOWS;
        }
        return costo;
    }
}
