package com.example.test1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "habitaciones")
public class Habitacion {

    public static final String DISPONIBLE = "Disponible";
    public static final String RENTADA = "Rentada";
    public static final String REPARACION = "Reparacion";
    public static final String DESACTIVADA = "Desactivada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHabitacion;
    private String numero;
    private String tipo;
    private double precioNoche;
    private String estado;
    private Integer idClienteActual;


    public boolean estaDisponible() {
        return DISPONIBLE.equalsIgnoreCase(estado);
    }

    public boolean esDelTipo(String otroTipo) {
        return tipo != null && tipo.equalsIgnoreCase(otroTipo);
    }

    public void ocupar(Integer idCliente) {
        this.estado = RENTADA;
        this.idClienteActual = idCliente;
    }

    public void liberar() {
        this.estado = DISPONIBLE;
        this.idClienteActual = null;
    }

    public void cambiarEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
        if (!RENTADA.equalsIgnoreCase(nuevoEstado)) {
            this.idClienteActual = null;
        }
    }
}
