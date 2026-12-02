package service;

import dao.CategoriaDAO;
import java.sql.SQLException;
import java.util.List;
import model.Categoria;
import util.Validador;

/**
 * Servicio de lógica de negocio para la gestión de categorías.
 */
public class CategoriaService {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    public List<Categoria> listarTodas(boolean soloActivas) throws SQLException {
        return categoriaDAO.listarTodas(soloActivas);
    }

    public int guardar(Categoria categoria) throws SQLException {
        validarCategoria(categoria);
        if (categoria.getId() == 0) {
            return categoriaDAO.insertar(categoria);
        }
        categoriaDAO.actualizar(categoria);
        return categoria.getId();
    }

    public boolean desactivar(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una categoría válida.");
        }
        return categoriaDAO.desactivar(id);
    }

    private void validarCategoria(Categoria categoria) {
        if (categoria == null || !Validador.esTextoValido(categoria.getNombre())) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        categoria.setNombre(categoria.getNombre().trim());
        if (categoria.getDescripcion() != null) {
            categoria.setDescripcion(categoria.getDescripcion().trim());
        }
    }
}
