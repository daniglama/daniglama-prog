import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Pelicula {

    private static int contador = 1;

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String cod;
    private String titulo;
    private Genero genero;
    private final LocalDate fechaRegistro;
    private LocalDate fechaBaja;
    private LocalDateTime fechaAlquiler;
    private boolean isAlquilada;

    // Constructor
    public Pelicula(String titulo, Genero genero) {

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El titulo es obligatorio");
        }

        if (genero == null) {
            throw new IllegalArgumentException("El genero es obligatorio");
        }

        // El codigo solo se genera si los datos son correctos
        this.cod = String.format("P-%04d", contador++);
        this.titulo = titulo.trim();
        this.genero = genero;
        this.fechaRegistro = LocalDate.now();
        this.fechaBaja = null;
        this.fechaAlquiler = null;
        this.isAlquilada = false;
    }

    // ===== Getters y setters =====

    public String getCod() {
        return cod;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El titulo es obligatorio");
        }
        this.titulo = titulo.trim();
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        if (genero == null) {
            throw new IllegalArgumentException("El genero es obligatorio");
        }
        this.genero = genero;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public LocalDateTime getFechaAlquiler() {
        return fechaAlquiler;
    }

    public boolean isAlquilada() {
        return isAlquilada;
    }

    public boolean isDadaDeBaja() {
        return fechaBaja != null;
    }

    // ===== Operaciones =====

    // Marca la pelicula como alquilada en este momento
    public void alquilar() {
        this.isAlquilada = true;
        this.fechaAlquiler = LocalDateTime.now();
    }

    // Marca la pelicula como disponible
    public void devolver() {
        this.isAlquilada = false;
        this.fechaAlquiler = null;
    }

    // Da de baja la pelicula con la fecha de hoy
    public void darBaja() {
        this.fechaBaja = LocalDate.now();
    }

    // Mostrar toda la informacion de la pelicula
    public void mostrarInfoPelicula() {
        System.out.println("Codigo: " + cod);
        System.out.println("Titulo: " + titulo);
        System.out.println("Genero: " + genero);
        System.out.println("Fecha de registro: " + fechaRegistro.format(FORMATO_FECHA));
        System.out.println("Fecha de baja: "
                + (fechaBaja == null ? "-" : fechaBaja.format(FORMATO_FECHA)));
        System.out.println("Alquilada: " + (isAlquilada ? "Si" : "No"));
        if (isAlquilada) {
            System.out.println("Fecha de alquiler: " + fechaAlquiler.format(FORMATO_FECHA_HORA));
        }
        System.out.println("-------------------------");
    }
}
