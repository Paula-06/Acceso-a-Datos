package gasolinera.persistencia;

import gasolinera.modelo.Registrogasolinera;

import java.io.IOException;
import java.util.List;

/**
 * Interfaz única de lectura/escritura para clientes y pagos.
 * La lógica (gestor y menú) solo conoce esta interfaz, nunca CSV ni JSON.
 */
public interface Repositoriogasolinera {

    // ---- Clientes ----
    List<Registrogasolinera> cargarClientes();

    void guardarCliente(Registrogasolinera cliente);

    int obtenerSiguienteIdCliente();

    boolean existeMatricula(String matricula);

    Registrogasolinera buscarClientePorId(int id);

    List<Registrogasolinera> getClientesOrdenados();

    // ---- Pagos ----
    List<Registrogasolinera> cargarPagos();

    void guardarPago(Registrogasolinera pago);

    int obtenerSiguienteIdPago();

    // ---- Operaciones de apoyo para la migración ----
    /** Indica si ya existe algún fichero de datos de este almacén. */
    boolean existenFicheros();

    /** Crea los ficheros vacíos cuando no existen (respuesta "n" a la migración). */
    void prepararFicheros() throws IOException;

    /**
     * Escribe clientes y pagos como una sola operación. Cada almacén decide cómo
     * hacerlo de forma segura; el JSON usa ficheros temporales para no dejar
     * resultados parciales ni sobrescribir datos ante un error.
     */
    void guardarConjunto(List<Registrogasolinera> clientes,
                         List<Registrogasolinera> pagos) throws IOException;
}
