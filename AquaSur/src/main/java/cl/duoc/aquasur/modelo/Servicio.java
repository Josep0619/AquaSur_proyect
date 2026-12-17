package cl.duoc.aquasur.modelo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
// Clase común: cada subtipo determina su base y hereda el cálculo del cobro.
public abstract class Servicio implements Calculable {
    public BigDecimal descuento() {
        // La llamada ejecuta la versión del subtipo concreto (polimorfismo).
        BigDecimal base = calcularBase();
        return base.compareTo(new BigDecimal("30000")) >= 0 ? base.multiply(new BigDecimal("0.10")) : BigDecimal.ZERO;
    }
    public BigDecimal recargo(Modalidad modalidad) {
        Objects.requireNonNull(modalidad, "La modalidad es obligatoria");
        return modalidad == Modalidad.EXPRES ? calcularBase().subtract(descuento()).multiply(new BigDecimal("0.20")) : BigDecimal.ZERO;
    }
    public BigDecimal total(Modalidad modalidad) {
        // Se descuenta primero, se añade el recargo y se redondea al peso entero.
        return calcularBase().subtract(descuento()).add(recargo(modalidad)).setScale(0, RoundingMode.HALF_UP);
    }
}
