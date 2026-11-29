
USE ClinicaDB;
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRAN;


-- 1. CATALOGOS
    INSERT INTO SEGURO (NombreSeguro)
    SELECT x.Nombre FROM (VALUES
        ('SIS'),
        ('EsSalud'),
        ('Rimac Salud'),
        ('Pacifico Salud'),
        ('Mapfre Salud')
    ) x(Nombre)
    WHERE NOT EXISTS (SELECT 1 FROM SEGURO s WHERE s.NombreSeguro = x.Nombre);

    INSERT INTO ESPECIALIDAD (Descripcion)
    SELECT x.Descripcion FROM (VALUES
        ('Medicina General'),
        ('Cardiologia'),
        ('Pediatria'),
        ('Dermatologia'),
        ('Neurologia'),
        ('Ginecologia'),
        ('Traumatologia'),
        ('Oftalmologia'),
        ('Otorrinolaringologia'),
        ('Endocrinologia'),
        ('Gastroenterologia'),
        ('Neumologia'),
        ('Urologia'),
        ('Psiquiatria'),
        ('Reumatologia'),
        ('Medicina Interna')
    ) x(Descripcion)
    WHERE NOT EXISTS (SELECT 1 FROM ESPECIALIDAD e WHERE e.Descripcion = x.Descripcion);

    INSERT INTO DIAGNOSTICO (Descripcion, TipoDiagnostico)
    SELECT x.Descripcion, x.Tipo FROM (VALUES
        ('Hipertension arterial', 'DEFINITIVO'),
        ('Diabetes mellitus tipo 2', 'DEFINITIVO'),
        ('Infeccion respiratoria alta', 'PRESUNTIVO'),
        ('Faringitis aguda', 'DEFINITIVO'),
        ('Gastritis', 'PRESUNTIVO'),
        ('Cefalea tensional', 'PRESUNTIVO'),
        ('Migrana', 'DEFINITIVO'),
        ('Lumbalgia', 'DEFINITIVO'),
        ('Dermatitis atopica', 'DEFINITIVO'),
        ('Rinitis alergica', 'DEFINITIVO'),
        ('Asma bronquial', 'DEFINITIVO'),
        ('Otitis media', 'PRESUNTIVO'),
        ('Conjuntivitis', 'PRESUNTIVO'),
        ('Anemia ferropenica', 'DEFINITIVO'),
        ('Hipotiroidismo', 'DEFINITIVO'),
        ('Hiperlipidemia', 'DEFINITIVO'),
        ('Infeccion urinaria', 'PRESUNTIVO'),
        ('Gastroenteritis', 'PRESUNTIVO'),
        ('Artrosis de rodilla', 'DEFINITIVO'),
        ('Dolor abdominal', 'PRESUNTIVO'),
        ('Fiebre no especificada', 'PRESUNTIVO'),
        ('Insomnio', 'PRESUNTIVO'),
        ('Ansiedad', 'PRESUNTIVO'),
        ('Dermatomicosis', 'DEFINITIVO'),
        ('Bronquitis aguda', 'PRESUNTIVO'),
        ('Esguince de tobillo', 'DEFINITIVO'),
        ('Estreñimiento', 'PRESUNTIVO'),
        ('Sinusitis aguda', 'PRESUNTIVO'),
        ('Vertigo periferico', 'PRESUNTIVO'),
        ('Obesidad', 'DEFINITIVO')
    ) x(Descripcion, Tipo)
    WHERE NOT EXISTS (SELECT 1 FROM DIAGNOSTICO d WHERE d.Descripcion = x.Descripcion AND d.TipoDiagnostico = x.Tipo);

    INSERT INTO MEDICAMENTO (Descripcion)
    SELECT x.Descripcion FROM (VALUES
        ('Paracetamol 500 mg'),
        ('Ibuprofeno 400 mg'),
        ('Amoxicilina 500 mg'),
        ('Loratadina 10 mg'),
        ('Omeprazol 20 mg'),
        ('Metformina 850 mg'),
        ('Losartan 50 mg'),
        ('Enalapril 10 mg'),
        ('Azitromicina 500 mg'),
        ('Ciprofloxacino 500 mg'),
        ('Naproxeno 550 mg'),
        ('Diclofenaco 50 mg'),
        ('Salbutamol inhalador'),
        ('Cetirizina 10 mg'),
        ('Levotiroxina 50 mcg'),
        ('Atorvastatina 20 mg'),
        ('Acido folico 5 mg'),
        ('Sulfato ferroso 300 mg'),
        ('Dextrometorfano jarabe'),
        ('Ambroxol jarabe'),
        ('Clotrimazol crema'),
        ('Hidrocortisona crema'),
        ('Metoclopramida 10 mg'),
        ('Domperidona 10 mg'),
        ('Ranitidina 150 mg'),
        ('Pantoprazol 40 mg'),
        ('Amoxicilina clavulanato 875/125 mg'),
        ('Prednisona 20 mg'),
        ('Budesonida inhalador'),
        ('Fluticasona nasal'),
        ('Amlodipino 5 mg'),
        ('Hidroclorotiazida 25 mg'),
        ('Tramadol 50 mg'),
        ('Ketorolaco 10 mg'),
        ('Aciclovir 400 mg'),
        ('Fluconazol 150 mg'),
        ('Mupirocina pomada'),
        ('Sales de rehidratacion oral'),
        ('Vitamina D 1000 UI'),
        ('Complejo B')
    ) x(Descripcion)
    WHERE NOT EXISTS (SELECT 1 FROM MEDICAMENTO m WHERE m.Descripcion = x.Descripcion);


-- 2. SECUENCIA DE 1 A 1000
    SELECT TOP (1000) ROW_NUMBER() OVER (ORDER BY a.object_id, b.object_id) AS n
    INTO #N FROM sys.all_objects a CROSS JOIN sys.all_objects b;

    -- 3. SOLO COMPLETAR HASTA 4 CONSULTORIOS (NUNCA BORRAR EXISTENTES)
    INSERT INTO CONSULTORIO (Nombre, Distrito, Direccion)
    SELECT x.Nombre, x.Distrito, x.Direccion
    FROM (VALUES
        (1, 'Consultorio de Medicina General', 'Santa Anita', 'Av. Los Ficus 101'),
        (2, 'Consultorio de Especialidades', 'Ate', 'Av. Separadora Industrial 202'),
        (3, 'Consultorio Pediatrico', 'La Molina', 'Av. La Molina 303'),
        (4, 'Consultorio de Control', 'San Borja', 'Av. San Luis 404')
    ) x(n, Nombre, Distrito, Direccion)
    WHERE x.n > (SELECT COUNT(*) FROM CONSULTORIO);

    SELECT IdConsultorio, ROW_NUMBER() OVER (ORDER BY IdConsultorio) AS rn
    INTO #Cli FROM (SELECT TOP (4) IdConsultorio FROM CONSULTORIO ORDER BY IdConsultorio) c;

    IF (SELECT COUNT(*) FROM #Cli) < 4
        RAISERROR('Se requieren cuatro consultorios para generar horarios.', 16, 1);


-- 4. NOMBRES Y APELLIDOS DE PRUEBA
SELECT Nombre, ROW_NUMBER() OVER (ORDER BY Ord) AS rn
INTO #Nombres
FROM (VALUES
    (1, 'Luis'), (2, 'Ana'), (3, 'Carlos'), (4, 'Maria'),
    (5, 'Jorge'), (6, 'Rosa'), (7, 'Miguel'), (8, 'Carmen'),
    (9, 'Jose'), (10, 'Lucia'), (11, 'Pedro'), (12, 'Elena'),
    (13, 'Daniel'), (14, 'Patricia'), (15, 'Ricardo'), (16, 'Gabriela'),
    (17, 'Fernando'), (18, 'Andrea'), (19, 'Alberto'), (20, 'Sofia'),
    (21, 'Diego'), (22, 'Valeria'), (23, 'Sebastian'), (24, 'Camila'),
    (25, 'Alejandro'), (26, 'Daniela'), (27, 'Eduardo'), (28, 'Claudia'),
    (29, 'Francisco'), (30, 'Paola'), (31, 'Roberto'), (32, 'Natalia'),
    (33, 'Manuel'), (34, 'Fiorella'), (35, 'Victor'), (36, 'Mariana'),
    (37, 'Oscar'), (38, 'Renata'), (39, 'Raul'), (40, 'Milagros'),
    (41, 'Hector'), (42, 'Katherine'), (43, 'Julio'), (44, 'Diana'),
    (45, 'Enrique'), (46, 'Adriana'), (47, 'Martin'), (48, 'Carolina'),
    (49, 'Ivan'), (50, 'Brenda'), (51, 'Cristian'), (52, 'Leslie'),
    (53, 'Angel'), (54, 'Estefany'), (55, 'Kevin'), (56, 'Ximena'),
    (57, 'Anthony'), (58, 'Kiara'), (59, 'Bruno'), (60, 'Alessandra')
) x(Ord, Nombre);

SELECT Apellido, ROW_NUMBER() OVER (ORDER BY Ord) AS rn
INTO #Apellidos
FROM (VALUES
    (1, 'Garcia'), (2, 'Flores'), (3, 'Torres'), (4, 'Rojas'),
    (5, 'Mendoza'), (6, 'Quispe'), (7, 'Castillo'), (8, 'Vargas'),
    (9, 'Sanchez'), (10, 'Ramirez'), (11, 'Lopez'), (12, 'Diaz'),
    (13, 'Paredes'), (14, 'Chavez'), (15, 'Reyes'), (16, 'Salazar'),
    (17, 'Huaman'), (18, 'Cruz'), (19, 'Navarro'), (20, 'Ortiz'),
    (21, 'Gonzales'), (22, 'Rodriguez'), (23, 'Fernandez'), (24, 'Gutierrez'),
    (25, 'Romero'), (26, 'Medina'), (27, 'Aguilar'), (28, 'Morales'),
    (29, 'Herrera'), (30, 'Ramos'), (31, 'Vega'), (32, 'Silva'),
    (33, 'Campos'), (34, 'Delgado'), (35, 'Espinoza'), (36, 'Valdez'),
    (37, 'Palacios'), (38, 'Carrasco'), (39, 'Cordova'), (40, 'Acosta'),
    (41, 'Benavides'), (42, 'Calderon'), (43, 'Cabrera'), (44, 'Escobar'),
    (45, 'Fuentes'), (46, 'Guerrero'), (47, 'Hernandez'), (48, 'Ibarra'),
    (49, 'Jimenez'), (50, 'Leon'), (51, 'Maldonado'), (52, 'Mejia'),
    (53, 'Montoya'), (54, 'Nuñez'), (55, 'Ochoa'), (56, 'Peña'),
    (57, 'Rivera'), (58, 'Soto'), (59, 'Tapia'), (60, 'Zambrano')
) x(Ord, Apellido);

SELECT IdSeguro, ROW_NUMBER() OVER (ORDER BY IdSeguro) AS rn
INTO #Seg
FROM SEGURO;

    -- 200 PACIENTES
    INSERT INTO PACIENTE (DNI, Nombres, ApellidoPaterno, ApellidoMaterno,
                          FechaNacimiento, Sexo, Direccion, Telefono, Correo, IdSeguro)
    SELECT RIGHT('00000000' + CAST(80000000 + n.n AS VARCHAR(8)), 8),
           nom.Nombre, ap1.Apellido, ap2.Apellido,
           DATEADD(DAY, (n.n * 41) % 365, DATEADD(YEAR, -(20 + n.n % 65), CAST('2026-01-01' AS DATE))),
           CASE WHEN n.n % 2 = 0 THEN 'F' ELSE 'M' END,
           CONCAT('Jr. Prueba ', n.n, ', Lima'),
           CONCAT('9', RIGHT('00000000' + CAST(10000000 + n.n AS VARCHAR(8)), 8)),
           CONCAT('paciente.prueba', n.n, '@example.com'), s.IdSeguro
    FROM #N n
JOIN #Nombres nom ON nom.rn = ((n.n * 17 - 1) % 60) + 1
JOIN #Apellidos ap1 ON ap1.rn = (((n.n - 1) / 60) + (n.n * 23)) % 60 + 1
JOIN #Apellidos ap2 ON ap2.rn = ((n.n * 31) % 60) + 1
    JOIN #Seg s ON s.rn = (n.n - 1) % (SELECT COUNT(*) FROM #Seg) + 1
    WHERE n.n <= 200 AND NOT EXISTS (
        SELECT 1 FROM PACIENTE p WHERE p.DNI = RIGHT('00000000' + CAST(80000000 + n.n AS VARCHAR(8)), 8)
    );

    SELECT IdPaciente, ROW_NUMBER() OVER (ORDER BY DNI) AS rn
    INTO #Pac FROM PACIENTE WHERE DNI BETWEEN '80000001' AND '80000200';

    -- 100 MEDICOS
    INSERT INTO MEDICO (DNI, Nombres, ApellidoPaterno, ApellidoMaterno,
                        FechaNacimiento, Sexo, CMP, Activo)
    SELECT RIGHT('00000000' + CAST(70000000 + n.n AS VARCHAR(8)), 8),
           nom.Nombre, ap1.Apellido, ap2.Apellido,
           DATEADD(DAY, (n.n * 19) % 365, DATEADD(YEAR, -(30 + n.n % 35), CAST('2026-01-01' AS DATE))),
           CASE WHEN n.n % 2 = 0 THEN 'F' ELSE 'M' END,
           CONCAT('PRB-CMP-', RIGHT('0000' + CAST(n.n AS VARCHAR(4)), 4)),
           1
    FROM #N n
    JOIN #Nombres nom ON nom.rn = (n.n * 3 - 1) % 20 + 1
    JOIN #Apellidos ap1 ON ap1.rn = ((n.n - 1) / 10) % 20 + 1
    JOIN #Apellidos ap2 ON ap2.rn = ((n.n * 11) % 20) + 1
    WHERE n.n <= 100 AND NOT EXISTS (
        SELECT 1 FROM MEDICO m WHERE m.DNI = RIGHT('00000000' + CAST(70000000 + n.n AS VARCHAR(8)), 8)
    );

    SELECT IdMedico, ROW_NUMBER() OVER (ORDER BY DNI) AS rn
    INTO #Med FROM MEDICO WHERE DNI BETWEEN '70000001' AND '70000100';


-- 5. MEDICO_ESPECIALIDAD: ENTRE 1 Y 3 ESPECIALIDADES POR MEDICO
    SELECT IdEspecialidad, ROW_NUMBER() OVER (ORDER BY IdEspecialidad) AS rn
    INTO #Esp FROM ESPECIALIDAD;
    INSERT INTO MEDICO_ESPECIALIDAD (IdMedico, IdEspecialidad)
    SELECT m.IdMedico, e.IdEspecialidad
    FROM #Med m JOIN #N n ON n.n <= 1 + (m.rn % 3)
    JOIN #Esp e ON e.rn = ((m.rn * 5 + n.n - 2) % (SELECT COUNT(*) FROM #Esp)) + 1
    WHERE NOT EXISTS (
        SELECT 1 FROM MEDICO_ESPECIALIDAD me
        WHERE me.IdMedico = m.IdMedico AND me.IdEspecialidad = e.IdEspecialidad
    );

    -- 6. HISTORIAL DE LOS 200 PACIENTES
    INSERT INTO HISTORIAL_CLINICO (IdPaciente, FechaCreacion, Antecedentes, TipoSangre)
    SELECT p.IdPaciente, DATEADD(DAY, -p.rn % 90, CAST('2026-10-01' AS DATETIME)),
           CASE p.rn % 6
                WHEN 0 THEN 'Antecedentes familiares de hipertension arterial.'
                WHEN 1 THEN 'Sin antecedentes patologicos relevantes.'
                WHEN 2 THEN 'Alergia estacional referida por el paciente.'
                WHEN 3 THEN 'Antecedentes de gastritis y control periodico.'
                WHEN 4 THEN 'Antecedentes familiares de diabetes.'
                ELSE 'Cirugia menor previa, sin complicaciones.' END,
           CASE p.rn % 8 WHEN 0 THEN 'O+' WHEN 1 THEN 'O-'
                WHEN 2 THEN 'A+' WHEN 3 THEN 'A-' WHEN 4 THEN 'B+'
                WHEN 5 THEN 'B-' WHEN 6 THEN 'AB+' ELSE 'AB-' END
    FROM #Pac p WHERE NOT EXISTS (
        SELECT 1 FROM HISTORIAL_CLINICO h WHERE h.IdPaciente = p.IdPaciente
    );


-- 7. HORARIOS: 100 MEDICOS, 4 CONSULTORIOS, SIN CRUZAR DIA/CONSULTORIO/HORA
    -- 4 turnos de 3h por consultorio y dia: 07-10, 10-13, 13-16, 16-19
    -- Distribucion: cada medico recibe un horario semanal distinto
    SELECT m.IdMedico, c.IdConsultorio, ((m.rn - 1) / 4) % 7 + 1 AS DiaSemana,
           CAST(CASE (m.rn - 1) / 28 WHEN 0 THEN '07:00:00'
                WHEN 1 THEN '10:00:00' WHEN 2 THEN '13:00:00'
                ELSE '16:00:00' END AS TIME(0)) AS HoraInicio,
           CAST(CASE (m.rn - 1) / 28 WHEN 0 THEN '10:00:00'
                WHEN 1 THEN '13:00:00' WHEN 2 THEN '16:00:00'
                ELSE '19:00:00' END AS TIME(0)) AS HoraFin
    INTO #PropuestaHorario FROM #Med m
    JOIN #Cli c ON c.rn = ((m.rn - 1) % 4) + 1;

    INSERT INTO HORARIO (IdMedico, IdConsultorio, DiaSemana, HoraInicio, HoraFin)
    SELECT p.IdMedico, p.IdConsultorio, p.DiaSemana, p.HoraInicio, p.HoraFin
    FROM #PropuestaHorario p
    WHERE NOT EXISTS (
        SELECT 1 FROM HORARIO h WHERE h.DiaSemana = p.DiaSemana
          AND h.HoraInicio < p.HoraFin AND h.HoraFin > p.HoraInicio
          AND (h.IdMedico = p.IdMedico OR h.IdConsultorio = p.IdConsultorio)
    );

    SELECT h.IdHorario, h.IdMedico, h.DiaSemana, h.HoraInicio, h.HoraFin
    INTO #Hor FROM HORARIO h
    INNER JOIN #PropuestaHorario p ON h.IdMedico = p.IdMedico
      AND h.IdConsultorio = p.IdConsultorio AND h.DiaSemana = p.DiaSemana
      AND h.HoraInicio = p.HoraInicio AND h.HoraFin = p.HoraFin;

    -- 8. TURNOS DE 30 MIN ENTRE 01/08/2026 Y 31/03/2027
    -- 1900-01-01 fue lunes: lunes=1, domingo=7, sin depender de DATEFIRST
    SELECT DATEADD(DAY, n - 1, CAST('20260801' AS DATE)) AS Fecha
    INTO #Fechas FROM #N WHERE n <= DATEDIFF(DAY, '20260801', '20270331') + 1;

    INSERT INTO TURNO (IdHorario, Fecha, HoraInicio, HoraFin, Estado)
    SELECT h.IdHorario, f.Fecha,
           CAST(DATEADD(MINUTE, 30*(n.n - 1), CAST(h.HoraInicio AS DATETIME2)) AS TIME(0)),
           CAST(DATEADD(MINUTE, 30*n.n, CAST(h.HoraInicio AS DATETIME2)) AS TIME(0)),
           'DISPONIBLE'
    FROM #Hor h
    JOIN #Fechas f ON (DATEDIFF(DAY, '19000101', f.Fecha) % 7) + 1 = h.DiaSemana
    JOIN #N n ON n.n BETWEEN 1 AND 6
    WHERE NOT EXISTS (
        SELECT 1 FROM TURNO t WHERE t.IdHorario = h.IdHorario AND t.Fecha = f.Fecha
          AND t.HoraInicio = CAST(DATEADD(MINUTE, 30*(n.n - 1), CAST(h.HoraInicio AS DATETIME2)) AS TIME(0))
    );

    SELECT t.IdTurno, t.Fecha, t.HoraInicio
    INTO #Turnos FROM TURNO t INNER JOIN #Hor h ON h.IdHorario = t.IdHorario
    WHERE t.Fecha BETWEEN '20260801' AND '20270331';


-- 9. CITAS HISTORICAS Y FUTURAS: APROX. 60% DE LOS TURNOS
    INSERT INTO CITA (IdPaciente, IdTurno, Estado, MotivoCancelacion)
    SELECT p.IdPaciente, t.IdTurno,
           CASE WHEN t.Fecha < CAST(GETDATE() AS DATE) THEN
               CASE WHEN (t.IdTurno / 10) % 10 < 7 THEN 'ATENDIDA'
                    WHEN (t.IdTurno / 10) % 10 < 9 THEN 'CANCELADA' ELSE 'NO ASISTIO' END
               ELSE CASE WHEN t.IdTurno % 2 = 0 THEN 'PROGRAMADA' ELSE 'CONFIRMADA' END END,
           CASE WHEN t.Fecha < CAST(GETDATE() AS DATE) AND (t.IdTurno / 10) % 10 IN (7, 8)
                THEN 'Cancelacion por motivos personales (datos de prueba)' ELSE NULL END
    FROM #Turnos t
    JOIN #Pac p ON p.rn = (t.IdTurno % (SELECT COUNT(*) FROM #Pac)) + 1
    WHERE t.IdTurno % 10 < 6
      AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno = t.IdTurno);

    -- Ajustar estados de los turnos segun las citas existentes
    UPDATE t SET Estado = CASE WHEN c.Estado = 'CANCELADA'
                              THEN 'DISPONIBLE' ELSE 'RESERVADO' END
    FROM TURNO t JOIN CITA c ON c.IdTurno = t.IdTurno
    JOIN #Turnos tt ON tt.IdTurno = t.IdTurno
    JOIN #Pac p ON p.IdPaciente = c.IdPaciente;

    -- 10. ATENCIONES SOLO DE CITAS ATENDIDAS
    INSERT INTO ATENCION (IdCita, FechaAtencion, Motivo)
    SELECT c.IdCita, t.Fecha,
           CASE c.IdCita % 10
             WHEN 0 THEN 'Control de presion arterial y seguimiento.'
             WHEN 1 THEN 'Dolor de cabeza persistente.'
             WHEN 2 THEN 'Fiebre, tos y malestar general.'
             WHEN 3 THEN 'Dolor abdominal y nauseas.'
             WHEN 4 THEN 'Consulta preventiva y chequeo anual.'
             WHEN 5 THEN 'Dolor muscular y molestias articulares.'
             WHEN 6 THEN 'Control de diabetes y revision de tratamiento.'
             WHEN 7 THEN 'Irritacion de piel y prurito.'
             WHEN 8 THEN 'Congestion nasal y alergias.'
             ELSE 'Molestias urinarias y necesidad de evaluacion.' END
    FROM CITA c JOIN #Turnos t ON t.IdTurno = c.IdTurno
    JOIN #Pac p ON p.IdPaciente = c.IdPaciente
    WHERE c.Estado = 'ATENDIDA' AND NOT EXISTS (
        SELECT 1 FROM ATENCION a WHERE a.IdCita = c.IdCita
    );

    SELECT a.IdAtencion, a.FechaAtencion INTO #Atenciones
    FROM ATENCION a JOIN CITA c ON c.IdCita = a.IdCita
    JOIN #Turnos t ON t.IdTurno = c.IdTurno
    JOIN #Pac p ON p.IdPaciente = c.IdPaciente;

    -- 11. DIAGNOSTICOS: 1 O 2 POR ATENCION
    SELECT IdDiagnostico, ROW_NUMBER() OVER (ORDER BY IdDiagnostico) AS rn
    INTO #Diag FROM DIAGNOSTICO;
    INSERT INTO ATENCION_DIAGNOSTICO (IdAtencion, IdDiagnostico)
    SELECT a.IdAtencion, d.IdDiagnostico FROM #Atenciones a
    JOIN #N n ON n.n <= 1 + a.IdAtencion % 2
    JOIN #Diag d ON d.rn = ((a.IdAtencion * 3 + n.n - 2) % (SELECT COUNT(*) FROM #Diag)) + 1
    WHERE NOT EXISTS (
        SELECT 1 FROM ATENCION_DIAGNOSTICO ad
        WHERE ad.IdAtencion = a.IdAtencion AND ad.IdDiagnostico = d.IdDiagnostico
    );

    -- 12. RECETAS PARA APROX. 75% DE LAS ATENCIONES
    INSERT INTO RECETA (IdAtencion, FechaReceta)
    SELECT a.IdAtencion, a.FechaAtencion FROM #Atenciones a
    WHERE a.IdAtencion % 4 <> 0 AND NOT EXISTS (
        SELECT 1 FROM RECETA r WHERE r.IdAtencion = a.IdAtencion
    );

    SELECT r.IdReceta INTO #Recetas FROM RECETA r
    JOIN #Atenciones a ON a.IdAtencion = r.IdAtencion;

    -- 13. DE 1 A 3 MEDICAMENTOS POR RECETA
    SELECT IdMedicamento, ROW_NUMBER() OVER (ORDER BY IdMedicamento) AS rn
    INTO #Medicamentos FROM MEDICAMENTO;
    INSERT INTO DETALLE_RECETA (IdReceta, IdMedicamento, Dosis, Frecuencia, Duracion)
    SELECT r.IdReceta, m.IdMedicamento,
           CASE n.n WHEN 1 THEN '1 tableta' WHEN 2 THEN '1 dosis'
                ELSE 'Segun indicacion medica' END,
           CASE n.n WHEN 1 THEN 'Cada 8 horas' WHEN 2 THEN 'Cada 12 horas'
                ELSE 'Una vez al dia' END,
           3 + (r.IdReceta + n.n) % 12
    FROM #Recetas r JOIN #N n ON n.n <= 1 + (r.IdReceta % 3)
    JOIN #Medicamentos m ON m.rn = ((r.IdReceta * 5 + n.n - 2) % (SELECT COUNT(*) FROM #Medicamentos)) + 1
    WHERE NOT EXISTS (
        SELECT 1 FROM DETALLE_RECETA dr
        WHERE dr.IdReceta = r.IdReceta AND dr.IdMedicamento = m.IdMedicamento
    );


COMMIT TRAN;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRAN;
    THROW;
END CATCH;
GO

-- RESUMEN DE DATOS GENERADOS Y TOTALES DE LA BASE
SELECT 'Pacientes de prueba' AS Tabla, COUNT(*) AS Registros FROM PACIENTE WHERE DNI BETWEEN '80000001' AND '80000200'
UNION ALL SELECT 'Medicos de prueba', COUNT(*) FROM MEDICO WHERE DNI BETWEEN '70000001' AND '70000100'
UNION ALL SELECT 'Consultorios totales', COUNT(*) FROM CONSULTORIO
UNION ALL SELECT 'Especialidades', COUNT(*) FROM ESPECIALIDAD
UNION ALL SELECT 'Seguros', COUNT(*) FROM SEGURO
UNION ALL SELECT 'Medicamentos', COUNT(*) FROM MEDICAMENTO
UNION ALL SELECT 'Diagnosticos', COUNT(*) FROM DIAGNOSTICO
UNION ALL SELECT 'Horarios totales', COUNT(*) FROM HORARIO
UNION ALL SELECT 'Turnos totales', COUNT(*) FROM TURNO
UNION ALL SELECT 'Citas totales', COUNT(*) FROM CITA
UNION ALL SELECT 'Atenciones totales', COUNT(*) FROM ATENCION
UNION ALL SELECT 'Historiales totales', COUNT(*) FROM HISTORIAL_CLINICO
UNION ALL SELECT 'Recetas totales', COUNT(*) FROM RECETA
UNION ALL SELECT 'Detalles de receta totales', COUNT(*) FROM DETALLE_RECETA
UNION ALL SELECT 'Diagnosticos por atencion', COUNT(*) FROM ATENCION_DIAGNOSTICO
UNION ALL SELECT 'Especialidades por medico', COUNT(*) FROM MEDICO_ESPECIALIDAD;

SELECT c.Estado, COUNT(*) AS Cantidad FROM CITA c GROUP BY c.Estado ORDER BY c.Estado;
GO

