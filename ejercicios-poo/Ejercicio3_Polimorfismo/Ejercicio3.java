
abstract class Usuario {
    protected String nombre;

    public Usuario(String nombre) {
        this.nombre = nombre;
    }

    public abstract void realizarActividad();
}

class Lector extends Usuario {
    public Lector(String nombre) {
        super(nombre);
    }

    @Override
    public void realizarActividad() {
        System.out.println(nombre + " está consultando libros.");
    }
}

class Administrador extends Usuario {
    public Administrador(String nombre) {
        super(nombre);
    }

    @Override
    public void realizarActividad() {
        System.out.println(nombre + " está gestionando los préstamos.");
    }
}

public class Ejercicio3 {
    public static void main(String[] args) {
        Usuario usuario1 = new Lector("Carlos");
        Usuario usuario2 = new Administrador("Ana");

        Usuario[] usuarios = {usuario1, usuario2};

        for (Usuario usuario : usuarios) {
            usuario.realizarActividad();
        }
    }
}
