package cl.duoc.aquasur.util;

import cl.duoc.aquasur.modelo.Cliente;
import cl.duoc.aquasur.modelo.Orden;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Json {

    private final Gson gson;

    public Json() {
        // setPrettyPrinting() formatea el JSON con saltos de línea para que sea legible
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    // --- MÉTODOS PARA CLIENTES ---

    public void guardarClientes(List<Cliente> clientes, String rutaArchivo) throws IOException {
        try (Writer writer = new FileWriter(rutaArchivo)) {
                gson.toJson(clientes, writer);
        }
    }

    public List<Cliente> leerClientes(String rutaArchivo) throws IOException {
        try (Reader reader = new FileReader(rutaArchivo)) {
            Type listType = new TypeToken<ArrayList<Cliente>>() {}.getType();
            List<Cliente> clientes = gson.fromJson(reader, listType);
            return clientes != null ? clientes : new ArrayList<>();
        }
    }

    // --- MÉTODOS PARA ÓRDENES ---

    public void guardarOrdenes(List<Orden> ordenes, String rutaArchivo) throws IOException {
        try (Writer writer = new FileWriter(rutaArchivo)) {
            gson.toJson(ordenes, writer);
        }
    }

    public List<Orden> leerOrdenes(String rutaArchivo) throws IOException {
        try (Reader reader = new FileReader(rutaArchivo)) {
            Type listType = new TypeToken<ArrayList<Orden>>() {}.getType();
            List<Orden> ordenes = gson.fromJson(reader, listType);
            return ordenes != null ? ordenes : new ArrayList<>();
        }
    }
}
