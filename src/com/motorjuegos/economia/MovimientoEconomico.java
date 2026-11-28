
package com.motorjuegos.economia;

import java.time.LocalDateTime;

public class MovimientoEconomico {

    private long id;
    private long jugadorId;
    private String tipo;
    private String concepto;
    private long cantidad;
    private long saldoAnterior;
    private long saldoPosterior;
    private String referencia;
    private LocalDateTime fecha;

    public MovimientoEconomico(
            long id,
            long jugadorId,
            String tipo,
            String concepto,
            long cantidad,
            long saldoAnterior,
            long saldoPosterior,
            String referencia,
            LocalDateTime fecha
    ) {
        this.id = id;
        this.jugadorId = jugadorId;
        this.tipo = tipo;
        this.concepto = concepto;
        this.cantidad = cantidad;
        this.saldoAnterior = saldoAnterior;
        this.saldoPosterior = saldoPosterior;
        this.referencia = referencia;
        this.fecha = fecha;
    }

    public long getId() {
        return id;
    }

    public long getJugadorId() {
        return jugadorId;
    }

    public String getTipo() {
        return tipo;
    }

    public String getConcepto() {
        return concepto;
    }

    public long getCantidad() {
        return cantidad;
    }

    public long getSaldoAnterior() {
        return saldoAnterior;
    }

    public long getSaldoPosterior() {
        return saldoPosterior;
    }

    public String getReferencia() {
        return referencia;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
