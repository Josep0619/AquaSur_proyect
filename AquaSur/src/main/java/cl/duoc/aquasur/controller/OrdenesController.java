package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.dao.OrdenMySqlDAO;
import cl.duoc.aquasur.modelo.Orden;
import cl.duoc.aquasur.repository.OrdenRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class OrdenesController {
    @FXML private TextField buscar;
    @FXML private ComboBox<String> estado;
    @FXML private TableView<Orden> tablaOrdenes;
    @FXML private TableColumn<Orden,String> codigo,cliente,fecha,servicio,modalidad,estadoCol,valor;
    @FXML private Label resumen;
    private final OrdenRepository ordenes = new OrdenRepository(new OrdenMySqlDAO());
    @FXML private void initialize() {
        codigo.setCellValueFactory(c -> texto(c.getValue().getCodigo()));
        cliente.setCellValueFactory(c -> texto(c.getValue().getCliente().toString()));
        fecha.setCellValueFactory(c -> texto(c.getValue().getFechaIngreso().toString()));
        servicio.setCellValueFactory(c -> texto(c.getValue().getServicio().getClass().getSimpleName()));
        modalidad.setCellValueFactory(c -> texto(c.getValue().getModalidad().name()));
        estadoCol.setCellValueFactory(c -> texto(c.getValue().getEstado().name()));
        valor.setCellValueFactory(c -> texto("$" + c.getValue().getServicio().total(c.getValue().getModalidad())));
        estado.setItems(FXCollections.observableArrayList("TODOS", "PENDIENTE", "ENTREGADA"));
        estado.setValue("TODOS");
        buscar.textProperty().addListener((o,a,b)-> cargar());
        estado.valueProperty().addListener((o,a,b)-> cargar());
        cargar();
    }
    @FXML private void nueva() { abrirFormulario(null); }
    @FXML private void modificar() { Orden o=seleccion(); if(o!=null) { try {o.verificarPendiente(); abrirFormulario(o);} catch(IllegalStateException e){error(e.getMessage());} } }
    // showAndWait abre una ventana modal y devuelve el control al cerrarla.
    private void abrirFormulario(Orden orden) {
        try {
            javafx.fxml.FXMLLoader loader=new javafx.fxml.FXMLLoader(getClass().getResource("/cl/duoc/aquasur/vista/formulario-orden.fxml"));
            javafx.scene.Parent raiz=loader.load(); FormularioOrdenController controlador=loader.getController();
            if(orden!=null) controlador.editar(orden);
            javafx.stage.Stage ventana=new javafx.stage.Stage(); ventana.initOwner(tablaOrdenes.getScene().getWindow()); ventana.initModality(javafx.stage.Modality.WINDOW_MODAL);
            ventana.setTitle(orden==null ? "Nueva orden" : "Modificar orden"); ventana.setScene(new javafx.scene.Scene(raiz)); ventana.showAndWait(); if(controlador.isGuardado()) cargar();
        } catch(java.io.IOException e){error("No se pudo abrir el formulario: "+e.getMessage());}
    }
    @FXML private void eliminar() { Orden o=seleccion(); if(o!=null && confirmar("¿Eliminar la orden "+o.getCodigo()+"?")) {try{o.verificarPendiente();ordenes.eliminar(o.getCodigo());cargar();}catch(SQLException | IllegalStateException e){error(e.getMessage());}} }
    @FXML private void entregar() { Orden o=seleccion(); if(o!=null && confirmar("¿Marcar como entregada? Esta acción es irreversible.")) {try{o.verificarPendiente();ordenes.entregar(o.getCodigo());cargar();}catch(SQLException | IllegalStateException e){error(e.getMessage());}} }
    @FXML private void verDetalle() { Orden o=seleccion(); if(o==null)return; var s=o.getServicio(); String datos=s instanceof cl.duoc.aquasur.modelo.LavadoPeso p ? p.getKilos()+" kg" : ((cl.duoc.aquasur.modelo.LavadoSeco)s).getCantidad()+" × "+((cl.duoc.aquasur.modelo.LavadoSeco)s).getCategoria(); new Alert(Alert.AlertType.INFORMATION,"Servicio: "+datos+"\nBase: $"+s.calcularBase()+"\nDescuento: $"+s.descuento()+"\nRecargo: $"+s.recargo(o.getModalidad())+"\nTotal: $"+s.total(o.getModalidad())).showAndWait(); }
    private Orden seleccion(){Orden o=tablaOrdenes.getSelectionModel().getSelectedItem();if(o==null)error("Selecciona una orden");return o;}
    private boolean confirmar(String texto){return new Alert(Alert.AlertType.CONFIRMATION,texto,ButtonType.YES,ButtonType.NO).showAndWait().orElse(ButtonType.NO)==ButtonType.YES;}
    private void error(String s){new Alert(Alert.AlertType.ERROR,s,ButtonType.OK).showAndWait();}
    private ReadOnlyStringWrapper texto(String s) { return new ReadOnlyStringWrapper(s); }
    @FXML private void cargar() {
        try {
            String q=buscar.getText().toLowerCase(Locale.ROOT).trim();
            // Se aplican juntos la búsqueda y el estado; el resumen usa esas mismas filas.
            List<Orden> visibles=ordenes.listar().stream().filter(o -> (o.getCodigo()+" "+o.getCliente().getNombres()+" "+o.getCliente().getApellidos()).toLowerCase(Locale.ROOT).contains(q)).filter(o -> estado.getValue().equals("TODOS") || o.getEstado().name().equals(estado.getValue())).toList();
            tablaOrdenes.setItems(FXCollections.observableArrayList(visibles));
            java.math.BigDecimal suma=visibles.stream().map(o -> o.getServicio().total(o.getModalidad())).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            resumen.setText(visibles.size()+" órdenes visualizadas · Total: $"+suma);
        } catch (SQLException | RuntimeException e) { new Alert(Alert.AlertType.ERROR,"No se pudieron cargar las órdenes: "+e.getMessage()).showAndWait(); }
    }
}
