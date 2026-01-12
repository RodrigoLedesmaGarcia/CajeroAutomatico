package www.spring.com.cajeroautomatico.service;

import www.spring.com.cajeroautomatico.models.Cajero;

import java.util.List;
import java.util.Map;

public interface CajeroService {

    List<Map<String, Object>> retirarDinero (double monto);

    double obtenerSaldoDisponible();

    List<Cajero> listar();
}
