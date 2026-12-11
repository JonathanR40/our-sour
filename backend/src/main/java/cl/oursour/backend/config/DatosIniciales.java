package cl.oursour.backend.config;

import cl.oursour.backend.model.Ingrediente;
import cl.oursour.backend.model.Producto;
import cl.oursour.backend.model.Receta;
import cl.oursour.backend.model.Usuario;
import cl.oursour.backend.repository.IngredienteRepository;
import cl.oursour.backend.repository.ProductoRepository;
import cl.oursour.backend.repository.RecetaRepository;
import cl.oursour.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Se ejecuta una vez al encender el backend.
// Si la base está vacía carga: administrador, cliente de prueba, catálogo tipo botillería
// (jarabes Our Sour, destilados, bebidas, cerveza, vino y hielo), ingredientes y recetas.
// (Antes estos datos estaban en la app, en database/DatosIniciales.kt; ahora viven en MySQL)
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final IngredienteRepository ingredienteRepository;
    private final RecetaRepository recetaRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository, ProductoRepository productoRepository,
                          IngredienteRepository ingredienteRepository, RecetaRepository recetaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.recetaRepository = recetaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("11.111.111-1", "Administrador", "admin@oursour.cl",
                    passwordEncoder.encode("admin"), "admin"));
            usuarioRepository.save(new Usuario("12.345.678-5", "Cliente Demo", "cliente@oursour.cl",
                    passwordEncoder.encode("cliente"), "cliente"));
            System.out.println("JR: usuarios iniciales creados");
        }

        if (productoRepository.count() > 0) return;

        // ---------- Catálogo tipo botillería ----------
        // El orden importa: el id define el QR de cada botella (OURSOUR-P-1 = Jarabe Our Sour Original)
        // Jarabes y tónica de la marca Our Sour
        Producto jarabeOriginal = producto("Jarabe Our Sour Original", "Jarabe clásico para pisco sour y cócteles cítricos · 500 ml", 4990, 48);
        Producto jarabeMaracuya = producto("Jarabe Maracuyá", "Jarabe natural para cócteles tropicales · 500 ml", 5490, 3);
        Producto tonica = producto("Our Sour Tónica", "Agua tónica artesanal para gin y vermut · 1 L", 1990, 30);
        // Destilados
        Producto pisco = producto("Pisco 35°", "Pisco chileno para pisco sour · 750 ml", 6990, 40);
        Producto ron = producto("Ron Dorado", "Ron añejo para cuba libre y mojito · 750 ml", 8490, 25);
        Producto vodka = producto("Vodka", "Vodka clásico para cócteles · 750 ml", 7990, 25);
        Producto whisky = producto("Whisky", "Whisky escocés blended · 750 ml", 14990, 15);
        Producto gin = producto("Gin", "Gin London Dry para gin tonic · 750 ml", 12990, 15);
        // Bebidas
        Producto cola = producto("Bebida Cola", "Bebida cola · 1,5 L", 1990, 60);
        Producto gingerAle = producto("Ginger Ale", "Bebida de jengibre para whisky ginger · 1,5 L", 1790, 40);
        // Otros
        Producto cerveza = producto("Cerveza Lager", "Pack de 6 latas · 470 ml c/u", 5990, 30);
        Producto vino = producto("Vino Tinto Reserva", "Cabernet Sauvignon del Valle Central · 750 ml", 5490, 30);
        producto("Hielo", "Bolsa de hielo en cubos · 2 kg", 1490, 50);

        // ---------- Ingredientes que el cliente puede tener en casa ----------
        Ingrediente iPisco = ingrediente("Pisco", "Destilados");
        Ingrediente iRon = ingrediente("Ron", "Destilados");
        Ingrediente iVodka = ingrediente("Vodka", "Destilados");
        Ingrediente iWhisky = ingrediente("Whisky", "Destilados");
        Ingrediente iGin = ingrediente("Gin", "Destilados");
        Ingrediente iTripleSec = ingrediente("Triple sec", "Licores");
        Ingrediente iVermut = ingrediente("Vermut", "Licores");
        Ingrediente iLimon = ingrediente("Limón", "Frutas / Jugos");
        Ingrediente iNaranja = ingrediente("Naranja", "Frutas / Jugos");
        Ingrediente iPina = ingrediente("Piña", "Frutas / Jugos");
        Ingrediente iMenta = ingrediente("Menta", "Otros");
        Ingrediente iSal = ingrediente("Sal", "Otros");

        // ---------- Recetas: cada una sugiere un producto del catálogo para comprar ----------
        receta("Pisco Sour Clásico", "Pisco · Limón · Jarabe Our Sour",
                "60 ml Pisco\n30 ml jugo de limón\n20 ml Jarabe Our Sour Original\nAgitar con hielo y servir",
                jarabeOriginal, iPisco, iLimon);
        receta("Pisco Maracuyá", "Pisco · Limón · Jarabe Maracuyá",
                "60 ml Pisco\n20 ml jugo de limón\n20 ml Jarabe Maracuyá\nAgitar con hielo y colar",
                jarabeMaracuya, iPisco, iLimon);
        receta("Gin Tonic", "Gin · Limón · Our Sour Tónica",
                "50 ml Gin\nHielo hasta arriba\nCompletar con Our Sour Tónica\nDecorar con rodaja de limón",
                tonica, iGin, iLimon);
        receta("Cuba Libre", "Ron · Limón · Bebida Cola",
                "50 ml Ron\nJugo de medio limón\nCompletar con Bebida Cola\nServir con hielo",
                cola, iRon, iLimon);
        receta("Mojito", "Ron · Limón · Menta · Jarabe Our Sour",
                "Machacar menta con 20 ml de Jarabe Our Sour Original\n30 ml jugo de limón\n50 ml Ron\nHielo y un toque de soda",
                jarabeOriginal, iRon, iLimon, iMenta);
        receta("Whisky Ginger", "Whisky · Limón · Ginger Ale",
                "50 ml Whisky\nHielo\nCompletar con Ginger Ale\nUnas gotas de limón",
                gingerAle, iWhisky, iLimon);
        receta("Vodka Citrus Fizz", "Vodka · Naranja · Our Sour Tónica",
                "45 ml Vodka\n30 ml jugo de naranja\nCompletar con Our Sour Tónica\nServir con hielo",
                tonica, iVodka, iNaranja);
        receta("Ron Tropical", "Ron · Piña · Jarabe Maracuyá",
                "50 ml Ron\n60 ml jugo de piña\n15 ml Jarabe Maracuyá\nAgitar con hielo y servir",
                jarabeMaracuya, iRon, iPina);
        receta("Citrus Sour", "Triple sec · Limón · Naranja · Jarabe Our Sour",
                "30 ml Triple sec\n30 ml jugo de limón\n20 ml jugo de naranja\n15 ml Jarabe Our Sour Original\nAgitar con hielo y servir",
                jarabeOriginal, iTripleSec, iLimon, iNaranja);
        receta("Vermut Tonic", "Vermut · Naranja · Our Sour Tónica",
                "60 ml Vermut\nCompletar con Our Sour Tónica\nDecorar con piel de naranja",
                tonica, iVermut, iNaranja);
        receta("Michelada", "Cerveza Lager · Limón · Sal",
                "Escarchar el vaso con sal\nJugo de un limón\nCompletar con Cerveza Lager bien fría",
                cerveza, iLimon, iSal);
        receta("Sangría", "Vino Tinto · Naranja · Triple sec",
                "500 ml Vino Tinto Reserva\n1 naranja en trozos\n50 ml Triple sec\nRefrigerar 1 hora y servir con hielo",
                vino, iNaranja, iTripleSec);
        System.out.println("JR: catálogo, ingredientes y recetas cargados");
    }

    // Métodos de ayuda para no repetir "repository.save(new ...)" en cada línea
    private Producto producto(String nombre, String descripcion, int precio, int stock) {
        return productoRepository.save(new Producto(nombre, descripcion, precio, stock));
    }

    private Ingrediente ingrediente(String nombre, String categoria) {
        return ingredienteRepository.save(new Ingrediente(nombre, categoria));
    }

    private void receta(String titulo, String descripcion, String pasos, Producto producto, Ingrediente... ingredientes) {
        recetaRepository.save(new Receta(titulo, descripcion, pasos, producto, List.of(ingredientes)));
    }
}
