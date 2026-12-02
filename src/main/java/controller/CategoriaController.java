package controller;

import java.sql.SQLException;
import java.util.List;
import model.Categoria;
import service.CategoriaService;

/**
 * Controlador MVC para la gestión de categorías.
 */
public class CategoriaController {

    private final CategoriaService servicio = new CategoriaService();

    public List<Categoria> listarTodas(boolean soloActivas) throws SQLException {
        return servicio.listarTodas(soloActivas);
    }

    public int guardar(Categoria categoria) throws SQLException {
        return servicio.guardar(categoria);
    }

    public boolean desactivar(int id) throws SQLException {
        return servicio.desactivar(id);
    }
}
