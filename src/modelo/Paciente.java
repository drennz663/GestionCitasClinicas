package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Paciente extends Persona {

    private int idPaciente;
    private String direccion;
    private String telefono;
    private String correo;
    private Seguro seguro;

    public Paciente(String dni, String nombres, String apellidoPaterno, String apellidoMaterno, LocalDate fechaNacimiento, String sexo, String direccion, String telefono, String correo, Seguro seguro) {
        super(dni, nombres, apellidoPaterno, apellidoMaterno, fechaNacimiento, sexo);
        setDireccion(direccion);
        setTelefono(telefono);
        setCorreo(correo);
        setSeguro(seguro);
    }

    public Paciente(){

    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        if (idPaciente <= 0) {
            throw new IllegalArgumentException("ID de paciente invalido");
        }
        this.idPaciente = idPaciente;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("Direccion obligatoria");
        }
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("Telefono obligatorio");
        }
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("Correo obligatorio");
        }
        this.correo = correo;
    }

    public Seguro getSeguro() {
        return seguro;
    }

    public void setSeguro(Seguro seguro) {
        if (seguro == null) {
            throw new IllegalArgumentException("Seguro obligatorio");
        }
        this.seguro = seguro;
    }

    public void actualizarDatos(String nuevaDireccion, Seguro nuevoSeguro) {
        if (nuevaDireccion != null && !nuevaDireccion.isBlank()) {
            setDireccion(nuevaDireccion);
        }

        if (nuevoSeguro != null) {
            setSeguro(nuevoSeguro);
        }
    }

    @Override
    public void mostrarInformacion() {
        System.out.println("\n======= DATOS DEL PACIENTE =======");
        super.mostrarInformacion();
        System.out.println("Direccion: " + getDireccion());
        System.out.println("Telefono: " + getTelefono());
        System.out.println("Correo: " + getCorreo());
        System.out.println("Seguro: " + getSeguro().getNombreSeguro());
        System.out.println("==================================");
    }
    
    public static Paciente obtenerPacientePorDNI(List<Paciente> pacientes, String dni) {
        for (Paciente p : pacientes) {
            if (p.getDni().equals(dni))
                return p;
        }
        return null;
    }
    

    public static void buscarPacientePorDNI(List<Paciente> pacientes, Scanner sc) {
        while (true) {
            System.out.print("\nIngrese DNI (0 para volver): ");
            String dni = sc.nextLine().trim();

            if (dni.equals("0"))
                return;

            if (!Persona.validarDNI(dni)) {
                System.out.println("El DNI debe tener 8 digitos");
                continue;
            }

            Paciente paciente = obtenerPacientePorDNI(pacientes, dni);

            if (paciente != null)
                paciente.mostrarInformacion();
            else
                System.out.println("Paciente no encontrado");
        }
    }

    
    public static List<Paciente> buscarPacientes(List<Paciente> pacientes, String texto) {
        List<Paciente> encontrados = new ArrayList<>();
        texto = texto.trim().toLowerCase();

        for (Paciente p : pacientes) {
            if (p.getDni().contains(texto) || p.getNombreCompleto().toLowerCase().contains(texto)) {
                encontrados.add(p);
            }
        }
        return encontrados;
    }

}
