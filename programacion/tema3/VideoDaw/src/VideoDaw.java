import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VideoDaw {

    private static final int MAX_PELICULAS = 100;
    private static final int MAX_CLIENTES = 100;
    private static final int HORAS_MAX_ALQUILER = 48;
    private static final String LETRAS_CONTROL_CIF = "JABCDEFGHI";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String cif;
    private String direccion;
    private final LocalDate fechaAlta;
    private Pelicula[] peliculasRegistradas;
    private int totalPeliculas;
    private Cliente[] clientesRegistrados;
    private int totalClientes;

    // Constructor
    public VideoDaw(String cif, String direccion) {

        if (!esCifValido(cif)) {
            throw new IllegalArgumentException("CIF no valido");
        }

        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La direccion es obligatoria");
        }

        this.cif = cif.toUpperCase();
        this.direccion = direccion.trim();
        this.fechaAlta = LocalDate.now();
        this.peliculasRegistradas = new Pelicula[MAX_PELICULAS];
        this.totalPeliculas = 0;
        this.clientesRegistrados = new Cliente[MAX_CLIENTES];
        this.totalClientes = 0;
    }

    /*
     * Comprueba que el CIF este bien formado:
     * letra de organizacion + 7 digitos + caracter de control (digito o letra).
     */
    public static boolean esCifValido(String cif) {

        if (cif == null) {
            return false;
        }

        cif = cif.toUpperCase();

        if (!cif.matches("[ABCDEFGHJNPQRSUVW][0-9]{7}[0-9A-J]")) {
            return false;
        }

        char letraInicial = cif.charAt(0);
        String digitos = cif.substring(1, 8);
        char control = cif.charAt(8);

        int suma = 0;
        for (int i = 0; i < digitos.length(); i++) {
            int n = digitos.charAt(i) - '0';
            if (i % 2 == 0) {
                // Posiciones impares (1, 3, 5, 7): se multiplica por 2 y se suman sus cifras
                n = n * 2;
                suma += n / 10 + n % 10;
            } else {
                // Posiciones pares (2, 4, 6): se suman directamente
                suma += n;
            }
        }

        int digitoControl = (10 - suma % 10) % 10;
        char letraControl = LETRAS_CONTROL_CIF.charAt(digitoControl);

        // Organizaciones que llevan siempre letra de control
        if ("NPQRSW".indexOf(letraInicial) != -1) {
            return control == letraControl;
        }

        // Organizaciones que llevan siempre digito de control
        if ("ABEH".indexOf(letraInicial) != -1) {
            return control == (char) ('0' + digitoControl);
        }

        // El resto admite cualquiera de las dos
        return control == letraControl || control == (char) ('0' + digitoControl);
    }

    // ===== Getters y setters =====

    public String getCif() {
        return cif;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La direccion es obligatoria");
        }
        this.direccion = direccion.trim();
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public int getTotalPeliculas() {
        return totalPeliculas;
    }

    public int getTotalClientes() {
        return totalClientes;
    }

    // ===== Busquedas =====

    // Busca una pelicula registrada por su codigo (ej. P-0001)
    public Pelicula buscarPelicula(String cod) {
        for (int i = 0; i < totalPeliculas; i++) {
            if (peliculasRegistradas[i].getCod().equalsIgnoreCase(cod)) {
                return peliculasRegistradas[i];
            }
        }
        return null;
    }

    // Busca un cliente registrado por su numero de socio (ej. S-0001) o por su DNI
    public Cliente buscarCliente(String numSocioODni) {
        for (int i = 0; i < totalClientes; i++) {
            Cliente c = clientesRegistrados[i];
            if (c.getNumSocio().equalsIgnoreCase(numSocioODni)
                    || c.getDni().equalsIgnoreCase(numSocioODni)) {
                return c;
            }
        }
        return null;
    }

    private boolean estaRegistrada(Pelicula p) {
        for (int i = 0; i < totalPeliculas; i++) {
            if (peliculasRegistradas[i] == p) {
                return true;
            }
        }
        return false;
    }

    private boolean estaRegistrado(Cliente c) {
        for (int i = 0; i < totalClientes; i++) {
            if (clientesRegistrados[i] == c
                    || clientesRegistrados[i].getDni().equals(c.getDni())) {
                return true;
            }
        }
        return false;
    }

    // Indica si ya hay un cliente con ese DNI (activo o dado de baja)
    public boolean existeDni(String dni) {
        for (int i = 0; i < totalClientes; i++) {
            if (clientesRegistrados[i].getDni().equalsIgnoreCase(dni)) {
                return true;
            }
        }
        return false;
    }

    // ===== Registro =====

    // Registrar una pelicula en el videoclub
    public boolean registrarPelicula(Pelicula p) {

        if (p == null) {
            System.out.println("ERROR: Pelicula no valida.");
            return false;
        }

        if (estaRegistrada(p)) {
            System.out.println("ERROR: La pelicula ya esta registrada en este videoclub.");
            return false;
        }

        if (totalPeliculas >= MAX_PELICULAS) {
            System.out.println("ERROR: No se pueden registrar mas peliculas.");
            return false;
        }

        peliculasRegistradas[totalPeliculas] = p;
        totalPeliculas++;
        System.out.println("Pelicula registrada correctamente con codigo " + p.getCod() + ".");
        return true;
    }

    // Registrar un cliente en el videoclub comprobando que no este ya registrado
    public boolean registrarCliente(Cliente c) {

        if (c == null) {
            System.out.println("ERROR: Cliente no valido.");
            return false;
        }

        if (estaRegistrado(c)) {
            System.out.println("ERROR: Ya existe un cliente con el DNI " + c.getDni()
                    + " en este videoclub.");
            return false;
        }

        if (totalClientes >= MAX_CLIENTES) {
            System.out.println("ERROR: No se pueden registrar mas clientes.");
            return false;
        }

        clientesRegistrados[totalClientes] = c;
        totalClientes++;
        System.out.println("Cliente registrado correctamente con numero de socio "
                + c.getNumSocio() + ".");
        return true;
    }

    // ===== Alquiler y devolucion =====

    // Alquilar una pelicula a un cliente comprobando que no este ya alquilada
    public boolean alquilarPelicula(Pelicula p, Cliente c) {

        if (p == null || !estaRegistrada(p)) {
            System.out.println("ERROR: La pelicula no esta registrada en este videoclub.");
            return false;
        }

        if (c == null || !estaRegistrado(c)) {
            System.out.println("ERROR: El cliente no esta registrado en este videoclub.");
            return false;
        }

        if (p.isDadaDeBaja()) {
            System.out.println("ERROR: La pelicula esta dada de baja.");
            return false;
        }

        if (c.isDadoDeBaja()) {
            System.out.println("ERROR: El cliente esta dado de baja.");
            return false;
        }

        if (p.isAlquilada()) {
            System.out.println("ERROR: La pelicula \"" + p.getTitulo() + "\" ya esta alquilada.");
            return false;
        }

        if (!c.puedeAlquilarMas()) {
            System.out.println("ERROR: El cliente ha alcanzado el maximo de peliculas alquiladas.");
            return false;
        }

        p.alquilar();
        c.anadirPelicula(p);
        System.out.println("Pelicula \"" + p.getTitulo() + "\" alquilada a "
                + c.getNombre() + ". Debe devolverse en " + HORAS_MAX_ALQUILER + " horas.");
        return true;
    }

    // Devolver una pelicula comprobando que no se hayan superado las 48 horas
    public boolean devolverPelicula(Pelicula p, Cliente c) {

        if (p == null || c == null) {
            System.out.println("ERROR: Datos no validos.");
            return false;
        }

        if (!c.tienePelicula(p)) {
            System.out.println("ERROR: El cliente " + c.getNombre()
                    + " no tiene alquilada esa pelicula.");
            return false;
        }

        long horas = Duration.between(p.getFechaAlquiler(), LocalDateTime.now()).toHours();

        if (horas > HORAS_MAX_ALQUILER) {
            System.out.println("ADVERTENCIA: Se ha excedido el tiempo maximo de alquiler ("
                    + HORAS_MAX_ALQUILER + " horas). Tiempo transcurrido: " + horas + " horas.");
        }

        c.quitarPelicula(p);
        p.devolver();
        System.out.println("Pelicula \"" + p.getTitulo() + "\" devuelta correctamente.");
        return true;
    }

    // ===== Bajas =====

    // Dar de baja a un cliente (no puede tener peliculas pendientes de devolver)
    public boolean darBajaCliente(Cliente c) {

        if (c == null || !estaRegistrado(c)) {
            System.out.println("ERROR: El cliente no esta registrado en este videoclub.");
            return false;
        }

        if (c.isDadoDeBaja()) {
            System.out.println("ERROR: El cliente ya estaba dado de baja.");
            return false;
        }

        if (c.getTotalAlquiladas() > 0) {
            System.out.println("ERROR: El cliente tiene peliculas sin devolver.");
            c.mostrarPeliculasAlquiladas();
            return false;
        }

        c.darBaja();
        System.out.println("Cliente " + c.getNombre() + " dado de baja correctamente.");
        return true;
    }

    // Dar de baja una pelicula (no puede estar alquilada)
    public boolean darBajaPelicula(Pelicula p) {

        if (p == null || !estaRegistrada(p)) {
            System.out.println("ERROR: La pelicula no esta registrada en este videoclub.");
            return false;
        }

        if (p.isDadaDeBaja()) {
            System.out.println("ERROR: La pelicula ya estaba dada de baja.");
            return false;
        }

        if (p.isAlquilada()) {
            System.out.println("ERROR: No se puede dar de baja una pelicula alquilada.");
            return false;
        }

        p.darBaja();
        System.out.println("Pelicula \"" + p.getTitulo() + "\" dada de baja correctamente.");
        return true;
    }

    // ===== Mostrar informacion =====

    // Mostrar la informacion general del videoclub
    public void mostrarInfoVideoClub() {
        System.out.println("CIF: " + cif);
        System.out.println("Direccion: " + direccion);
        System.out.println("Fecha de alta: " + fechaAlta.format(FORMATO_FECHA));
        System.out.println("Peliculas registradas: " + totalPeliculas);
        System.out.println("Clientes registrados: " + totalClientes);
        System.out.println("-------------------------");
    }

    // Mostrar las peliculas registradas en el videoclub
    public void mostrarPeliculasRegistradas() {
        if (totalPeliculas == 0) {
            System.out.println("No hay peliculas registradas.");
            return;
        }
        for (int i = 0; i < totalPeliculas; i++) {
            peliculasRegistradas[i].mostrarInfoPelicula();
        }
    }

    // Mostrar los clientes registrados en el videoclub
    public void mostrarClientesRegistrados() {
        if (totalClientes == 0) {
            System.out.println("No hay clientes registrados.");
            return;
        }
        for (int i = 0; i < totalClientes; i++) {
            clientesRegistrados[i].mostrarInfoCliente();
        }
    }

    // Lista resumida de peliculas (solo las disponibles o solo las alquiladas)
    public int listarPeliculas(boolean alquiladas) {
        int encontradas = 0;
        for (int i = 0; i < totalPeliculas; i++) {
            Pelicula p = peliculasRegistradas[i];
            if (!p.isDadaDeBaja() && p.isAlquilada() == alquiladas) {
                System.out.println("  " + p.getCod() + " - " + p.getTitulo()
                        + " (" + p.getGenero() + ")");
                encontradas++;
            }
        }
        return encontradas;
    }

    // Lista resumida de clientes activos
    public int listarClientesActivos() {
        int encontrados = 0;
        for (int i = 0; i < totalClientes; i++) {
            Cliente c = clientesRegistrados[i];
            if (!c.isDadoDeBaja()) {
                System.out.println("  " + c.getNumSocio() + " - " + c.getNombre()
                        + " (" + c.getDni() + ")");
                encontrados++;
            }
        }
        return encontrados;
    }
}
