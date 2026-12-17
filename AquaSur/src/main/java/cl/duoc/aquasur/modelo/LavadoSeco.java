package cl.duoc.aquasur.modelo;
import java.math.BigDecimal;
import java.util.Objects;
public final class LavadoSeco extends Servicio {
    private final Categoria categoria;
    private final int cantidad;
    public LavadoSeco(Categoria categoria, int cantidad) {
        this.categoria = Objects.requireNonNull(categoria, "La categoría es obligatoria");
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
        this.cantidad = cantidad;
    }
    public Categoria getCategoria() { return categoria; }
    public int getCantidad() { return cantidad; }
    @Override public BigDecimal calcularBase() { return categoria.getTarifa().multiply(BigDecimal.valueOf(cantidad)); }
}
