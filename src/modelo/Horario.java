package modelo;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class Horario {

    private int idHorario;
    private Medico medico;
    private Consultorio consultorio;
    private int diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;

    public Horario(Medico medico, Consultorio consultorio, int diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        setMedico(medico);
        setConsultorio(consultorio);
        setDiaSemana(diaSemana);
        setHoras(horaInicio, horaFin);
    }

    public int getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(int idHorario) {
        if (idHorario <= 0)
            throw new IllegalArgumentException("IdHorario invalido");

        this.idHorario = idHorario;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = Objects.requireNonNull(medico, "Medico obligatorio");
    }

    public Consultorio getConsultorio() {
        return consultorio;
    }

    public void setConsultorio(Consultorio consultorio) {
        this.consultorio = Objects.requireNonNull(consultorio, "Consultorio obligatorio");
    }

    public int getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(int diaSemana) {
        if (diaSemana < 1 || diaSemana > 7)
            throw new IllegalArgumentException("DiaSemana debe estar entre 1 y 7");

        this.diaSemana = diaSemana;
    }

    public String getNombreDia() {
        String[] dias = {"Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"};

        return dias[diaSemana - 1];
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoras(LocalTime horaInicio, LocalTime horaFin) {
        if (horaInicio == null || horaFin == null || !horaInicio.isBefore(horaFin)) {
            throw new IllegalArgumentException("Rango de horas invalido");
        }

        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    // ===== MÉTODOS DE Andy-web-lab =====

    public boolean seCruzaCon(Horario otro) {
        return medico == otro.medico
                && diaSemana == otro.diaSemana
                && horaInicio.isBefore(otro.horaFin)
                && horaFin.isAfter(otro.horaInicio);
    }

    // VALIDAR CRUCE CON OTROS HORARIOS
    public static boolean validarCruce(List<Horario> horarios, Horario actual, int dia, LocalTime inicio,
            LocalTime fin) {
        for (Horario h : horarios) {
            if (h != actual && h.getMedico().getDni().equals(actual.getMedico().getDni())
                    && h.getDiaSemana() == dia
                    && inicio.isBefore(h.getHoraFin())
                    && fin.isAfter(h.getHoraInicio())) {
                return true;
            }
        }
        return false;
    }

}