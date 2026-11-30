import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class GestionVideoDaw {

    private static final int MAX_VIDEOCLUBS = 20;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static Scanner sc = new Scanner(System.in);

    // La franquicia: todos los videoclubs registrados
    private static VideoDaw[] franquicia = new VideoDaw[MAX_VIDEOCLUBS];
    private static int totalVideoclubs = 0;

    public static void main(String[] args) {

        System.out.println("===== BIENVENIDO A VIDEODAW =====");

        int opcion = 0;

        do {
            mostrarMenu();

            try {
                opcion = Integer.parseInt(sc.nextLine().trim());

                switch (opcion) {
                    case 1:
                        crearVideoClub();
                        break;
                    case 2:
                        registrarPelicula();
                        break;
                    case 3:
                        registrarCliente();
                        break;
                    case 4:
                        alquilarPelicula();
                        break;
                    case 5:
                        devolverPelicula();
                        break;
                    case 6:
                        darBajaCliente();
                        break;
                    case 7:
                        darBajaPelicula();
                        break;
                    case 8:
                        System.out.println("Gracias por utilizar VideoDaw.");
                        break;
                    case 9:
                        mostrarInformacion();
                        break;
                    default:
                        System.out.println("Opcion no valida.");
                }

            } catch (NumberFormatException e) {
                System.out.println("ERROR: Debes introducir un numero valido.");
                opcion = 0;
            }

        } while (opcion != 8);

        sc.close();
    }

    private static void mostrarMenu() {
        System.out.println("\n===== MENU VIDEODAW =====");
        System.out.println("1. Crear y registrar VideoClub en la franquicia");
        System.out.println("2. Registrar pelicula en videoclub");
        System.out.println("3. Crear y registrar cliente en videoclub");
        System.out.println("4. Alquilar pelicula");
        System.out.println("5. Devolver pelicula");
        System.out.println("6. Dar de baja cliente");
        System.out.println("7. Dar de baja pelicula");
        System.out.println("8. Salir");
        System.out.println("9. Mostrar informacion (extra)");
        System.out.print("Selecciona una opcion: ");
    }

    // ===== Opciones del menu =====

    // 1. Crear y registrar videoclub
    private static void crearVideoClub() {

        if (totalVideoclubs >= MAX_VIDEOCLUBS) {
            System.out.println("ERROR: La franquicia no admite mas videoclubs.");
            return;
        }

        String cif = pedirTexto("CIF del videoclub (ej. B12345674): ").toUpperCase();

        if (!VideoDaw.esCifValido(cif)) {
            System.out.println("ERROR: CIF no valido.");
            return;
        }

        if (buscarVideoClub(cif) != null) {
            System.out.println("ERROR: Ya existe un videoclub con ese CIF en la franquicia.");
            return;
        }

        String direccion = pedirTexto("Direccion del videoclub: ");

        try {
            VideoDaw v = new VideoDaw(cif, direccion);
            franquicia[totalVideoclubs] = v;
            totalVideoclubs++;
            System.out.println("Videoclub registrado correctamente en la franquicia.");
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    // 2. Registrar pelicula
    private static void registrarPelicula() {

        VideoDaw v = seleccionarVideoClub();
        if (v == null) {
            return;
        }

        String titulo = pedirTexto("Titulo de la pelicula: ");
        Genero genero = pedirGenero();

        try {
            Pelicula p = new Pelicula(titulo, genero);
            v.registrarPelicula(p);
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    // 3. Crear y registrar cliente
    private static void registrarCliente() {

        VideoDaw v = seleccionarVideoClub();
        if (v == null) {
            return;
        }

        String dni = pedirTexto("DNI del cliente (ej. 12345678Z): ").toUpperCase();

        if (!Cliente.esDniValido(dni)) {
            System.out.println("ERROR: DNI no valido.");
            return;
        }

        if (v.existeDni(dni)) {
            System.out.println("ERROR: Ya existe un cliente con ese DNI en este videoclub.");
            return;
        }

        String nombre = pedirTexto("Nombre: ");
        String direccion = pedirTexto("Direccion: ");
        LocalDate fechaNacimiento = pedirFecha("Fecha de nacimiento (dd/MM/yyyy): ");

        try {
            Cliente c = new Cliente(dni, nombre, direccion, fechaNacimiento);
            v.registrarCliente(c);
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    // 4. Alquilar pelicula
    private static void alquilarPelicula() {

        VideoDaw v = seleccionarVideoClub();
        if (v == null) {
            return;
        }

        System.out.println("Clientes activos:");
        if (v.listarClientesActivos() == 0) {
            System.out.println("  (ninguno)");
            return;
        }
        Cliente c = v.buscarCliente(pedirTexto("Numero de socio o DNI: "));
        if (c == null) {
            System.out.println("ERROR: Cliente no encontrado.");
            return;
        }

        System.out.println("Peliculas disponibles:");
        if (v.listarPeliculas(false) == 0) {
            System.out.println("  (ninguna)");
            return;
        }
        Pelicula p = v.buscarPelicula(pedirTexto("Codigo de la pelicula: "));
        if (p == null) {
            System.out.println("ERROR: Pelicula no encontrada.");
            return;
        }

        v.alquilarPelicula(p, c);
    }

    // 5. Devolver pelicula
    private static void devolverPelicula() {

        VideoDaw v = seleccionarVideoClub();
        if (v == null) {
            return;
        }

        Cliente c = v.buscarCliente(pedirTexto("Numero de socio o DNI: "));
        if (c == null) {
            System.out.println("ERROR: Cliente no encontrado.");
            return;
        }

        if (c.getTotalAlquiladas() == 0) {
            System.out.println("El cliente no tiene peliculas pendientes de devolver.");
            return;
        }

        c.mostrarPeliculasAlquiladas();
        Pelicula p = v.buscarPelicula(pedirTexto("Codigo de la pelicula a devolver: "));
        if (p == null) {
            System.out.println("ERROR: Pelicula no encontrada.");
            return;
        }

        v.devolverPelicula(p, c);
    }

    // 6. Dar de baja cliente
    private static void darBajaCliente() {

        VideoDaw v = seleccionarVideoClub();
        if (v == null) {
            return;
        }

        System.out.println("Clientes activos:");
        if (v.listarClientesActivos() == 0) {
            System.out.println("  (ninguno)");
            return;
        }
        Cliente c = v.buscarCliente(pedirTexto("Numero de socio o DNI: "));
        if (c == null) {
            System.out.println("ERROR: Cliente no encontrado.");
            return;
        }

        v.darBajaCliente(c);
    }

    // 7. Dar de baja pelicula
    private static void darBajaPelicula() {

        VideoDaw v = seleccionarVideoClub();
        if (v == null) {
            return;
        }

        System.out.println("Peliculas disponibles:");
        if (v.listarPeliculas(false) == 0) {
            System.out.println("  (ninguna)");
            return;
        }
        Pelicula p = v.buscarPelicula(pedirTexto("Codigo de la pelicula: "));
        if (p == null) {
            System.out.println("ERROR: Pelicula no encontrada.");
            return;
        }

        v.darBajaPelicula(p);
    }

    // 9. Submenu para consultar informacion (mejora)
    private static void mostrarInformacion() {

        VideoDaw v = seleccionarVideoClub();
        if (v == null) {
            return;
        }

        System.out.println("1. Informacion del videoclub");
        System.out.println("2. Peliculas registradas");
        System.out.println("3. Clientes registrados");
        System.out.println("4. Peliculas alquiladas por un cliente");

        switch (pedirEntero("Selecciona una opcion: ")) {
            case 1:
                v.mostrarInfoVideoClub();
                break;
            case 2:
                v.mostrarPeliculasRegistradas();
                break;
            case 3:
                v.mostrarClientesRegistrados();
                break;
            case 4:
                Cliente c = v.buscarCliente(pedirTexto("Numero de socio o DNI: "));
                if (c == null) {
                    System.out.println("ERROR: Cliente no encontrado.");
                } else {
                    c.mostrarPeliculasAlquiladas();
                }
                break;
            default:
                System.out.println("Opcion no valida.");
        }
    }

    // ===== Metodos auxiliares =====

    private static VideoDaw buscarVideoClub(String cif) {
        for (int i = 0; i < totalVideoclubs; i++) {
            if (franquicia[i].getCif().equalsIgnoreCase(cif)) {
                return franquicia[i];
            }
        }
        return null;
    }

    // Muestra los videoclubs y deja elegir uno. Devuelve null si no hay o la opcion no es valida
    private static VideoDaw seleccionarVideoClub() {

        if (totalVideoclubs == 0) {
            System.out.println("ERROR: Primero debes crear un videoclub (opcion 1).");
            return null;
        }

        if (totalVideoclubs == 1) {
            return franquicia[0];
        }

        System.out.println("Videoclubs de la franquicia:");
        for (int i = 0; i < totalVideoclubs; i++) {
            System.out.println((i + 1) + ". " + franquicia[i].getCif()
                    + " - " + franquicia[i].getDireccion());
        }

        int num = pedirEntero("Selecciona un videoclub: ");
        if (num < 1 || num > totalVideoclubs) {
            System.out.println("ERROR: Videoclub no valido.");
            return null;
        }
        return franquicia[num - 1];
    }

    private static Genero pedirGenero() {
        Genero[] generos = Genero.values();
        while (true) {
            System.out.println("Generos disponibles:");
            Genero.mostrarGeneros();
            int num = pedirEntero("Selecciona un genero: ");
            if (num >= 1 && num <= generos.length) {
                return generos[num - 1];
            }
            System.out.println("ERROR: Genero no valido.");
        }
    }

    private static String pedirTexto(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje);
            texto = sc.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("ERROR: El campo no puede estar vacio.");
            }
        } while (texto.isEmpty());
        return texto;
    }

    private static int pedirEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Debes introducir un numero valido.");
            }
        }
    }

    private static LocalDate pedirFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return LocalDate.parse(sc.nextLine().trim(), FORMATO_FECHA);
            } catch (DateTimeParseException e) {
                System.out.println("ERROR: Formato de fecha no valido. Usa dd/MM/yyyy.");
            }
        }
    }
}
