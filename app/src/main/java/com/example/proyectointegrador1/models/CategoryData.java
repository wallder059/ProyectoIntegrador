package com.example.proyectointegrador1.models;

import java.math.BigDecimal;

/**
 * Clase que coincide con CategoryData del backend C#
 * Contiene información específica según la categoría de la máquina
 */
public class CategoryData {
    private Double hectareas;
    private Double toneladas;
    private Double kilometros;
    private BigDecimal tarifaBase;
    private BigDecimal tarifaOperador;
    private Boolean withOperator;

    public CategoryData() {
        this.withOperator = false;
    }

    public Double getHectareas() {
        return hectareas;
    }

    public void setHectareas(Double hectareas) {
        this.hectareas = hectareas;
    }

    public Double getToneladas() {
        return toneladas;
    }

    public void setToneladas(Double toneladas) {
        this.toneladas = toneladas;
    }

    public Double getKilometros() {
        return kilometros;
    }

    public void setKilometros(Double kilometros) {
        this.kilometros = kilometros;
    }

    public BigDecimal getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(BigDecimal tarifaBase) {
        this.tarifaBase = tarifaBase;
    }

    public BigDecimal getTarifaOperador() {
        return tarifaOperador;
    }

    public void setTarifaOperador(BigDecimal tarifaOperador) {
        this.tarifaOperador = tarifaOperador;
    }

    public Boolean getWithOperator() {
        return withOperator != null ? withOperator : false;
    }

    public void setWithOperator(Boolean withOperator) {
        this.withOperator = withOperator != null ? withOperator : false;
    }
}
