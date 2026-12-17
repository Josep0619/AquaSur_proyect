package cl.duoc.aquasur.controller;
import cl.duoc.aquasur.dao.*;
import cl.duoc.aquasur.repository.*;
import cl.duoc.aquasur.modelo.*;
import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;

public class PrincipalController {
    @FXML private TextField rut,nombres,apellidos,telefono,correo,busqueda;
    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente,String> colRut,colNombres,colApellidos,colTelefono,colCorreo;
    private final ClienteRepository clientes = new ClienteRepository(new ClienteMySqlDAO());
    // JavaFX llama initialize después de cargar la vista e inyectar los controles @FXML.
    @FXML private void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut")); colNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos")); colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono")); colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        tabla.getSelectionModel().selectedItemProperty().addListener((o,a,c)-> { if(c!=null){rut.setText(c.getRut()); nombres.setText(c.getNombres()); apellidos.setText(c.getApellidos()); telefono.setText(c.getTelefono()); correo.setText(c.getCorreo()); rut.setDisable(true);} });
        busqueda.textProperty().addListener((o,a,b)->cargar()); cargar();
    }
    @FXML private void cargar() {
        try { String q=busqueda.getText().toLowerCase().trim(); tabla.setItems(FXCollections.observableArrayList(clientes.listar().stream().filter(c -> (c.getRut()+" "+c.getNombres()+" "+c.getApellidos()).toLowerCase().contains(q)).toList())); }
        catch (SQLException e) { alerta("Error al consultar clientes: "+e.getMessage()); }
    }
    @FXML private void guardar() {
        try { Cliente c=new Cliente(rut.getText(),nombres.getText(),apellidos.getText(),telefono.getText(),correo.getText());
            if(rut.isDisable()) clientes.actualizar(c); else clientes.guardar(c); limpiar(); cargar();
        } catch (IllegalArgumentException | SQLException e) { alerta("No se pudo guardar: "+e.getMessage()); }
    }
    @FXML private void eliminar() {
        Cliente c=tabla.getSelectionModel().getSelectedItem(); if(c==null){alerta("Selecciona un cliente."); return;}
        Alert a=new Alert(Alert.AlertType.CONFIRMATION,"¿Eliminar a "+c+"?",ButtonType.YES,ButtonType.NO);
        if(a.showAndWait().orElse(ButtonType.NO)!=ButtonType.YES)return;
        try {clientes.eliminar(c.getRut()); limpiar(); cargar();} catch(SQLException e){alerta("No se pudo eliminar. El cliente podría tener órdenes asociadas.\n"+e.getMessage());}
    }
    @FXML private void limpiar(){ tabla.getSelectionModel().clearSelection(); rut.setDisable(false); rut.clear(); nombres.clear(); apellidos.clear(); telefono.clear(); correo.clear(); }
    // FXMLLoader vincula la vista secundaria con su controlador y Stage crea la ventana.
    @FXML private void abrirOrdenes() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/cl/duoc/aquasur/vista/ordenes.fxml"));
            javafx.stage.Stage ventana = new javafx.stage.Stage();
            ventana.setTitle("AquaSur - Órdenes");
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setScene(new javafx.scene.Scene(loader.load(), 900, 550));
            ventana.show();
        } catch (java.io.IOException e) { alerta("No se pudo abrir órdenes: " + e.getMessage()); }
    }
    private void alerta(String texto){new Alert(Alert.AlertType.ERROR,texto,ButtonType.OK).showAndWait();}
}
