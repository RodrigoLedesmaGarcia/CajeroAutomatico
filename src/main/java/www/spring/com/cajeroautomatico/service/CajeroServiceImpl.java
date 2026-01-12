package www.spring.com.cajeroautomatico.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.spring.com.cajeroautomatico.models.Cajero;
import www.spring.com.cajeroautomatico.repository.CajeroRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CajeroServiceImpl implements CajeroService {

    private final CajeroRepository repository;

    public CajeroServiceImpl(CajeroRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public List<Map<String, Object>> retirarDinero(double monto) {
        // 1) Validación básica
        if (!Double.isFinite(monto) || monto <= 0) {
            return Collections.emptyList();
        }

        // 2) Traer inventario y ordenar por denominación DESC
        List<Cajero> cajeroActual = repository.findAll()
                .stream()
                .sorted(Comparator.comparingDouble(Cajero::getDenominacion).reversed())
                .collect(Collectors.toList());

        double saldoDisponible = cajeroActual.stream()
                .mapToDouble(c -> c.getDenominacion() * c.getCantidad())
                .sum();

        if (monto > saldoDisponible) {
            return Collections.emptyList();
        }

        double montoRestante = monto;
        List<Map<String, Object>> resultado = new ArrayList<>();

        // 3) Calcular sin guardar aún (para evitar retiros parciales)
        //    Vamos a acumular cambios y solo si se completa, guardamos.
        Map<Long, Integer> nuevasCantidades = new HashMap<>(); // asumiendo Cajero tiene getId()

        for (Cajero cajero : cajeroActual) {
            if (montoRestante <= 0.000001) break; // tolerancia

            double denom = cajero.getDenominacion();
            int disponibles = cajero.getCantidad();

            if (denom <= 0 || disponibles <= 0) continue;

            int maxUsar = (int) (montoRestante / denom);
            int usar = Math.min(disponibles, maxUsar);

            if (usar <= 0) continue;

            montoRestante -= usar * denom;

            // guardamos el plan
            nuevasCantidades.put(cajero.getId(), disponibles - usar);

            resultado.add(crearDetalleRetiro(denom, usar));
        }

        // 4) Si no se pudo completar exacto, NO guardamos nada
        if (montoRestante > 0.000001) {
            // retiro imposible con las denominaciones disponibles
            return Collections.emptyList();
        }

        // 5) Aplicar cambios y guardar
        for (Cajero cajero : cajeroActual) {
            Integer nueva = nuevasCantidades.get(cajero.getId());
            if (nueva != null) {
                cajero.setCantidad(nueva);
            }
        }

        repository.saveAll(cajeroActual);
        return resultado;
    }

    // helper
    public Map<String, Object> crearDetalleRetiro(double denominacion, int cantidad) {
        Map<String, Object> retiro = new HashMap<>();
        retiro.put("denominacion", denominacion);
        retiro.put("cantidad", cantidad);
        return retiro;
    }

    @Override
    public double obtenerSaldoDisponible() {
        return repository.findAll().stream()
                .mapToDouble(c -> c.getDenominacion() * c.getCantidad())
                .sum();
    }

    @Override
    public List<Cajero> listar() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingDouble(Cajero::getDenominacion).reversed())
                .collect(Collectors.toList());
    }
}
