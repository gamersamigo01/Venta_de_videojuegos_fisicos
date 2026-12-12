package com.luciano.venta_videojuegos.model;

public class nintendo_Switch extends Videojuego {
    private static final String TIPO ="Nintendo Switch 2";
    private static final double COSTO_BASE = 40000;
    private static final double recargo_portatil = 0.30;

    private String formatoFisico;
    private boolean soportePortatil;

    public nintendo_Switch(int id, String nombre, int peso_gb, String idioma, String formatoFisico, boolean soportePortatil){
        super(id,nombre,peso_gb,idioma);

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
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calculoPrecio(){
        double costo = COSTO_BASE;
        if(soportePortatil){
            costo += COSTO_BASE * recargo_portatil;
        }
        return costo;
    }
}
