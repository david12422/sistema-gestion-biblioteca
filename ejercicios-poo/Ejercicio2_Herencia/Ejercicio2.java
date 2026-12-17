
class Persona {
    protected String nombre;
    protected String documento;

    public Persona(String nombre, String documento) {
        this.nombre = nombre;
        this.documento = documento;
    }

    public void mostrarInformacion() {
        System.out.println("Nombre: " + nombre);
        System.out.println("Documento: " + documento);
    }
}

class Lector extends Persona {
    private String correo;

    public Lector(String nombre, String documento, String correo) {
        super(nombre, documento);
        this.correo = correo;
    }

    public void consultarLibros() {
        System.out.println(nombre + " puede consultar libros.");
    }

    @Override
    public void mostrarInformacion() {
        super.mostrarInformacion();
        System.out.println("Correo: " + correo);
        System.out.println("Rol: Lector");
    }
}

class Administrador extends Persona {
    private String cargo;

    public Administrador(String nombre, String documento, String cargo) {
        super(nombre, documento);
        this.cargo = cargo;
    }

    public void gestionarBiblioteca() {
        System.out.println(nombre + " administra la biblioteca.");
    }

    @Override
    public void mostrarInformacion() {
        super.mostrarInformacion();
        System.out.println("Cargo: " + cargo);
        System.out.println("Rol: Administrador");
    }
}

public class Ejercicio2 {
    public static void main(String[] args) {
        Lector lector = new Lector(
            "Carlos Pérez", "10203040", "carlos@gmail.com"
        );

        Administrador administrador = new Administrador(
            "Ana Gómez", "50607080", "Coordinadora"
        );

        lector.mostrarInformacion();
        lector.consultarLibros();

        System.out.println("----------------");

        administrador.mostrarInformacion();
        administrador.gestionarBiblioteca();
    }
}
