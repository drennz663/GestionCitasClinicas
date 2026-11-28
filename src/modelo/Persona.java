
package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import interfaces.Consultable;

public abstract class Persona implements Consultable{

    private String dni;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private LocalDate fechaNacimiento;
    private String sexo;

    public Persona(String dni, String nombres, String apellidoPaterno, String apellidoMaterno, LocalDate fechaNacimiento, String sexo) {
        setDni(dni);
        setNombres(nombres);
        setApellidoPaterno(apellidoPaterno);
        setApellidoMaterno(apellidoMaterno);
        setFechaNacimiento(fechaNacimiento);
        setSexo(sexo);
    }

    public Persona(){

    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        if (!validarDNI(dni)) {
            throw new IllegalArgumentException("El DNI debe tener 8 digitos");
        }
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        if (nombres == null || nombres.isBlank()) {
            throw new IllegalArgumentException("Nombres obligatorios");
        }
        this.nombres = nombres;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        if (apellidoPaterno == null ||
            apellidoPaterno.isBlank()) {
            throw new IllegalArgumentException("Apellido paterno obligatorio");
        }
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        if (apellidoMaterno == null || apellidoMaterno.isBlank()) {
            throw new IllegalArgumentException("Apellido materno obligatorio");
        }
        this.apellidoMaterno = apellidoMaterno;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Fecha de nacimiento invalida");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        if (sexo == null ||
            (!sexo.equalsIgnoreCase("M") &&
             !sexo.equalsIgnoreCase("F"))) {
            throw new IllegalArgumentException("Sexo debe ser M o F");
        }
        this.sexo = sexo.toUpperCase();
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidoPaterno + " " + apellidoMaterno;
    }

    @Override
    public void mostrarInformacion() {
        System.out.println("DNI: " + getDni());
        System.out.println("Nombre Completo: " + getNombreCompleto());
        System.out.println("Fecha de Nacimiento: " + getFechaNacimiento());
        System.out.println("Sexo: " + getSexo());
    }
    
    public static <T extends Persona> List<T> buscarPersonas(List<T> personas, String texto) {
        List<T> resultado = new ArrayList<>();

        for (T p : personas) {
            if (p.getDni().contains(texto) || p.getNombreCompleto().toLowerCase().contains(texto.toLowerCase())) {
                resultado.add(p);
            }
        }
        return resultado;
    }
    
    public static boolean validarDNI(String dni) {
        return dni != null && dni.matches("\\d{8}");
    }
}
