package ec.edu.espe.agrosmart.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Producto {

    private final Long id;
    private final String nombre;
    private final String categoria;
    private final BigDecimal precioUsd;
    private final List<String> correosNotificacion;

    public Producto(Long id,
                    String nombre,
                    String categoria,
                    BigDecimal precioUsd,
                    List<String> correosNotificacion) {
        this.id = id;
        this.nombre = Objects.requireNonNull(nombre, "El nombre es obligatorio");
        this.categoria = Objects.requireNonNull(categoria, "La categoría es obligatoria");
        this.precioUsd = Objects.requireNonNull(precioUsd, "El precio es obligatorio");

        // Copia defensiva de entrada: la lista recibida nunca queda compartida con el estado interno.
        this.correosNotificacion = new ArrayList<>(
                Objects.requireNonNull(correosNotificacion, "La lista de correos es obligatoria"));
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getPrecioUsd() {
        return precioUsd;
    }

    public List<String> getCorreosNotificacion() {
        // Copia defensiva de salida: se entrega una copia y además se impide modificarla.
        return Collections.unmodifiableList(new ArrayList<>(correosNotificacion));
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Producto producto)) {
            return false;
        }
        return Objects.equals(id, producto.id)
                && nombre.equals(producto.nombre)
                && categoria.equals(producto.categoria)
                && precioUsd.equals(producto.precioUsd)
                && correosNotificacion.equals(producto.correosNotificacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, categoria, precioUsd, correosNotificacion);
    }

    @Override
    public String toString() {
        return "Producto{id=%s, nombre='%s', categoria='%s', precioUsd=%s, correosNotificacion=%s}"
                .formatted(id, nombre, categoria, precioUsd, correosNotificacion);
    }
}
