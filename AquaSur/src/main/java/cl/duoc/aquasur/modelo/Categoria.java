package cl.duoc.aquasur.modelo;
import java.math.BigDecimal;
public enum Categoria {
    CAMISA(2500), PANTALON(3000), CHAQUETA(5000), ABRIGO(7000);
    private final BigDecimal tarifa;
    Categoria(int tarifa) { this.tarifa = BigDecimal.valueOf(tarifa); }
    public BigDecimal getTarifa() { return tarifa; }
}
