package cl.duoc.aquasur.modelo;
import java.time.LocalDate;
import java.util.Objects;
public final class Orden {
    private final String codigo;
    private final LocalDate fechaIngreso;
    private Cliente cliente;
    private Servicio servicio;
    private Modalidad modalidad;
    private Estado estado;
    public Orden(String codigo, Cliente cliente, Servicio servicio, Modalidad modalidad) {
        this(codigo, LocalDate.now(), cliente, servicio, modalidad, Estado.PENDIENTE);
    }
    public Orden(String codigo, LocalDate fechaIngreso, Cliente cliente, Servicio servicio, Modalidad modalidad, Estado estado) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("Código obligatorio");
        this.codigo = codigo.trim(); this.fechaIngreso = Objects.requireNonNull(fechaIngreso);
        this.cliente = Objects.requireNonNull(cliente); this.servicio = Objects.requireNonNull(servicio);
        this.modalidad = Objects.requireNonNull(modalidad); this.estado = Objects.requireNonNull(estado);
    }
    // Una orden entregada no puede modificarse y el tipo de servicio es inmutable.
    public void modificar(Cliente cliente, Servicio servicio, Modalidad modalidad) {
        verificarPendiente();
        Objects.requireNonNull(cliente); Objects.requireNonNull(servicio); Objects.requireNonNull(modalidad);
        if (this.servicio.getClass() != servicio.getClass()) throw new IllegalArgumentException("El tipo de servicio no se puede cambiar");
        this.cliente=cliente; this.servicio=servicio; this.modalidad=modalidad;
    }
    // El cambio de estado es irreversible a través del modelo.
    public void entregar(){verificarPendiente(); estado=Estado.ENTREGADA;}
    public void verificarPendiente(){if(estado != Estado.PENDIENTE) throw new IllegalStateException("Una orden entregada solo se puede consultar");}
    public String getCodigo(){return codigo;} public LocalDate getFechaIngreso(){return fechaIngreso;}
    public Cliente getCliente(){return cliente;} public Servicio getServicio(){return servicio;}
    public Modalidad getModalidad(){return modalidad;} public Estado getEstado(){return estado;}
}
