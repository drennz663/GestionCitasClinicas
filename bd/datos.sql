-- DATOS DE PRUEBA PARA ClinicaDB (16 tablas)
-- Ejecutar una sola vez, despues de crear las tablas.
-- Si ya existen los mismos DNI/CMP u otros datos de ejemplo, pueden producirse duplicados.
USE ClinicaDB;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;

-- 1. SEGURO (8)
INSERT INTO SEGURO (NombreSeguro) VALUES
('SIS Prueba'),('EsSalud Prueba'),('Rimac Prueba'),('Pacifico Prueba'),
('Mapfre Prueba'),('La Positiva Prueba'),('Sanitas Prueba'),('Particular Prueba');

-- 2. ESPECIALIDAD (10)
INSERT INTO ESPECIALIDAD (Descripcion) VALUES
('Cardiologia Prueba'),('Pediatria Prueba'),('Dermatologia Prueba'),('Neurologia Prueba'),
('Medicina General Prueba'),('Ginecologia Prueba'),('Traumatologia Prueba'),
('Oftalmologia Prueba'),('Endocrinologia Prueba'),('Otorrinolaringologia Prueba');

-- 3. PACIENTE (15), los seguros se identifican por nombre
INSERT INTO PACIENTE (DNI,Nombres,ApellidoPaterno,ApellidoMaterno,FechaNacimiento,Sexo,Direccion,Telefono,Correo,IdSeguro)
SELECT v.DNI,v.Nombres,v.Paterno,v.Materno,CONVERT(date,v.Nacimiento),v.Sexo,v.Direccion,v.Telefono,v.Correo,s.IdSeguro
FROM (VALUES
('71000001','Ana','Torres','Lopez','1995-03-15','F','Av. Los Olivos 120','900001001','ana.prueba@correo.test','SIS Prueba'),
('71000002','Luis','Ramirez','Diaz','1988-07-21','M','Jr. Junin 345','900001002','luis.prueba@correo.test','EsSalud Prueba'),
('71000003','Maria','Vargas','Rojas','2001-01-09','F','Av. Brasil 850','900001003','maria.prueba@correo.test','Rimac Prueba'),
('71000004','Pedro','Flores','Ruiz','1976-11-30','M','Av. Arequipa 940','900001004','pedro.prueba@correo.test','Pacifico Prueba'),
('71000005','Lucia','Castro','Mendoza','1999-05-08','F','Jr. Lima 221','900001005','lucia.prueba@correo.test','Mapfre Prueba'),
('71000006','Jorge','Sanchez','Paz','1991-12-13','M','Av. Grau 500','900001006','jorge.prueba@correo.test','La Positiva Prueba'),
('71000007','Rosa','Morales','Soto','1969-04-18','F','Calle Central 200','900001007','rosa.prueba@correo.test','Sanitas Prueba'),
('71000008','Diego','Navarro','Cruz','2003-09-27','M','Av. Universitaria 45','900001008','diego.prueba@correo.test','Particular Prueba'),
('71000009','Elena','Gutierrez','Leon','1982-02-16','F','Jr. Puno 320','900001009','elena.prueba@correo.test','SIS Prueba'),
('71000010','Raul','Paredes','Vega','1993-06-05','M','Av. La Marina 900','900001010','raul.prueba@correo.test','EsSalud Prueba'),
('71000011','Carmen','Quispe','Arias','1978-08-24','F','Av. Colonial 440','900001011','carmen.prueba@correo.test','Rimac Prueba'),
('71000012','Miguel','Herrera','Salas','1997-10-02','M','Jr. Tacna 18','900001012','miguel.prueba@correo.test','Pacifico Prueba'),
('71000013','Patricia','Campos','Reyes','1985-01-14','F','Av. Peru 718','900001013','patricia.prueba@correo.test','Mapfre Prueba'),
('71000014','Oscar','Medina','Silva','2000-12-01','M','Calle Las Flores 64','900001014','oscar.prueba@correo.test','Sanitas Prueba'),
('71000015','Valeria','Ortega','Nunez','1990-03-11','F','Av. Javier Prado 144','900001015','valeria.prueba@correo.test','Particular Prueba')
) v(DNI,Nombres,Paterno,Materno,Nacimiento,Sexo,Direccion,Telefono,Correo,Seguro)
INNER JOIN SEGURO s ON s.NombreSeguro=v.Seguro;

-- 4. MEDICO (10)
INSERT INTO MEDICO (DNI,Nombres,ApellidoPaterno,ApellidoMaterno,FechaNacimiento,Sexo,CMP,Activo) VALUES
('72000001','Carlos','Mendoza','Ruiz','1980-05-10','M','CMP-P001',1),
('72000002','Paola','Fernandez','Vega','1984-02-12','F','CMP-P002',1),
('72000003','Ricardo','Lopez','Castro','1979-07-03','M','CMP-P003',1),
('72000004','Diana','Salazar','Paz','1986-09-19','F','CMP-P004',1),
('72000005','Andres','Rojas','Leon','1981-04-28','M','CMP-P005',1),
('72000006','Sofia','Paredes','Diaz','1987-01-23','F','CMP-P006',1),
('72000007','Fernando','Cruz','Soto','1975-12-08','M','CMP-P007',1),
('72000008','Gabriela','Vera','Morales','1983-06-17','F','CMP-P008',1),
('72000009','Martin','Campos','Arias','1982-10-20','M','CMP-P009',1),
('72000010','Elisa','Navarro','Torres','1990-11-06','F','CMP-P010',0);

-- 5. MEDICO_ESPECIALIDAD (14)
INSERT INTO MEDICO_ESPECIALIDAD (IdMedico,IdEspecialidad)
SELECT m.IdMedico,e.IdEspecialidad
FROM (VALUES
('72000001','Cardiologia Prueba'),('72000001','Medicina General Prueba'),
('72000002','Pediatria Prueba'),('72000003','Dermatologia Prueba'),
('72000004','Neurologia Prueba'),('72000005','Medicina General Prueba'),
('72000006','Ginecologia Prueba'),('72000007','Traumatologia Prueba'),
('72000008','Oftalmologia Prueba'),('72000009','Endocrinologia Prueba'),
('72000010','Otorrinolaringologia Prueba'),('72000002','Medicina General Prueba'),
('72000007','Medicina General Prueba'),('72000009','Cardiologia Prueba')
) v(DNI,Especialidad)
INNER JOIN MEDICO m ON m.DNI=v.DNI
INNER JOIN ESPECIALIDAD e ON e.Descripcion=v.Especialidad;

-- 6. CONSULTORIO (8)
INSERT INTO CONSULTORIO (Nombre,Distrito,Direccion) VALUES
('Consultorio Prueba 101','San Isidro','Av. Arequipa 1250'),
('Consultorio Prueba 102','San Isidro','Av. Arequipa 1252'),
('Consultorio Prueba 103','Miraflores','Av. Larco 500'),
('Consultorio Prueba 104','Surco','Av. Benavides 100'),
('Consultorio Prueba 105','Lince','Jr. Risso 230'),
('Consultorio Prueba 106','Jesus Maria','Av. Brasil 450'),
('Consultorio Prueba 107','La Molina','Av. La Molina 120'),
('Consultorio Prueba 108','San Borja','Av. San Borja Norte 520');

-- 7. MEDICAMENTO (12)
INSERT INTO MEDICAMENTO (Descripcion) VALUES
('Paracetamol 500 mg Prueba'),('Ibuprofeno 400 mg Prueba'),
('Amoxicilina 500 mg Prueba'),('Loratadina 10 mg Prueba'),
('Omeprazol 20 mg Prueba'),('Losartan 50 mg Prueba'),
('Metformina 850 mg Prueba'),('Cetirizina 10 mg Prueba'),
('Salbutamol inhalador Prueba'),('Diclofenaco 50 mg Prueba'),
('Acido folico 5 mg Prueba'),('Vitamina D Prueba');

-- 8. HORARIO (10): dias 1=lunes, ... 5=viernes; sin cruces del mismo medico
INSERT INTO HORARIO (IdMedico,IdConsultorio,DiaSemana,HoraInicio,HoraFin)
SELECT m.IdMedico,c.IdConsultorio,v.Dia,CONVERT(time(0),v.Inicio),CONVERT(time(0),v.Fin)
FROM (VALUES
('72000001','Consultorio Prueba 101',1,'08:00','12:00'),
('72000002','Consultorio Prueba 102',2,'09:00','13:00'),
('72000003','Consultorio Prueba 103',3,'08:00','12:00'),
('72000004','Consultorio Prueba 104',4,'10:00','14:00'),
('72000005','Consultorio Prueba 105',5,'08:00','12:00'),
('72000006','Consultorio Prueba 106',1,'14:00','18:00'),
('72000007','Consultorio Prueba 107',2,'14:00','18:00'),
('72000008','Consultorio Prueba 108',3,'14:00','18:00'),
('72000009','Consultorio Prueba 101',4,'08:00','12:00'),
('72000010','Consultorio Prueba 102',5,'14:00','18:00')
) v(DNI,Consultorio,Dia,Inicio,Fin)
INNER JOIN MEDICO m ON m.DNI=v.DNI
INNER JOIN CONSULTORIO c ON c.Nombre=v.Consultorio;

-- 9. TURNO (30): fechas de ejemplo 30-nov-2026 lunes a 04-dic-2026 viernes
INSERT INTO TURNO (IdHorario,Fecha,HoraInicio,HoraFin,Estado)
SELECT h.IdHorario,CONVERT(date,v.Fecha),CONVERT(time(0),v.Inicio),CONVERT(time(0),v.Fin),v.Estado
FROM (VALUES
('72000001','2026-11-30','08:00','08:30','RESERVADO'),('72000001','2026-11-30','08:30','09:00','RESERVADO'),('72000001','2026-11-30','09:00','09:30','DISPONIBLE'),
('72000002','2026-12-01','09:00','09:30','RESERVADO'),('72000002','2026-12-01','09:30','10:00','RESERVADO'),('72000002','2026-12-01','10:00','10:30','DISPONIBLE'),
('72000003','2026-12-02','08:00','08:30','RESERVADO'),('72000003','2026-12-02','08:30','09:00','RESERVADO'),('72000003','2026-12-02','09:00','09:30','BLOQUEADO'),
('72000004','2026-12-03','10:00','10:30','RESERVADO'),('72000004','2026-12-03','10:30','11:00','RESERVADO'),('72000004','2026-12-03','11:00','11:30','DISPONIBLE'),
('72000005','2026-12-04','08:00','08:30','RESERVADO'),('72000005','2026-12-04','08:30','09:00','RESERVADO'),('72000005','2026-12-04','09:00','09:30','DISPONIBLE'),
('72000006','2026-11-30','14:00','14:30','RESERVADO'),('72000006','2026-11-30','14:30','15:00','RESERVADO'),('72000006','2026-11-30','15:00','15:30','DISPONIBLE'),
('72000007','2026-12-01','14:00','14:30','RESERVADO'),('72000007','2026-12-01','14:30','15:00','RESERVADO'),('72000007','2026-12-01','15:00','15:30','DISPONIBLE'),
('72000008','2026-12-02','14:00','14:30','RESERVADO'),('72000008','2026-12-02','14:30','15:00','RESERVADO'),('72000008','2026-12-02','15:00','15:30','BLOQUEADO'),
('72000009','2026-12-03','08:00','08:30','RESERVADO'),('72000009','2026-12-03','08:30','09:00','RESERVADO'),('72000009','2026-12-03','09:00','09:30','DISPONIBLE'),
('72000010','2026-12-04','14:00','14:30','RESERVADO'),('72000010','2026-12-04','14:30','15:00','DISPONIBLE'),('72000010','2026-12-04','15:00','15:30','BLOQUEADO')
) v(DNI,Fecha,Inicio,Fin,Estado)
INNER JOIN MEDICO m ON m.DNI=v.DNI
INNER JOIN HORARIO h ON h.IdMedico=m.IdMedico AND h.DiaSemana=((DATEDIFF(day,'19000101',CONVERT(date,v.Fecha)) % 7 + 7) % 7)+1
    AND h.HoraInicio<=CONVERT(time(0),v.Inicio) AND h.HoraFin>=CONVERT(time(0),v.Fin);

-- 10. CITA (18): turnos ocupados en el mismo orden, algunos pacientes con varias citas
INSERT INTO CITA (IdPaciente,IdTurno,Estado,MotivoCancelacion)
SELECT p.IdPaciente,t.IdTurno,v.Estado,NULL
FROM (VALUES
('71000001','72000001','2026-11-30','08:00','PROGRAMADA'),
('71000002','72000001','2026-11-30','08:30','CONFIRMADA'),
('71000003','72000002','2026-12-01','09:00','PROGRAMADA'),
('71000004','72000002','2026-12-01','09:30','CONFIRMADA'),
('71000005','72000003','2026-12-02','08:00','PROGRAMADA'),
('71000006','72000003','2026-12-02','08:30','CONFIRMADA'),
('71000007','72000004','2026-12-03','10:00','PROGRAMADA'),
('71000008','72000004','2026-12-03','10:30','CONFIRMADA'),
('71000009','72000005','2026-12-04','08:00','PROGRAMADA'),
('71000010','72000005','2026-12-04','08:30','CONFIRMADA'),
('71000011','72000006','2026-11-30','14:00','PROGRAMADA'),
('71000012','72000006','2026-11-30','14:30','CONFIRMADA'),
('71000013','72000007','2026-12-01','14:00','PROGRAMADA'),
('71000014','72000007','2026-12-01','14:30','CONFIRMADA'),
('71000015','72000008','2026-12-02','14:00','PROGRAMADA'),
('71000001','72000008','2026-12-02','14:30','CONFIRMADA'),
('71000002','72000009','2026-12-03','08:00','PROGRAMADA'),
('71000003','72000009','2026-12-03','08:30','CONFIRMADA')
) v(PacienteDNI,MedicoDNI,Fecha,Inicio,Estado)
JOIN PACIENTE p ON p.DNI=v.PacienteDNI
JOIN MEDICO m ON m.DNI=v.MedicoDNI
JOIN HORARIO h ON h.IdMedico=m.IdMedico
JOIN TURNO t ON t.IdHorario=h.IdHorario AND t.Fecha=CONVERT(date,v.Fecha) AND t.HoraInicio=CONVERT(time(0),v.Inicio);

-- 11. ATENCION (8) - atenciones demostrativas asociadas a citas confirmadas/programadas
-- En un sistema real solo se deben registrar cuando la cita haya sido atendida.
INSERT INTO ATENCION (IdCita,FechaAtencion,Motivo)
SELECT c.IdCita,CONVERT(date,v.Fecha),v.Motivo
FROM (VALUES
('71000001','72000001','2026-11-30','08:00','Control cardiologico de prueba'),
('71000003','72000002','2026-12-01','09:00','Control pediatrico de prueba'),
('71000005','72000003','2026-12-02','08:00','Revision dermatologica de prueba'),
('71000007','72000004','2026-12-03','10:00','Evaluacion neurologica de prueba'),
('71000009','72000005','2026-12-04','08:00','Consulta general de prueba'),
('71000011','72000006','2026-11-30','14:00','Control ginecologico de prueba'),
('71000013','72000007','2026-12-01','14:00','Evaluacion traumatologica de prueba'),
('71000015','72000008','2026-12-02','14:00','Control oftalmologico de prueba')
) v(PacienteDNI,MedicoDNI,Fecha,Inicio,Motivo)
JOIN PACIENTE p ON p.DNI=v.PacienteDNI
JOIN MEDICO m ON m.DNI=v.MedicoDNI
JOIN HORARIO h ON h.IdMedico=m.IdMedico
JOIN TURNO t ON t.IdHorario=h.IdHorario AND t.Fecha=CONVERT(date,v.Fecha) AND t.HoraInicio=CONVERT(time(0),v.Inicio)
JOIN CITA c ON c.IdPaciente=p.IdPaciente AND c.IdTurno=t.IdTurno;

-- 12. HISTORIAL_CLINICO (15), uno por paciente
INSERT INTO HISTORIAL_CLINICO (IdPaciente,FechaCreacion,Antecedentes,TipoSangre)
SELECT p.IdPaciente,'2026-11-25',v.Antecedentes,v.Sangre
FROM (VALUES
('71000001','Sin antecedentes relevantes','O+'),('71000002','Alergia estacional','A+'),
('71000003','Antecedente de asma','B+'),('71000004','Hipertension familiar','O-'),
('71000005','Sin antecedentes relevantes','A-'),('71000006','Migrañas ocasionales','AB+'),
('71000007','Diabetes familiar','O+'),('71000008','Sin antecedentes relevantes','B-'),
('71000009','Intolerancia a la lactosa','A+'),('71000010','Cirugia previa','O+'),
('71000011','Sin antecedentes relevantes','AB-'),('71000012','Alergia al polvo','O-'),
('71000013','Hipertension controlada','B+'),('71000014','Sin antecedentes relevantes','A+'),
('71000015','Antecedentes de anemia','O+')
) v(DNI,Antecedentes,Sangre)
JOIN PACIENTE p ON p.DNI=v.DNI;

-- 13. DIAGNOSTICO (10)
INSERT INTO DIAGNOSTICO (Descripcion,TipoDiagnostico) VALUES
('Control preventivo cardiologico Prueba','PRESUNTIVO'),
('Infeccion respiratoria leve Prueba','DEFINITIVO'),
('Dermatitis de contacto Prueba','DEFINITIVO'),
('Cefalea tensional Prueba','PRESUNTIVO'),
('Chequeo general sin hallazgos Prueba','DEFINITIVO'),
('Control preventivo ginecologico Prueba','PRESUNTIVO'),
('Dolor lumbar mecanico Prueba','DEFINITIVO'),
('Fatiga visual Prueba','PRESUNTIVO'),
('Hipertension arterial Prueba','DEFINITIVO'),
('Rinitis alergica Prueba','DEFINITIVO');

-- 14. ATENCION_DIAGNOSTICO (10)
INSERT INTO ATENCION_DIAGNOSTICO (IdAtencion,IdDiagnostico)
SELECT a.IdAtencion,d.IdDiagnostico
FROM (VALUES
('71000001','72000001','2026-11-30','08:00','Control preventivo cardiologico Prueba'),
('71000001','72000001','2026-11-30','08:00','Hipertension arterial Prueba'),
('71000003','72000002','2026-12-01','09:00','Infeccion respiratoria leve Prueba'),
('71000005','72000003','2026-12-02','08:00','Dermatitis de contacto Prueba'),
('71000007','72000004','2026-12-03','10:00','Cefalea tensional Prueba'),
('71000009','72000005','2026-12-04','08:00','Chequeo general sin hallazgos Prueba'),
('71000011','72000006','2026-11-30','14:00','Control preventivo ginecologico Prueba'),
('71000013','72000007','2026-12-01','14:00','Dolor lumbar mecanico Prueba'),
('71000015','72000008','2026-12-02','14:00','Fatiga visual Prueba'),
('71000015','72000008','2026-12-02','14:00','Rinitis alergica Prueba')
) v(PacienteDNI,MedicoDNI,Fecha,Inicio,Diagnostico)
JOIN PACIENTE p ON p.DNI=v.PacienteDNI
JOIN MEDICO m ON m.DNI=v.MedicoDNI
JOIN HORARIO h ON h.IdMedico=m.IdMedico
JOIN TURNO t ON t.IdHorario=h.IdHorario AND t.Fecha=CONVERT(date,v.Fecha) AND t.HoraInicio=CONVERT(time(0),v.Inicio)
JOIN CITA c ON c.IdPaciente=p.IdPaciente AND c.IdTurno=t.IdTurno
JOIN ATENCION a ON a.IdCita=c.IdCita
JOIN DIAGNOSTICO d ON d.Descripcion=v.Diagnostico;

-- 15. RECETA (8)
INSERT INTO RECETA (IdAtencion,FechaReceta)
SELECT a.IdAtencion,CONVERT(date,v.Fecha)
FROM (VALUES
('71000001','72000001','2026-11-30','08:00'),
('71000003','72000002','2026-12-01','09:00'),
('71000005','72000003','2026-12-02','08:00'),
('71000007','72000004','2026-12-03','10:00'),
('71000009','72000005','2026-12-04','08:00'),
('71000011','72000006','2026-11-30','14:00'),
('71000013','72000007','2026-12-01','14:00'),
('71000015','72000008','2026-12-02','14:00')
) v(PacienteDNI,MedicoDNI,Fecha,Inicio)
JOIN PACIENTE p ON p.DNI=v.PacienteDNI
JOIN MEDICO m ON m.DNI=v.MedicoDNI
JOIN HORARIO h ON h.IdMedico=m.IdMedico
JOIN TURNO t ON t.IdHorario=h.IdHorario AND t.Fecha=CONVERT(date,v.Fecha) AND t.HoraInicio=CONVERT(time(0),v.Inicio)
JOIN CITA c ON c.IdPaciente=p.IdPaciente AND c.IdTurno=t.IdTurno
JOIN ATENCION a ON a.IdCita=c.IdCita;

-- 16. DETALLE_RECETA (16), dos medicamentos por receta
INSERT INTO DETALLE_RECETA (IdReceta,IdMedicamento,Dosis,Frecuencia,Duracion)
SELECT r.IdReceta,md.IdMedicamento,v.Dosis,v.Frecuencia,v.Duracion
FROM (VALUES
('71000001','72000001','2026-11-30','08:00','Losartan 50 mg Prueba','1 tableta','Cada 24 horas',7),
('71000001','72000001','2026-11-30','08:00','Vitamina D Prueba','1 capsula','Cada 24 horas',7),
('71000003','72000002','2026-12-01','09:00','Paracetamol 500 mg Prueba','1 tableta','Cada 8 horas',3),
('71000003','72000002','2026-12-01','09:00','Loratadina 10 mg Prueba','1 tableta','Cada 24 horas',5),
('71000005','72000003','2026-12-02','08:00','Cetirizina 10 mg Prueba','1 tableta','Cada 24 horas',5),
('71000005','72000003','2026-12-02','08:00','Ibuprofeno 400 mg Prueba','1 tableta','Cada 12 horas',3),
('71000007','72000004','2026-12-03','10:00','Paracetamol 500 mg Prueba','1 tableta','Cada 8 horas',3),
('71000007','72000004','2026-12-03','10:00','Omeprazol 20 mg Prueba','1 capsula','Cada 24 horas',5),
('71000009','72000005','2026-12-04','08:00','Vitamina D Prueba','1 capsula','Cada 24 horas',10),
('71000009','72000005','2026-12-04','08:00','Metformina 850 mg Prueba','1 tableta','Cada 24 horas',10),
('71000011','72000006','2026-11-30','14:00','Acido folico 5 mg Prueba','1 tableta','Cada 24 horas',10),
('71000011','72000006','2026-11-30','14:00','Vitamina D Prueba','1 capsula','Cada 24 horas',10),
('71000013','72000007','2026-12-01','14:00','Diclofenaco 50 mg Prueba','1 tableta','Cada 12 horas',5),
('71000013','72000007','2026-12-01','14:00','Omeprazol 20 mg Prueba','1 capsula','Cada 24 horas',5),
('71000015','72000008','2026-12-02','14:00','Loratadina 10 mg Prueba','1 tableta','Cada 24 horas',7),
('71000015','72000008','2026-12-02','14:00','Cetirizina 10 mg Prueba','1 tableta','Cada 24 horas',7)
) v(PacienteDNI,MedicoDNI,Fecha,Inicio,Medicamento,Dosis,Frecuencia,Duracion)
JOIN PACIENTE p ON p.DNI=v.PacienteDNI
JOIN MEDICO m ON m.DNI=v.MedicoDNI
JOIN HORARIO h ON h.IdMedico=m.IdMedico
JOIN TURNO t ON t.IdHorario=h.IdHorario AND t.Fecha=CONVERT(date,v.Fecha) AND t.HoraInicio=CONVERT(time(0),v.Inicio)
JOIN CITA c ON c.IdPaciente=p.IdPaciente AND c.IdTurno=t.IdTurno
JOIN ATENCION a ON a.IdCita=c.IdCita
JOIN RECETA r ON r.IdAtencion=a.IdAtencion AND r.FechaReceta=CONVERT(date,v.Fecha)
JOIN MEDICAMENTO md ON md.Descripcion=v.Medicamento;

COMMIT TRANSACTION;
GO

-- Comprobar cantidades
SELECT 'SEGURO' AS Tabla,COUNT(*) AS Registros FROM SEGURO UNION ALL
SELECT 'ESPECIALIDAD',COUNT(*) FROM ESPECIALIDAD UNION ALL
SELECT 'PACIENTE',COUNT(*) FROM PACIENTE UNION ALL
SELECT 'MEDICO',COUNT(*) FROM MEDICO UNION ALL
SELECT 'MEDICO_ESPECIALIDAD',COUNT(*) FROM MEDICO_ESPECIALIDAD UNION ALL
SELECT 'CONSULTORIO',COUNT(*) FROM CONSULTORIO UNION ALL
SELECT 'MEDICAMENTO',COUNT(*) FROM MEDICAMENTO UNION ALL
SELECT 'HORARIO',COUNT(*) FROM HORARIO UNION ALL
SELECT 'TURNO',COUNT(*) FROM TURNO UNION ALL
SELECT 'CITA',COUNT(*) FROM CITA UNION ALL
SELECT 'ATENCION',COUNT(*) FROM ATENCION UNION ALL
SELECT 'HISTORIAL_CLINICO',COUNT(*) FROM HISTORIAL_CLINICO UNION ALL
SELECT 'DIAGNOSTICO',COUNT(*) FROM DIAGNOSTICO UNION ALL
SELECT 'ATENCION_DIAGNOSTICO',COUNT(*) FROM ATENCION_DIAGNOSTICO UNION ALL
SELECT 'RECETA',COUNT(*) FROM RECETA UNION ALL
SELECT 'DETALLE_RECETA',COUNT(*) FROM DETALLE_RECETA;
GO
