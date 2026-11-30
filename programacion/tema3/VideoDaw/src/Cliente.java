import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

public class Cliente {

    private static int contador = 1;

    private static final int MAX_PELICULAS_ALQUILADAS = 5;
    private static final int EDAD_MINIMA = 18;
    private static final String LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String dni;
    private String nombre;
    private final String numSocio;
    private String direccion;
    private final LocalDate fechaNacimiento;
    private LocalDate fechaBaja;
    private Pelicula[] peliculasAlquiladas;
    private int totalAlquiladas;

    // Constructor
    public Cliente(String dni, String nombre, String direccion, LocalDate fechaNacimiento) {

        if (!esDniValido(dni)) {
            throw new IllegalArgumentException("DNI no valido");
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La direccion es obligatoria");
        }

        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Fecha de nacimiento no valida");
        }

        if (Period.between(fechaNacimiento, LocalDate.now()).getYears() < EDAD_MINIMA) {
            throw new IllegalArgumentException("El cliente debe ser mayor de edad");
        }

        // El numero de socio solo se genera si los datos son correctos
        this.dni = dni.toUpperCase();
        this.nombre = nombre.trim();
        this.numSocio = String.format("S-%04d", contador++);
        this.direccion = direccion.trim();
        this.fechaNacimiento = fechaNacimiento;
        this.fechaBaja = null;
        this.peliculasAlquiladas = new Pelicula[MAX_PELICULAS_ALQUILADAS];
        this.totalAlquiladas = 0;
    }

    // Comprueba que el DNI tenga 8 numeros y la letra de control correcta
    public static boolean esDniValido(String dni) {

        if (dni == null || !dni.matches("[0-9]{8}[A-Za-z]")) {
            return false;
        }

        int numero = Integer.parseInt(dni.substring(0, 8));
        char letra = Character.toUpperCase(dni.charAt(8));

        return LETRAS_DNI.charAt(numero % 23) == letra;
    }

    // ===== Getters y setters =====

    public String getDni() {
        return dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getNumSocio() {
        return numSocio;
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

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public boolean isDadoDeBaja() {
        return fechaBaja != null;
    }

    public int getTotalAlquiladas() {
        return totalAlquiladas;
    }

    // ===== Operaciones =====

    // Añade una pelicula a la lista de alquiladas
    public boolean anadirPelicula(Pelicula p) {
        if (totalAlquiladas >= MAX_PELICULAS_ALQUILADAS) {
            return false;
        }
        peliculasAlquiladas[totalAlquiladas] = p;
        totalAlquiladas++;
        return true;
    }

    // Quita una pelicula de la lista de alquiladas desplazando el resto
    public boolean quitarPelicula(Pelicula p) {
        int pos = buscarPelicula(p);
        if (pos == -1) {
            return false;
        }
        for (int i = pos; i < totalAlquiladas - 1; i++) {
            peliculasAlquiladas[i] = peliculasAlquiladas[i + 1];
        }
        peliculasAlquiladas[totalAlquiladas - 1] = null;
        totalAlquiladas--;
        return true;
    }

    // Indica si el cliente tiene alquilada esa pelicula
    public boolean tienePelicula(Pelicula p) {
        return buscarPelicula(p) != -1;
    }

    private int buscarPelicula(Pelicula p) {
        for (int i = 0; i < totalAlquiladas; i++) {
            if (peliculasAlquiladas[i] == p) {
                return i;
            }
        }
        return -1;
    }

    public boolean puedeAlquilarMas() {
        return totalAlquiladas < MAX_PELICULAS_ALQUILADAS;
    }

    // Da de baja al cliente con la fecha de hoy
    public void darBaja() {
        this.fechaBaja = LocalDate.now();
    }

    // Mostrar la informacion general del cliente
    public void mostrarInfoCliente() {
        System.out.println("Numero de socio: " + numSocio);
        System.out.println("DNI: " + dni);
        System.out.println("Nombre: " + nombre);
        System.out.println("Direccion: " + direccion);
        System.out.println("Fecha de nacimiento: " + fechaNacimiento.format(FORMATO_FECHA));
        System.out.println("Fecha de baja: "
                + (fechaBaja == null ? "-" : fechaBaja.format(FORMATO_FECHA)));
        System.out.println("Peliculas alquiladas: " + totalAlquiladas
                + "/" + MAX_PELICULAS_ALQUILADAS);
        System.out.println("-------------------------");
    }

    // Mostrar las peliculas que tiene alquiladas el cliente
    public void mostrarPeliculasAlquiladas() {
        if (totalAlquiladas == 0) {
            System.out.println("El cliente " + nombre + " no tiene peliculas alquiladas.");
            return;
        }
        System.out.println("Peliculas alquiladas por " + nombre + ":");
        for (int i = 0; i < totalAlquiladas; i++) {
            peliculasAlquiladas[i].mostrarInfoPelicula();
        }
    }
}
