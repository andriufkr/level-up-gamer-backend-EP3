package com.levelupgamer.backend.config;

import com.levelupgamer.backend.model.Categoria;
import com.levelupgamer.backend.model.Producto;
import com.levelupgamer.backend.model.Rol;
import com.levelupgamer.backend.model.Usuario;
import com.levelupgamer.backend.repository.CategoriaRepository;
import com.levelupgamer.backend.repository.ProductoRepository;
import com.levelupgamer.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository,
                           UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario(
                    "admin",
                    "admin@levelupgamer.cl",
                    passwordEncoder.encode("Admin123!"),
                    "Administrador Level-Up",
                    Rol.ADMIN
            ));
            usuarioRepository.save(new Usuario(
                    "cliente",
                    "cliente@levelupgamer.cl",
                    passwordEncoder.encode("Cliente123!"),
                    "Cliente Gamer Demo",
                    Rol.USER
            ));
        }

        if (categoriaRepository.count() == 0) {
            Categoria consolas = categoriaRepository.save(new Categoria("Consolas", "Consolas de última generación y portátiles"));
            Categoria perifericos = categoriaRepository.save(new Categoria("Periféricos", "Teclados mecánicos, mouse gamer y audífonos"));
            Categoria pcGamer = categoriaRepository.save(new Categoria("PC Gamer", "Equipos armados, tarjetas gráficas y monitores"));
            Categoria sillas = categoriaRepository.save(new Categoria("Sillas Gamer", "Sillas ergonómicas diseñadas para largas sesiones"));

            productoRepository.save(new Producto("CO001", "PlayStation 5 Slim", "Consola PS5 edición estándar 1TB SSD", 549990, 10, "/img/ps5-slim.jpg", consolas));
productoRepository.save(new Producto("CO002", "Nintendo Switch OLED", "Consola híbrida con pantalla OLED de 7 pulgadas", 349990, 15, "/img/switch-oled.jpg", consolas));
productoRepository.save(new Producto("PE001", "Mouse Logitech G502 Hero", "Sensor HERO 25K con pesos ajustables y RGB", 49990, 25, "/img/mouse-g502.jpg", perifericos));
productoRepository.save(new Producto("PE002", "Auriculares HyperX Cloud II", "Sonido envolvente 7.1 y micrófono desmontable", 79990, 18, "/img/hyperx-cloud2.jpg", perifericos));
productoRepository.save(new Producto("PC001", "PC Gamer ASUS ROG Strix", "Equipo de alto rendimiento con RTX serie 40", 1299990, 5, "/img/pc-rog-strix.jpg", pcGamer));
productoRepository.save(new Producto("SG001", "Silla Gamer Secretlab Titan", "Soporte lumbar integrado y tapiz premium", 349990, 8, "/img/silla-secretlab.jpg.webp", sillas));
        }
    }
}