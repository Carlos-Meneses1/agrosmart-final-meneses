package ec.edu.espe.agrosmart.exception;

public class ProductoNoEncontradoException extends RuntimeException {

    private final Long id;

    public ProductoNoEncontradoException(Long id) {
        super("No existe un producto con id " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
