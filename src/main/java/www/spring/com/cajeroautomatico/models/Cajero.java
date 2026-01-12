package www.spring.com.cajeroautomatico.models;

import jakarta.persistence.*;

@Entity
@Table(name = "CAJERO")
public class Cajero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;

    private Integer cantidad;

    private Double denominacion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Double getDenominacion() {
        return denominacion;
    }

    public void setDenominacion(Double denominacion) {
        this.denominacion = denominacion;
    }
}
