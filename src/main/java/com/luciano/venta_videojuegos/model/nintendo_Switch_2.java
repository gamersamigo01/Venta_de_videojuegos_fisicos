package com.luciano.venta_videojuegos.model;

public class nintendo_Switch_2 extends Videojuego implements Mejora_version {
    private static final String TIPO ="Switch 2";
    private static final double COSTO_BASE = 40000;
    private static final double recargo_portatil = 0.30;

    private String formatoFisico;
    private boolean soportePortatil;
    private boolean mejora;

    public nintendo_Switch_2(int id, String nombre, int peso_gb, String idioma, String formatoFisico, boolean soportePortatil){
        super(id,nombre,peso_gb,idioma);
        setFormatoFisico(formatoFisico);
        setSoportePortatil(soportePortatil);
        this.mejora = false;
    }

    public String getFormatoFisico() {
        return formatoFisico;
    }

    public void setFormatoFisico(String formatoFisico) {
        if(formatoFisico == null || formatoFisico.trim().isEmpty()) {
            throw new IllegalArgumentException("El formato no puede estar vacio.");
        }
        this.formatoFisico = formatoFisico;
    }

    public boolean isSoportePortatil() {
        return soportePortatil;
    }

    public void setSoportePortatil(boolean soportePortatil) {
        this.soportePortatil = soportePortatil;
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
        return "SW2";
    }

    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularPrecio(){
        double costo = COSTO_BASE;
        if(soportePortatil){
            costo += COSTO_BASE * recargo_portatil;
        }
        return costo;
    }
}
