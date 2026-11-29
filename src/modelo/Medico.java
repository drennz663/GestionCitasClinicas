
package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Medico extends Persona {

    private int idMedico;
    private String cmp;
    private boolean activo = true;
    private List<Especialidad> especialidades;

    public Medico(String dni, String nombres, String apellidoPaterno, String apellidoMaterno, LocalDate fechaNacimiento,
            String sexo, String cmp) {
        super(dni, nombres, apellidoPaterno, apellidoMaterno, fechaNacimiento, sexo);
        setCmp(cmp);
        this.especialidades = new ArrayList<>();
    }

    public int getIdMedico() {
        return idMedico;
    }

    public void setIdMedico(int idMedico) {
        if (idMedico <= 0) {
            throw new IllegalArgumentException("ID de medico invalido");
        }
        this.idMedico = idMedico;
    }

    public String getCmp() {
        return cmp;
    }

    public void setCmp(String cmp) {
        if (cmp == null || cmp.isBlank()) {
            throw new IllegalArgumentException("CMP obligatorio");
        }
        this.cmp = cmp;
    }

    public List<Especialidad> getEspecialidades() {
        return List.copyOf(especialidades);
    }

    public void setEspecialidades(List<Especialidad> especialidades) {
        if (especialidades == null) {
            throw new IllegalArgumentException("La lista de especialidades no puede ser nula");
        }
        if (especialidades.contains(null)) {
            throw new IllegalArgumentException("La lista no puede contener especialidades nulas");
        }
        this.especialidades = new ArrayList<>(
                new java.util.LinkedHashSet<>(especialidades));
    }

    @Override
    public String mostrarInformacion() {
        StringBuilder reporte = new StringBuilder();
        reporte.append("REPORTE DE MEDICO\n");
        reporte.append("----------------------------------------\n");
        reporte.append(super.mostrarInformacion());
        reporte.append("\nEspecialidades: ");

        for (Especialidad e : getEspecialidades()) {
            reporte.append("\n - ").append(e.getDescripcion());
        }

        reporte.append("\nEstado: ").append(isActivo() ? "Activo" : "Inactivo");
        return reporte.toString();
    }

    public boolean isActivo() {
        return activo;
    }
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void agregarEspecialidad(Especialidad especialidad) {

        if (especialidad == null) {
            throw new IllegalArgumentException(
                    "Especialidad obligatoria");
        }

        for (Especialidad e : especialidades) {
            if (e.getIdEspecialidad() == especialidad.getIdEspecialidad()) {
                return;
            }
        }

        especialidades.add(especialidad);
    }

}
