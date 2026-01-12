package www.spring.com.cajeroautomatico.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {
    @GetMapping("/cajero")
    public String cajero() {
        return "cajero";
    }
}
