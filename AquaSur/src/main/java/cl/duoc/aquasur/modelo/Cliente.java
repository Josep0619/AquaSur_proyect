package cl.duoc.aquasur.modelo;
import java.util.Locale;
import java.util.Objects;
public final class Cliente {
    private final String rut;
    private String nombres, apellidos, telefono, correo;
    public Cliente(String rut, String nombres, String apellidos, String telefono, String correo) {
        String normalizado = Objects.requireNonNull(rut, "El RUT es obligatorio").toUpperCase(Locale.ROOT);
        // Solo validamos el formato: el encargo no exige calcular el dígito verificador.
        if (!normalizado.matches("[0-9]{7,8}-[0-9K]")) throw new IllegalArgumentException("Formato de RUT inválido");
        this.rut = normalizado;
        actualizar(nombres, apellidos, telefono, correo);
    }
    public void actualizar(String nombres, String apellidos, String telefono, String correo) {
        String n = obligatorio(nombres, "Nombres");
        String a = obligatorio(apellidos, "Apellidos");
        String t = obligatorio(telefono, "Teléfono");
        String c = obligatorio(correo, "Correo");
        if (!c.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("Correo inválido");
        this.nombres=n; this.apellidos=a; this.telefono=t; this.correo=c;
    }
    private static String obligatorio(String texto, String campo) {
        if (texto == null || texto.isBlank()) throw new IllegalArgumentException(campo + " es obligatorio");
        return texto.trim();
    }
    public String getRut(){return rut;} public String getNombres(){return nombres;}
    public String getApellidos(){return apellidos;} public String getTelefono(){return telefono;}
    public String getCorreo(){return correo;}
    @Override public String toString(){return nombres + " " + apellidos + " (" + rut + ")";}
}
