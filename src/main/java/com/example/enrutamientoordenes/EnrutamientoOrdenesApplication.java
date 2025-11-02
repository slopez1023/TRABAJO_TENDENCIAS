package com.example.enrutamientoordenes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // ← AGREGAR ESTA LÍNEA
public class EnrutamientoOrdenesApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnrutamientoOrdenesApplication.class, args);
    }
}