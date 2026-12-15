package com.luciano.venta_videojuegos.model;

public class playStation_5 extends Videojuego implements Mejora_version{
    private static final String TIPO = "PlayStation 5";
    private static final double COSTO_BASE = 50000;
    private static final double RECARGA_AUDIO3D = 0.2;

    private boolean compatibleControl;
    private boolean tieneAudio3D;
    private boolean mejora;

    public playStation_5(int id, String nombre, int peso_gb, String idioma, boolean compatibleControl, boolean tieneAudio3D){
        super(id,nombre,peso_gb,idioma);
        setCompatibleControl(compatibleControl);
        setTieneAudio3D(tieneAudio3D);
        this.mejora = false;
    }

    public boolean isCompatibleControl() {
        return compatibleControl;
    }

    public void setCompatibleControl(boolean compatibleControl) {
        this.compatibleControl = compatibleControl;
    }

    public boolean isTieneAudio3D() {
        return tieneAudio3D;
    }

    public void setTieneAudio3D(boolean tieneAudio3D) {
        this.tieneAudio3D = tieneAudio3D;
    }

    @Override
    public boolean isMejorable(){
        return mejora;
    }

    @Override
    public void setMejorable(boolean mejora){
        this.mejora = mejora;
    }

    @Override
    public String getPrefijoPlataforma(){
        return "PS5";
    }

    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularPrecio(){
        double costo = COSTO_BASE;
        if(tieneAudio3D){
            costo += COSTO_BASE * RECARGA_AUDIO3D;
        }
        return costo;
    }
}
