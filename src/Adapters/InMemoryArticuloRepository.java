package Adapters;

import Domain.Articulo;
import Domain.ArticuloRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio en memoria para uso con la UI (adapter de salida alternativo).
 * Implementa la misma interfaz del dominio para respetar la arquitectura hexagonal.
 */
public class InMemoryArticuloRepository implements ArticuloRepository {

    private final List<Articulo> almacen = new ArrayList<>();

    @Override
    public void crear(Articulo a) {
        // Si el id ya existe, lanzamos RuntimeException para simplificar
        if (buscar(a.getId()) != null) throw new RuntimeException("ID ya existe: " + a.getId());
        almacen.add(a);
    }

    @Override
    public List<Articulo> listar() {
        return new ArrayList<>(almacen);
    }

    @Override
    public Articulo buscar(int id) {
        Optional<Articulo> opt = almacen.stream().filter(x -> x.getId() == id).findFirst();
        return opt.orElse(null);
    }

    @Override
    public void actualizar(Articulo a) {
        for (int i = 0; i < almacen.size(); i++) {
            if (almacen.get(i).getId() == a.getId()) {
                almacen.set(i, a);
                return;
            }
        }
        throw new RuntimeException("Artículo no encontrado: " + a.getId());
    }

    @Override
    public void eliminar(int id) {
        almacen.removeIf(x -> x.getId() == id);
    }
}

