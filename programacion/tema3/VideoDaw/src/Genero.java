public enum Genero {
    ACCION,
    AVENTURA,
    COMEDIA,
    DRAMA,
    TERROR,
    CIENCIA_FICCION,
    ANIMACION,
    ROMANCE,
    DOCUMENTAL;

    // Muestra todos los generos numerados (empezando en 1)
    public static void mostrarGeneros() {
        Genero[] generos = Genero.values();
        for (int i = 0; i < generos.length; i++) {
            System.out.println((i + 1) + ". " + generos[i]);
        }
    }
}
