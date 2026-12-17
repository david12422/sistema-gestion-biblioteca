
class Libro {
    private String titulo;
    private String autor;
    private int cantidadDisponible;

    public Libro(String titulo, String autor, int cantidadDisponible) {
        this.titulo = titulo;
        this.autor = autor;
        this.cantidadDisponible = cantidadDisponible;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void prestarLibro() {
        if (cantidadDisponible > 0) {
            cantidadDisponible--;
            System.out.println("Préstamo realizado correctamente.");
        } else {
            System.out.println("No hay ejemplares disponibles.");
        }
    }

    public void devolverLibro() {
        cantidadDisponible++;
        System.out.println("Libro devuelto correctamente.");
    }

    public void mostrarInformacion() {
        System.out.println("Título: " + titulo);
        System.out.println("Autor: " + autor);
        System.out.println("Disponibles: " + cantidadDisponible);
    }
}

public class Ejercicio1 {
    public static void main(String[] args) {
        Libro libro = new Libro("Cien años de soledad", "Gabriel García Márquez", 3);

        libro.mostrarInformacion();
        libro.prestarLibro();
        libro.mostrarInformacion();
        libro.devolverLibro();
        libro.mostrarInformacion();
    }
}
