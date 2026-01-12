package www.spring.com.cajeroautomatico.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import www.spring.com.cajeroautomatico.models.Cajero;
import www.spring.com.cajeroautomatico.service.CajeroServiceImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping(value = "/api/cajero")
@CrossOrigin
public class CajeroController {

    private final CajeroServiceImpl cajeroService;

    public CajeroController(CajeroServiceImpl cajeroService) {
        this.cajeroService = cajeroService;
    }


    // URL: http://localhost:8080/api/cajero/retiro
    @GetMapping(value = "/retiro")
    public ResponseEntity<?> retirarEfectivo(@RequestParam("monto") double monto) {
        List<Map<String, Object>> lista = cajeroService.retirarDinero(monto);
        if (lista.isEmpty()) {
            if (cajeroService.obtenerSaldoDisponible() == 0) {
                Map<String, Object> msgSinEfectivo = new HashMap<>();
                msgSinEfectivo.put("msgSinEfectivo", "El cajero no cuenta con efectivo, por favor intente más tarde.");
                return ResponseEntity.status(HttpStatus.OK).body(msgSinEfectivo);
            }
            Map<String, Object> msgMontoExcedente = new HashMap<>();
            msgMontoExcedente.put("msgMontoExcedente", "Monto solicitado excede el saldo disponible en el cajero");
            return ResponseEntity.status(HttpStatus.OK).body(msgMontoExcedente);
        } else {
            return ResponseEntity.status(HttpStatus.OK).body(lista);
        }
    }

    // URL: http://localhost:8080/api/cajero/saldo-disponible
    @GetMapping("/saldo-disponible")
    public ResponseEntity<?> montoDisponible() {
        return ResponseEntity.ok(cajeroService.obtenerSaldoDisponible());
    }

    // URL: http://localhost:8080/api/cajero/listar
    @GetMapping(value = "/listar")
    public ResponseEntity<?> listar() {
        List<Cajero> aux = cajeroService.listar();
        if (aux.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No hay efectivo disponible.");
        } else {
            return ResponseEntity.status(HttpStatus.OK).body(aux);
        }
    }

}
