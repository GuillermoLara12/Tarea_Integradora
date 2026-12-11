package bot;

import java.nio.file.NoSuchFileException;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();
        if (texto.startsWith("/")) {
            texto = texto.substring(1);
        }
        String[] partes = texto.split("\\s+", 2);
        String comando = partes[0].toLowerCase();
        String resto = partes.length > 1 ? partes[1].trim() : "";

        try {
            switch (comando) {
                case "hola":
                case "menu":
                case "start":
                    return menu();
                case "listar":
                    return listar();
                case "buscar":
                    return buscar(resto);
                case "categorias":
                    return categorias();
                case "agregar":
                    return agregar(resto);
                default:
                    return "No entendi. Escribe menu para ver lo que puedo hacer.";
            }
        } catch (NoSuchFileException e) {
            return "Falta el archivo credenciales.txt, no puedo agregar productos.";
        } catch (Exception e) {
            System.err.println("Error: " + e);
            return "No pude conectar con la API. Revisa que este en linea e intentalo de nuevo.";
        }
    }

    private String menu() {
        return "Hola, soy el bot de la tienda. Comandos:\n"
                + "- listar: ver los productos\n"
                + "- buscar 1: ver un producto por su id\n"
                + "- categorias: ver las categorias con sus productos\n"
                + "- agregar Nombre, precio, idCategoria\n"
                + "  Ejemplo: agregar Mouse, 250.50, 1";
    }

    private String listar() throws Exception {
        String json = api.get("/api/productos");
        if (json == null) {
            return "La API no encontro la ruta de productos.";
        }
        JSONArray productos = new JSONArray(json);
        if (productos.length() == 0) {
            return "Todavia no hay productos.";
        }
        StringBuilder sb = new StringBuilder("Productos:\n");
        for (int i = 0; i < productos.length(); i++) {
            sb.append(linea(productos.getJSONObject(i))).append("\n");
        }
        return recortar(sb.toString());
    }

    private String buscar(String resto) throws Exception {
        if (!resto.matches("\\d{1,18}")) {
            return "Escribe el id en numero. Ejemplo: buscar 1";
        }
        String json = api.get("/api/productos/" + resto);
        if (json == null) {
            return "No existe un producto con el id " + resto + ".";
        }
        JSONObject p = new JSONObject(json);
        return linea(p) + "\nCategoria: " + p.getString("categoria");
    }

    private String categorias() throws Exception {
        String json = api.get("/api/categorias");
        if (json == null) {
            return "La API no encontro la ruta de categorias.";
        }
        JSONArray categorias = new JSONArray(json);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < categorias.length(); i++) {
            JSONObject c = categorias.getJSONObject(i);
            sb.append(c.getInt("id")).append(") ").append(c.getString("nombre")).append("\n");
            JSONArray productos = c.getJSONArray("productos");
            if (productos.length() == 0) {
                sb.append("   (sin productos)\n");
            }
            for (int j = 0; j < productos.length(); j++) {
                sb.append("   ").append(linea(productos.getJSONObject(j))).append("\n");
            }
        }
        return sb.length() == 0 ? "Todavia no hay categorias." : recortar(sb.toString());
    }

    private String agregar(String resto) throws Exception {
        String formato = "Formato: agregar Nombre, precio, idCategoria\nEjemplo: agregar Mouse, 250.50, 1";
        String[] datos = resto.split(",");
        if (datos.length != 3) {
            return formato;
        }
        JSONObject nuevo = new JSONObject();
        try {
            nuevo.put("nombre", datos[0].trim());
            nuevo.put("precio", Double.parseDouble(datos[1].trim()));
            nuevo.put("categoriaId", Long.parseLong(datos[2].trim()));
        } catch (NumberFormatException e) {
            return formato;
        }

        int estado = api.post("/api/productos", nuevo.toString());
        switch (estado) {
            case 201:
                return "Producto creado. Escribe listar para verlo.";
            case 400:
                return "Datos no validos. Revisa el nombre, que el precio sea mayor a 0 "
                        + "y que la categoria exista (escribe categorias).";
            case 401:
                return "Credenciales incorrectas. Revisa credenciales.txt.";
            default:
                return "La API respondio con estado " + estado + ".";
        }
    }

    private String linea(JSONObject p) throws Exception {
        String texto = p.getInt("id") + ". " + p.getString("nombre")
                + " - " + dinero(p.getDouble("precio"));
        if (p.has("precioFinal")) {
            texto += " -> " + dinero(p.getDouble("precioFinal"))
                    + " (" + p.getInt("porcentajeDescuento") + "% desc.)";
        }
        return texto;
    }

    private String dinero(double cantidad) {
        return "$" + String.format(Locale.US, "%.2f", cantidad);
    }

    private String recortar(String texto) {
        return texto.length() <= 4000 ? texto : texto.substring(0, 4000) + "\n...";
    }
}
