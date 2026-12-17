package cl.duoc.aquasur.controller;
import cl.duoc.aquasur.dao.*;
import cl.duoc.aquasur.modelo.*;
import cl.duoc.aquasur.repository.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.sql.SQLException;

public class FormularioOrdenController {
 @FXML private TextField codigo,peso,cantidad;
 @FXML private ComboBox<Cliente> cliente;
 @FXML private ComboBox<String> tipo;
 @FXML private ComboBox<Modalidad> modalidad;
 @FXML private ComboBox<Categoria> categoria;
 @FXML private HBox pesoBox,secoBox;
 @FXML private Label detalle;
 private Orden original;
 private boolean guardado;
 private final OrdenRepository ordenes=new OrdenRepository(new OrdenMySqlDAO());
 @FXML private void initialize() {
  try {cliente.setItems(FXCollections.observableArrayList(new ClienteRepository(new ClienteMySqlDAO()).listar()));}
  catch(SQLException e){error("No se pudieron cargar los clientes: "+e.getMessage());}
  tipo.setItems(FXCollections.observableArrayList("PESO","SECO"));
  modalidad.setItems(FXCollections.observableArrayList(Modalidad.values())); modalidad.setValue(Modalidad.NORMAL);
  categoria.setItems(FXCollections.observableArrayList(Categoria.values()));
  tipo.valueProperty().addListener((o,a,b)->actualizar()); modalidad.valueProperty().addListener((o,a,b)->actualizar());
  categoria.valueProperty().addListener((o,a,b)->actualizar()); peso.textProperty().addListener((o,a,b)->actualizar()); cantidad.textProperty().addListener((o,a,b)->actualizar());
  tipo.setValue("PESO"); actualizar();
 }
 public void editar(Orden o) {
  original=o; codigo.setText(o.getCodigo()); codigo.setDisable(true);
  cliente.getItems().stream().filter(c->c.getRut().equals(o.getCliente().getRut())).findFirst().ifPresent(cliente::setValue);
  modalidad.setValue(o.getModalidad());
  if(o.getServicio() instanceof LavadoPeso p){tipo.setValue("PESO");peso.setText(p.getKilos().toPlainString());}
  else if(o.getServicio() instanceof LavadoSeco s){tipo.setValue("SECO");categoria.setValue(s.getCategoria());cantidad.setText(Integer.toString(s.getCantidad()));}
  tipo.setDisable(true); actualizar();
 }
 // Construye el subtipo correspondiente a lo elegido en el formulario.
 private Servicio servicio() {
  if("PESO".equals(tipo.getValue())) return new LavadoPeso(new BigDecimal(peso.getText().replace(',','.')));
  if(categoria.getValue()==null) throw new IllegalArgumentException("Selecciona una categoría");
  return new LavadoSeco(categoria.getValue(),Integer.parseInt(cantidad.getText()));
 }
 // Oculta los campos que no corresponden y muestra una vista previa del cobro.
 private void actualizar() {
  boolean esPeso="PESO".equals(tipo.getValue()); pesoBox.setVisible(esPeso); pesoBox.setManaged(esPeso); secoBox.setVisible(!esPeso); secoBox.setManaged(!esPeso);
  try {Servicio s=servicio(); Modalidad m=modalidad.getValue(); detalle.setText("Base: $"+s.calcularBase()+" · Descuento: $"+s.descuento()+" · Recargo: $"+s.recargo(m)+" · Total: $"+s.total(m));}
  catch(RuntimeException e){detalle.setText("Completa los datos para calcular el valor");}
 }
 @FXML private void guardar() {
  try {
   if(cliente.getValue()==null)throw new IllegalArgumentException("Selecciona un cliente");
   Servicio s=servicio();
   if(original==null) ordenes.guardar(new Orden(codigo.getText(),cliente.getValue(),s,modalidad.getValue()));
   else {original.modificar(cliente.getValue(),s,modalidad.getValue()); ordenes.modificar(original);}
   guardado=true; cancelar();
  } catch(SQLException | IllegalArgumentException | IllegalStateException e){error("No se pudo guardar: "+e.getMessage());}
 }
 @FXML private void cancelar(){((Stage)codigo.getScene().getWindow()).close();}
 public boolean isGuardado(){return guardado;}
 private void error(String s){new Alert(Alert.AlertType.ERROR,s,ButtonType.OK).showAndWait();}
}
