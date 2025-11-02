package com.example.enrutamientoordenes.controller;

import com.example.enrutamientoordenes.repository.OrdenRepository;
import com.example.enrutamientoordenes.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class HealthController {

    @Autowired
    private OrdenRepository ordenRepository;

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Order Router MVP está funcionando correctamente");
        response.put("timestamp", LocalDateTime.now());
        response.put("totalOrdenes", ordenRepository.count());
        return response;
    }

    @GetMapping("/")
    public Map<String, String> home() {
        Map<String, String> response = new HashMap<>();
        response.put("app", "Order Router MVP");
        response.put("version", "1.0.0");
        response.put("status", "Running");
        response.put("documentation", "/api/docs");
        return response;
    }
    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/usuarios")
    public List<Map<String, Object>> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(u -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", u.getId());
                    map.put("nombre", u.getNombre());
                    map.put("email", u.getEmail());
                    map.put("rol", u.getRol());
                    return map;
                })
                .collect(Collectors.toList());
    }
}