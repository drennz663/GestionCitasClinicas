package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Cita {

    private int idCita;
    private Paciente paciente;
    private Turno turno;
    private String estado;

    public Cita(Paciente paciente, Turno turno, String estado) {
        setPaciente(paciente);
        setTurno(turno);
        setEstado(estado);
    }


    public int getIdCita() {
        return idCita;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public Turno getTurno() {
        return turno;
    }

    public String getEstado() {
        return estado;
    }

    public Medico getMedico() {
        return turno.getHorario().getMedico();
    }

    public Consultorio getConsultorio() {
        return turno.getHorario().getConsultorio();
    }

    public LocalDate getFecha() {
        return turno.getFecha();
    }

    public LocalTime getHora() {
        return turno.getHoraInicio();
    }


    public void setIdCita(int idCita) {
        if (idCita <= 0) {
            throw new IllegalArgumentException("ID de cita invalido");
        }
        this.idCita = idCita;
    }

    public void setPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("Paciente obligatorio");
        }
        this.paciente = paciente;
    }

    public void setTurno(Turno turno) {
        if (turno == null) {
            throw new IllegalArgumentException("Turno obligatorio");
        }
        this.turno = turno;
    }

    public void setEstado(String estado) {
        if (estado == null ||
                (!estado.equals("PROGRAMADA") &&
                        !estado.equals("CONFIRMADA") &&
                        !estado.equals("ATENDIDA") &&
                        !estado.equals("CANCELADA") &&
                        !estado.equals("NO ASISTIO"))) {

            throw new IllegalArgumentException("Estado de cita invalido");
        }

        this.estado = estado;
    }

    public static List<Cita> filtrarPorEstado(List<Cita> citas, String estado) {
        List<Cita> resultado = new ArrayList<>();

        for (Cita c : citas) {
            if (estado.equals("TODOS") || c.getEstado().equals(estado)) {
                resultado.add(c);
            }
        }

        return resultado;
    }

    // VALIDAR SI EL MEDICO YA TIENE UNA CITA - RF-17
	public static boolean tieneCita(List<Cita> citas, Turno turno, int idCitaActual) {
		for (Cita c : citas) {
			if (c.getIdCita() != idCitaActual
					&& (c.getEstado().equals("PROGRAMADA") || c.getEstado().equals("CONFIRMADA"))
					&& c.getMedico().getIdMedico() == turno.getHorario().getMedico().getIdMedico()
					&& c.getFecha().equals(turno.getFecha())
					&& turno.getHoraInicio().isBefore(c.getTurno().getHoraFin())
					&& turno.getHoraFin().isAfter(c.getHora())) {
				return true;
			}
		}
		return false;
	}

    public static void consultarPorPaciente(List<Cita> citas, Scanner sc) {
        System.out.print("DNI del paciente: ");
        String dni = sc.nextLine().trim();

        boolean encontrada = false;
        for (Cita c : citas) {
            if (c.getPaciente().getDni().equals(dni)) {
                System.out.println("Cita " + c.getIdCita()
                        + " | " + c.getFecha() + " " + c.getHora()
                        + " | Medico: " + c.getMedico().getNombreCompleto()
                        + " | Consultorio: " + c.getConsultorio().getNombre()
                        + " | Estado: " + c.getEstado());
                encontrada = true;
            }
        }

        if (!encontrada) {
            System.out.println("No hay citas para ese paciente");
        }
    }

}