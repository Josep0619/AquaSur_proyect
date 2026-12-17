package cl.duoc.aquasur.modelo;
import java.math.BigDecimal;
import java.util.Objects;
public final class LavadoPeso extends Servicio {
    private final BigDecimal kilos;
    public LavadoPeso(BigDecimal kilos) {
        Objects.requireNonNull(kilos, "El peso es obligatorio");
        if (kilos.compareTo(BigDecimal.ONE) < 0) throw new IllegalArgumentException("El peso mínimo es 1 kg");
        this.kilos = kilos;
    }
    public BigDecimal getKilos() { return kilos; }
    @Override public BigDecimal calcularBase() { return kilos.multiply(new BigDecimal("3500")); }
}
