use master
GO
USE ClinicaDB;
GO

-- LIMPIAR SOLO TABLAS TEMPORALES DE EJECUCIONES ANTERIORES
DROP TABLE IF EXISTS #N;
DROP TABLE IF EXISTS #Cli;
DROP TABLE IF EXISTS #Nombres;
DROP TABLE IF EXISTS #Apellidos;
DROP TABLE IF EXISTS #Seg;
DROP TABLE IF EXISTS #Pac;
DROP TABLE IF EXISTS #Med;
DROP TABLE IF EXISTS #Esp;
DROP TABLE IF EXISTS #PropuestaHorario;
DROP TABLE IF EXISTS #Hor;
DROP TABLE IF EXISTS #Fechas;
DROP TABLE IF EXISTS #Turnos;
DROP TABLE IF EXISTS #Atenciones;
DROP TABLE IF EXISTS #Diag;
DROP TABLE IF EXISTS #Recetas;
DROP TABLE IF EXISTS #Medicamentos;
DROP TABLE IF EXISTS #CitasEspeciales;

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

    -- 50 PACIENTES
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
    WHERE n.n <= 50 AND NOT EXISTS (
        SELECT 1 FROM PACIENTE p WHERE p.DNI = RIGHT('00000000' + CAST(80000000 + n.n AS VARCHAR(8)), 8)
    );

    SELECT IdPaciente, ROW_NUMBER() OVER (ORDER BY DNI) AS rn
    INTO #Pac FROM PACIENTE WHERE DNI BETWEEN '80000001' AND '80000050';

    -- 25 MEDICOS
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
    WHERE n.n <= 25 AND NOT EXISTS (
        SELECT 1 FROM MEDICO m WHERE m.DNI = RIGHT('00000000' + CAST(70000000 + n.n AS VARCHAR(8)), 8)
    );

    SELECT IdMedico, ROW_NUMBER() OVER (ORDER BY DNI) AS rn
    INTO #Med FROM MEDICO WHERE DNI BETWEEN '70000001' AND '70000025';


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

    -- 6. HISTORIAL DE LOS 50 PACIENTES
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


-- 7. HORARIOS: 2 HORARIOS SEMANALES POR MEDICO EN CONSULTORIOS DIFERENTES.
-- Cada horario dura 3 horas; se crean 2 turnos de 60 minutos por fecha.
-- Respeta horarios existentes y evita cruces de medico o consultorio.
    DECLARE @IdMedicoHorario INT, @IdConsultorioLibre INT, @DiaLibre INT;
    DECLARE @InicioLibre TIME(0), @FinLibre TIME(0), @NumeroHorarios INT;
    DECLARE curHorarios CURSOR LOCAL FAST_FORWARD FOR
        SELECT IdMedico FROM #Med ORDER BY rn;
    OPEN curHorarios;
    FETCH NEXT FROM curHorarios INTO @IdMedicoHorario;
    WHILE @@FETCH_STATUS = 0
    BEGIN
        -- Contar consultorios DISTINTOS con horario de al menos 3 horas.
        SELECT @NumeroHorarios = COUNT(DISTINCT IdConsultorio)
        FROM HORARIO
        WHERE IdMedico = @IdMedicoHorario
          AND DATEDIFF(MINUTE, HoraInicio, HoraFin) >= 180;

        WHILE @NumeroHorarios < 2
        BEGIN
            SET @IdConsultorioLibre = NULL;
            SELECT TOP (1)
                @IdConsultorioLibre = c.IdConsultorio,
                @DiaLibre = d.n,
                @InicioLibre = b.HoraInicio,
                @FinLibre = b.HoraFin
            FROM #Cli c
            JOIN #N d ON d.n BETWEEN 1 AND 7
            CROSS JOIN (VALUES
                (CAST('07:00:00' AS TIME(0)), CAST('10:00:00' AS TIME(0))),
                (CAST('10:00:00' AS TIME(0)), CAST('13:00:00' AS TIME(0))),
                (CAST('13:00:00' AS TIME(0)), CAST('16:00:00' AS TIME(0))),
                (CAST('16:00:00' AS TIME(0)), CAST('19:00:00' AS TIME(0)))
            ) b(HoraInicio, HoraFin)
            WHERE NOT EXISTS (
                SELECT 1 FROM HORARIO h
                WHERE h.IdMedico = @IdMedicoHorario
                  AND h.IdConsultorio = c.IdConsultorio
            )
            AND NOT EXISTS (
                SELECT 1 FROM HORARIO h
                WHERE h.DiaSemana = d.n
                  AND h.HoraInicio < b.HoraFin AND h.HoraFin > b.HoraInicio
                  AND (h.IdMedico = @IdMedicoHorario OR h.IdConsultorio = c.IdConsultorio)
            )
            ORDER BY (c.rn + @IdMedicoHorario) % 4, d.n, b.HoraInicio;

            IF @IdConsultorioLibre IS NULL
                THROW 51001, 'No hay dos consultorios con horarios libres para un medico de prueba.', 1;

            INSERT INTO HORARIO (IdMedico, IdConsultorio, DiaSemana, HoraInicio, HoraFin)
            VALUES (@IdMedicoHorario, @IdConsultorioLibre, @DiaLibre, @InicioLibre, @FinLibre);
            SET @NumeroHorarios += 1;
        END
        FETCH NEXT FROM curHorarios INTO @IdMedicoHorario;
    END
    CLOSE curHorarios;
    DEALLOCATE curHorarios;

    -- Elegir exactamente 2 horarios por medico en consultorios distintos.
    ;WITH HorariosUnicos AS (
        SELECT h.IdHorario, h.IdMedico, h.IdConsultorio, h.DiaSemana,
               h.HoraInicio, h.HoraFin,
               ROW_NUMBER() OVER (
                   PARTITION BY h.IdMedico, h.IdConsultorio ORDER BY h.IdHorario DESC
               ) AS EnConsultorio
        FROM HORARIO h JOIN #Med m ON m.IdMedico = h.IdMedico
        WHERE DATEDIFF(MINUTE, h.HoraInicio, h.HoraFin) >= 180
    ), HorariosElegidos AS (
        SELECT *, ROW_NUMBER() OVER (
            PARTITION BY IdMedico ORDER BY IdHorario DESC
        ) AS Numero
        FROM HorariosUnicos WHERE EnConsultorio = 1
    )
    SELECT IdHorario, IdMedico, DiaSemana, HoraInicio, HoraFin
    INTO #Hor FROM HorariosElegidos WHERE Numero <= 2;

    -- ASEGURAR TURNOS LOS DOMINGOS (HOY 29/11/2026 ES DOMINGO)
    -- Si los horarios seleccionados no incluyen domingo, agregar uno sin cruces.
    IF NOT EXISTS (SELECT 1 FROM #Hor WHERE DiaSemana = 7)
    BEGIN
        DECLARE @MedDomingo INT = NULL, @ConsDomingo INT, @IniDomingo TIME(0), @FinDomingo TIME(0), @IdHorDomingo INT;
        SELECT TOP (1)
            @MedDomingo = m.IdMedico, @ConsDomingo = cl.IdConsultorio,
            @IniDomingo = fran.Inicio, @FinDomingo = fran.Fin
        FROM #Med m CROSS JOIN #Cli cl
        CROSS JOIN (VALUES
            (CAST('07:00' AS TIME(0)), CAST('10:00' AS TIME(0))),
            (CAST('10:00' AS TIME(0)), CAST('13:00' AS TIME(0))),
            (CAST('13:00' AS TIME(0)), CAST('16:00' AS TIME(0))),
            (CAST('16:00' AS TIME(0)), CAST('19:00' AS TIME(0)))
        ) fran(Inicio, Fin)
        WHERE NOT EXISTS (
            SELECT 1 FROM HORARIO h WHERE h.DiaSemana = 7
              AND h.HoraInicio < fran.Fin AND h.HoraFin > fran.Inicio
              AND (h.IdMedico = m.IdMedico OR h.IdConsultorio = cl.IdConsultorio)
        )
        ORDER BY m.rn, cl.rn, fran.Inicio;

        IF @MedDomingo IS NULL
            THROW 51008, 'No hay horario libre para generar citas del domingo.', 1;

        INSERT INTO HORARIO (IdMedico, IdConsultorio, DiaSemana, HoraInicio, HoraFin)
        VALUES (@MedDomingo, @ConsDomingo, 7, @IniDomingo, @FinDomingo);
        SET @IdHorDomingo = SCOPE_IDENTITY();
        INSERT INTO #Hor (IdHorario, IdMedico, DiaSemana, HoraInicio, HoraFin)
        VALUES (@IdHorDomingo, @MedDomingo, 7, @IniDomingo, @FinDomingo);
    END;

    -- 8. TURNOS DE 60 MINUTOS, 2 POR HORARIO Y DIA, NOV-DIC 2026.
    SELECT DATEADD(DAY, n - 1, CAST('20261101' AS DATE)) AS Fecha
    INTO #Fechas FROM #N
    WHERE n <= DATEDIFF(DAY, '20261101', '20261231') + 1;

    INSERT INTO TURNO (IdHorario, Fecha, HoraInicio, HoraFin, Estado)
    SELECT h.IdHorario, f.Fecha,
           CAST(DATEADD(MINUTE, 60*(n.n - 1), CAST(h.HoraInicio AS DATETIME2)) AS TIME(0)),
           CAST(DATEADD(MINUTE, 60*n.n, CAST(h.HoraInicio AS DATETIME2)) AS TIME(0)),
           'DISPONIBLE'
    FROM #Hor h
    JOIN #Fechas f ON (DATEDIFF(DAY, '19000101', f.Fecha) % 7) + 1 = h.DiaSemana
    JOIN #N n ON n.n BETWEEN 1 AND 2
    WHERE NOT EXISTS (
        SELECT 1 FROM TURNO t
        WHERE t.IdHorario = h.IdHorario AND t.Fecha = f.Fecha
          AND t.HoraInicio < CAST(DATEADD(MINUTE, 60*n.n, CAST(h.HoraInicio AS DATETIME2)) AS TIME(0))
          AND t.HoraFin > CAST(DATEADD(MINUTE, 60*(n.n - 1), CAST(h.HoraInicio AS DATETIME2)) AS TIME(0))
    );

    SELECT t.IdTurno, t.Fecha, t.HoraInicio
    INTO #Turnos FROM TURNO t INNER JOIN #Hor h ON h.IdHorario = t.IdHorario
    WHERE t.Fecha BETWEEN '20261101' AND '20261231'
      AND DATEDIFF(MINUTE, t.HoraInicio, t.HoraFin) = 60;


-- 9A. CITAS PASADAS: ULTIMOS SIETE DIAS
    CREATE TABLE #CitasEspeciales (IdTurno INT, Estado VARCHAR(20));

    ;WITH Libres AS (
        SELECT t.IdTurno,
               ROW_NUMBER() OVER (ORDER BY t.Fecha DESC, t.HoraInicio, t.IdTurno) AS rn
        FROM #Turnos tt JOIN TURNO t ON t.IdTurno = tt.IdTurno
        WHERE t.Fecha BETWEEN DATEADD(DAY,-7,CAST(GETDATE() AS DATE))
                          AND DATEADD(DAY,-1,CAST(GETDATE() AS DATE))
          AND t.Estado = 'DISPONIBLE'
          AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno = t.IdTurno)
    )
    INSERT INTO CITA (IdPaciente, IdTurno, Estado, MotivoCancelacion)
    OUTPUT inserted.IdTurno, inserted.Estado INTO #CitasEspeciales
    SELECT p.IdPaciente, l.IdTurno,
           CASE l.rn % 3 WHEN 0 THEN 'ATENDIDA' WHEN 1 THEN 'NO ASISTIO' ELSE 'CANCELADA' END,
           CASE WHEN l.rn % 3 = 2 THEN 'Cancelacion de prueba' ELSE NULL END
    FROM Libres l JOIN #Pac p ON p.rn = ((l.rn-1) % 50)+1
    WHERE l.rn <= 20;

-- 9B. GARANTIZAR TURNOS FUTUROS PARA HOY EN EL ENTORNO DE PRUEBAS
-- Si los turnos de hoy ya terminaron, agregar horarios vespertinos nuevos (60 min).
-- No crear horarios con conflicto de medico o consultorio.
    DECLARE @FechaHoy DATE = CAST(GETDATE() AS DATE);
    DECLARE @DiaHoy INT = (DATEDIFF(DAY,'19000101',@FechaHoy) % 7)+1;
    DECLARE @HoraInicioNueva INT = CASE WHEN DATEPART(HOUR,GETDATE()) < 17 THEN 17
                                      ELSE DATEPART(HOUR,GETDATE()) + 1 END;
    DECLARE @IntentoExtra INT = 0, @NuevoMedico INT, @NuevoConsultorio INT;
    DECLARE @InicioExtra TIME(0), @FinExtra TIME(0), @IdHorarioExtra INT;

    WHILE (SELECT COUNT(*)
           FROM #Turnos tt JOIN TURNO t ON t.IdTurno=tt.IdTurno
           WHERE t.Fecha=@FechaHoy AND t.HoraInicio>CAST(GETDATE() AS TIME)
             AND t.Estado='DISPONIBLE'
             AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno=t.IdTurno)) < 4
          AND @HoraInicioNueva <= 21 AND @IntentoExtra < 4
    BEGIN
        SET @IntentoExtra += 1;
        SET @NuevoMedico = NULL;
        SET @InicioExtra = TIMEFROMPARTS(@HoraInicioNueva,0,0,0,0);
        SET @FinExtra = TIMEFROMPARTS(@HoraInicioNueva+2,0,0,0,0);

        SELECT TOP (1) @NuevoMedico=m.IdMedico, @NuevoConsultorio=cl.IdConsultorio
        FROM #Med m CROSS JOIN #Cli cl
        WHERE NOT EXISTS (
            SELECT 1 FROM HORARIO h WHERE h.DiaSemana=@DiaHoy
              AND h.HoraInicio<@FinExtra AND h.HoraFin>@InicioExtra
              AND (h.IdMedico=m.IdMedico OR h.IdConsultorio=cl.IdConsultorio)
        )
        ORDER BY m.rn, cl.rn;

        IF @NuevoMedico IS NULL BREAK;

        INSERT INTO HORARIO (IdMedico,IdConsultorio,DiaSemana,HoraInicio,HoraFin)
        VALUES (@NuevoMedico,@NuevoConsultorio,@DiaHoy,@InicioExtra,@FinExtra);
        SET @IdHorarioExtra=SCOPE_IDENTITY();

        INSERT INTO TURNO (IdHorario,Fecha,HoraInicio,HoraFin,Estado)
        VALUES
          (@IdHorarioExtra,@FechaHoy,@InicioExtra,
           TIMEFROMPARTS(@HoraInicioNueva+1,0,0,0,0),'DISPONIBLE'),
          (@IdHorarioExtra,@FechaHoy,
           TIMEFROMPARTS(@HoraInicioNueva+1,0,0,0,0),@FinExtra,'DISPONIBLE');

        INSERT INTO #Turnos (IdTurno,Fecha,HoraInicio)
        SELECT t.IdTurno,t.Fecha,t.HoraInicio
        FROM TURNO t WHERE t.IdHorario=@IdHorarioExtra AND t.Fecha=@FechaHoy;
    END;

-- 9B-2. CITAS DE HOY EN HORAS YA TRANSCURRIDAS
-- Se conservan PROGRAMADA y CONFIRMADA para probar botones Atender/No asistio.
-- Tambien se distribuyen ATENDIDA, CANCELADA y NO ASISTIO.
-- Solo usa turnos libres y sin cita; no altera citas existentes.
    ;WITH LibresHoyPasados AS (
        SELECT t.IdTurno,
               ROW_NUMBER() OVER (ORDER BY t.HoraInicio, t.IdTurno) AS rn
        FROM #Turnos tt
        JOIN TURNO t ON t.IdTurno = tt.IdTurno
        WHERE t.Fecha = @FechaHoy
          AND t.HoraFin <= CAST(GETDATE() AS TIME)
          AND t.Estado = 'DISPONIBLE'
          AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno = t.IdTurno)
    )
    INSERT INTO CITA (IdPaciente, IdTurno, Estado, MotivoCancelacion)
    OUTPUT inserted.IdTurno, inserted.Estado INTO #CitasEspeciales
    SELECT p.IdPaciente, l.IdTurno,
           CASE l.rn % 5
               WHEN 1 THEN 'PROGRAMADA'
               WHEN 2 THEN 'CONFIRMADA'
               WHEN 3 THEN 'ATENDIDA'
               WHEN 4 THEN 'NO ASISTIO'
               ELSE 'CANCELADA'
           END,
           CASE WHEN l.rn % 5 = 0 THEN 'Cancelacion de prueba' ELSE NULL END
    FROM LibresHoyPasados l
    JOIN #Pac p ON p.rn = ((l.rn + 24) % 50) + 1
    WHERE l.rn <= 10;

-- 9C. HOY, MANANA, PASADO MANANA Y TODO DICIEMBRE
-- Las citas PROGRAMADAS y CONFIRMADAS se alternan; solo turnos futuros.
-- Maximo cuatro citas nuevas por dia, sin reservar el mismo turno dos veces.
    ;WITH Libres AS (
        SELECT t.IdTurno,t.Fecha,t.HoraInicio,
               ROW_NUMBER() OVER (PARTITION BY t.Fecha ORDER BY t.HoraInicio,t.IdTurno) AS rn
        FROM #Turnos tt JOIN TURNO t ON t.IdTurno=tt.IdTurno
        WHERE t.Fecha BETWEEN @FechaHoy AND '20261231'
          AND (t.Fecha>@FechaHoy OR t.HoraInicio>CAST(GETDATE() AS TIME))
          AND t.Estado='DISPONIBLE'
          AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno=t.IdTurno)
    )
    INSERT INTO CITA (IdPaciente,IdTurno,Estado,MotivoCancelacion)
    OUTPUT inserted.IdTurno, inserted.Estado INTO #CitasEspeciales
    SELECT p.IdPaciente, l.IdTurno,
           CASE WHEN l.rn % 2 = 1 THEN 'PROGRAMADA' ELSE 'CONFIRMADA' END, NULL
    FROM Libres l
    JOIN #Pac p ON p.rn = (DATEDIFF(DAY,'20261101',l.Fecha)*4+l.rn-1) % 50+1
    WHERE l.rn <= 4;

    UPDATE t SET t.Estado = CASE WHEN ce.Estado='CANCELADA' THEN 'DISPONIBLE'
                                 ELSE 'RESERVADO' END
    FROM TURNO t JOIN #CitasEspeciales ce ON ce.IdTurno=t.IdTurno;

    -- Validar que haya al menos una cita PROGRAMADA y una CONFIRMADA para hoy.
    IF EXISTS (SELECT 1 FROM #Fechas WHERE Fecha=@FechaHoy)
       AND (
         NOT EXISTS (SELECT 1 FROM CITA c JOIN TURNO t ON t.IdTurno=c.IdTurno
                     WHERE t.Fecha=@FechaHoy AND c.Estado='PROGRAMADA')
         OR NOT EXISTS (SELECT 1 FROM CITA c JOIN TURNO t ON t.IdTurno=c.IdTurno
                        WHERE t.Fecha=@FechaHoy AND c.Estado='CONFIRMADA')
       )
       THROW 51011, 'No fue posible generar PROGRAMADA y CONFIRMADA para hoy. No quedan horas futuras: genere turnos de hoy antes o amplie el horario.', 1;

-- 9. GENERAR VARIAS CITAS POR PACIENTE: 10, 15 O 20.
-- Se completan las citas que faltan hasta el objetivo de cada paciente.
-- Los turnos pertenecen a los 25 medicos, repartidos entre consultorios.
-- Estados validos y coherentes con la fecha de la cita.
    DECLARE @Paciente INT, @Objetivo INT, @CantidadActual INT;
    DECLARE @Estado VARCHAR(20), @Turno INT, @Numero INT = 0;
    DECLARE @Motivo VARCHAR(500), @Intentos INT;

    DECLARE curPacientes CURSOR LOCAL FAST_FORWARD FOR
        SELECT p.IdPaciente,
               CASE (p.rn - 1) % 3
                    WHEN 0 THEN 10
                    WHEN 1 THEN 15
                    ELSE 20 END AS Objetivo
        FROM #Pac p ORDER BY p.rn;
    OPEN curPacientes;
    FETCH NEXT FROM curPacientes INTO @Paciente, @Objetivo;
    WHILE @@FETCH_STATUS = 0
    BEGIN
        SELECT @CantidadActual = COUNT(*) FROM CITA WHERE IdPaciente = @Paciente;
        SET @Intentos = 0;
        WHILE @CantidadActual < @Objetivo
        BEGIN
            SET @Intentos += 1;
            IF @Intentos > 200
                THROW 51003, 'No hay suficientes turnos disponibles para cumplir las citas por paciente.', 1;

            SET @Numero += 1;
            SET @Estado = CASE @Numero % 5
                WHEN 0 THEN 'ATENDIDA'
                WHEN 1 THEN 'NO ASISTIO'
                WHEN 2 THEN 'CANCELADA'
                WHEN 3 THEN 'PROGRAMADA'
                ELSE 'CONFIRMADA' END;
            SET @Motivo = CASE WHEN @Estado = 'CANCELADA'
                THEN 'Cancelacion por motivos personales (datos de prueba)'
                ELSE NULL END;
            SET @Turno = NULL;

            -- Se prioriza al medico que tiene menos citas en este conjunto de prueba.
            -- Un paciente no recibe dos citas a la misma fecha y hora.
            SELECT TOP (1) @Turno = t.IdTurno
            FROM #Turnos tt
            JOIN TURNO t ON t.IdTurno = tt.IdTurno
            JOIN HORARIO h ON h.IdHorario = t.IdHorario
            JOIN #Med m ON m.IdMedico = h.IdMedico
            WHERE t.Estado = 'DISPONIBLE'
              AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno = t.IdTurno)
              AND NOT EXISTS (
                  SELECT 1 FROM CITA c
                  JOIN TURNO t2 ON t2.IdTurno = c.IdTurno
                  WHERE c.IdPaciente = @Paciente AND t2.Fecha = t.Fecha
                    AND t2.HoraInicio < t.HoraFin AND t2.HoraFin > t.HoraInicio
              )
              AND (
                  (@Estado IN ('ATENDIDA', 'NO ASISTIO') AND
                      (t.Fecha < CAST(GETDATE() AS DATE) OR
                       (t.Fecha = CAST(GETDATE() AS DATE) AND t.HoraFin <= CAST(GETDATE() AS TIME))))
                  OR (@Estado IN ('PROGRAMADA', 'CONFIRMADA') AND
                      (t.Fecha > CAST(GETDATE() AS DATE) OR
                       (t.Fecha = CAST(GETDATE() AS DATE) AND t.HoraInicio > CAST(GETDATE() AS TIME))))
                  OR (@Estado = 'CANCELADA')
              )
            ORDER BY (
                SELECT COUNT(*) FROM CITA c
                JOIN TURNO tc ON tc.IdTurno = c.IdTurno
                JOIN HORARIO hc ON hc.IdHorario = tc.IdHorario
                WHERE hc.IdMedico = h.IdMedico
                  AND c.IdPaciente IN (SELECT IdPaciente FROM #Pac)
            ), ABS(DATEDIFF(DAY, t.Fecha, CAST(GETDATE() AS DATE))), m.rn, t.Fecha, t.HoraInicio;

            IF @Turno IS NULL
                THROW 51004, 'Faltan turnos libres con fechas compatibles. Revise los turnos existentes o amplie el periodo.', 1;

            INSERT INTO CITA (IdPaciente, IdTurno, Estado, MotivoCancelacion)
            VALUES (@Paciente, @Turno, @Estado, @Motivo);
            UPDATE TURNO SET Estado = CASE WHEN @Estado = 'CANCELADA'
                THEN 'DISPONIBLE' ELSE 'RESERVADO' END
            WHERE IdTurno = @Turno;
            SET @CantidadActual += 1;
        END
        FETCH NEXT FROM curPacientes INTO @Paciente, @Objetivo;
    END
    CLOSE curPacientes;
    DEALLOCATE curPacientes;

    -- Los turnos cancelados quedan disponibles para reprogramar,
    -- pero no se reutilizan si aun existe una cita vinculada.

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


-- VALIDAR: LOS 50 PACIENTES LLEGARON A SU OBJETIVO
    IF EXISTS (
        SELECT 1 FROM #Pac p
        WHERE (SELECT COUNT(*) FROM CITA c WHERE c.IdPaciente = p.IdPaciente)
              < CASE (p.rn - 1) % 3 WHEN 0 THEN 10 WHEN 1 THEN 15 ELSE 20 END
    ) THROW 51005, 'Hay pacientes de prueba sin la cantidad esperada de citas.', 1;

    -- VALIDAR: LOS 25 MEDICOS TIENEN AL MENOS UNA CITA
    IF EXISTS (
        SELECT 1 FROM #Med m WHERE NOT EXISTS (
            SELECT 1 FROM CITA c
            JOIN TURNO t ON t.IdTurno = c.IdTurno
            JOIN HORARIO h ON h.IdHorario = t.IdHorario
            WHERE h.IdMedico = m.IdMedico
        )
    ) THROW 51006, 'Hay medicos de prueba sin citas.', 1;

-- VALIDAR: CADA MEDICO USA COMO MINIMO 2 CONSULTORIOS.
    IF EXISTS (
        SELECT 1 FROM #Med m
        WHERE (SELECT COUNT(DISTINCT h.IdConsultorio)
               FROM HORARIO h WHERE h.IdMedico = m.IdMedico) < 2
    ) THROW 51007, 'Un medico no tiene horarios en al menos dos consultorios.', 1;

COMMIT TRAN;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRAN;
    THROW;
END CATCH;
GO

-- RESUMEN DE DATOS GENERADOS Y TOTALES DE LA BASE
SELECT 'Pacientes de prueba' AS Tabla, COUNT(*) AS Registros FROM PACIENTE WHERE DNI BETWEEN '80000001' AND '80000050'
UNION ALL SELECT 'Medicos de prueba', COUNT(*) FROM MEDICO WHERE DNI BETWEEN '70000001' AND '70000025'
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

-- VERIFICAR ESTADOS DE HOY, MANANA, PASADO MANANA Y DICIEMBRE
SELECT CASE WHEN t.Fecha=CAST(GETDATE() AS DATE) THEN 'Hoy'
            WHEN t.Fecha=DATEADD(DAY,1,CAST(GETDATE() AS DATE)) THEN 'Manana'
            WHEN t.Fecha=DATEADD(DAY,2,CAST(GETDATE() AS DATE)) THEN 'Pasado manana'
            ELSE 'Diciembre' END AS Periodo,
       c.Estado, COUNT(*) AS Cantidad
FROM CITA c JOIN TURNO t ON t.IdTurno=c.IdTurno
WHERE t.Fecha BETWEEN CAST(GETDATE() AS DATE) AND '20261231'
GROUP BY CASE WHEN t.Fecha=CAST(GETDATE() AS DATE) THEN 'Hoy'
              WHEN t.Fecha=DATEADD(DAY,1,CAST(GETDATE() AS DATE)) THEN 'Manana'
              WHEN t.Fecha=DATEADD(DAY,2,CAST(GETDATE() AS DATE)) THEN 'Pasado manana'
              ELSE 'Diciembre' END, c.Estado
ORDER BY Periodo,c.Estado;

SELECT CASE WHEN t.Fecha = CAST(GETDATE() AS DATE) THEN 'Hoy'
            WHEN t.Fecha BETWEEN DATEADD(DAY,-7,CAST(GETDATE() AS DATE))
                                 AND DATEADD(DAY,-1,CAST(GETDATE() AS DATE)) THEN 'Ultimos 7 dias'
       END AS Periodo, c.Estado, COUNT(*) AS Citas
FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
WHERE t.Fecha BETWEEN DATEADD(DAY,-7,CAST(GETDATE() AS DATE)) AND CAST(GETDATE() AS DATE)
GROUP BY CASE WHEN t.Fecha = CAST(GETDATE() AS DATE) THEN 'Hoy'
              WHEN t.Fecha BETWEEN DATEADD(DAY,-7,CAST(GETDATE() AS DATE))
                                   AND DATEADD(DAY,-1,CAST(GETDATE() AS DATE)) THEN 'Ultimos 7 dias' END, c.Estado
ORDER BY Periodo, c.Estado;


GO


-- Verificar cobertura en el conjunto de prueba, sin confundir con totales de la base.
SELECT 'Pacientes de prueba sin citas' AS Indicador, COUNT(*) AS Cantidad
FROM #Pac p WHERE NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdPaciente=p.IdPaciente)
UNION ALL
SELECT 'Medicos de prueba sin citas', COUNT(*) FROM #Med m
WHERE NOT EXISTS (SELECT 1 FROM CITA c JOIN TURNO t ON c.IdTurno=t.IdTurno
                  JOIN HORARIO h ON t.IdHorario=h.IdHorario WHERE h.IdMedico=m.IdMedico);

-- VERIFICAR CANTIDAD DE CITAS POR PACIENTE DE PRUEBA
SELECT p.DNI, p.Nombres, p.ApellidoPaterno, COUNT(c.IdCita) AS CantidadCitas
FROM PACIENTE p
LEFT JOIN CITA c ON c.IdPaciente = p.IdPaciente
WHERE p.DNI BETWEEN '80000001' AND '80000050'
GROUP BY p.IdPaciente, p.DNI, p.Nombres, p.ApellidoPaterno
ORDER BY p.DNI;
GO

-- COMPROBAR CITAS DE HOY POR TRAMO HORARIO Y ESTADO
SELECT CASE WHEN t.HoraFin <= CAST(GETDATE() AS TIME) THEN 'Hoy - horas pasadas'
            WHEN t.HoraInicio > CAST(GETDATE() AS TIME) THEN 'Hoy - horas futuras'
            ELSE 'Hoy - en curso' END AS Tramo,
       c.Estado, COUNT(*) AS Cantidad
FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
WHERE t.Fecha = CAST(GETDATE() AS DATE)
GROUP BY CASE WHEN t.HoraFin <= CAST(GETDATE() AS TIME) THEN 'Hoy - horas pasadas'
              WHEN t.HoraInicio > CAST(GETDATE() AS TIME) THEN 'Hoy - horas futuras'
              ELSE 'Hoy - en curso' END, c.Estado
ORDER BY Tramo, c.Estado;
GO

USE ClinicaDB;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRAN;

    DECLARE @Hoy DATE = CAST(GETDATE() AS DATE);
    DECLARE @Ahora TIME(0) = CAST(GETDATE() AS TIME(0));
    DECLARE @Dia INT = (DATEDIFF(DAY, '19000101', @Hoy) % 7) + 1;
    DECLARE @Paciente INT, @Turno INT, @Horario INT;
    DECLARE @Medico INT, @Consultorio INT, @HoraInicio TIME(0), @HoraFin TIME(0);
    DECLARE @Contador INT = 0, @Estado VARCHAR(20);

    -- Se priorizan pacientes que ya tienen una cita pasada hoy.
    -- El resto se completa hasta llegar a 40 pacientes distintos.
    SELECT TOP (40) p.IdPaciente, p.DNI
    INTO #ObjetivoHoy
    FROM PACIENTE p
    WHERE p.DNI BETWEEN '80000001' AND '80000050'
    ORDER BY CASE WHEN EXISTS (
        SELECT 1 FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
        WHERE c.IdPaciente = p.IdPaciente AND t.Fecha = @Hoy AND t.HoraFin <= @Ahora
    ) THEN 0 ELSE 1 END, p.DNI;

    IF (SELECT COUNT(*) FROM #ObjetivoHoy) < 40
        THROW 51100, 'Se requieren al menos 40 pacientes de prueba (DNI 80000001 al 80000050).', 1;

    DECLARE curPac CURSOR LOCAL FAST_FORWARD FOR
        SELECT o.IdPaciente
        FROM #ObjetivoHoy o
        WHERE NOT EXISTS (
            SELECT 1 FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
            WHERE c.IdPaciente = o.IdPaciente
              AND t.Fecha = @Hoy AND t.HoraFin <= @Ahora
        )
        ORDER BY o.DNI;

    OPEN curPac;
    FETCH NEXT FROM curPac INTO @Paciente;

    WHILE @@FETCH_STATUS = 0
    BEGIN
        SET @Turno = NULL;

        -- 1) Reutilizar un turno disponible y sin ninguna cita asociada.
        SELECT TOP (1) @Turno = t.IdTurno
        FROM TURNO t
        JOIN HORARIO h ON h.IdHorario = t.IdHorario
        WHERE t.Fecha = @Hoy AND t.HoraFin <= @Ahora
          AND t.Estado = 'DISPONIBLE'
          AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno = t.IdTurno)
          AND NOT EXISTS (
              SELECT 1 FROM CITA c
              JOIN TURNO t2 ON t2.IdTurno = c.IdTurno
              WHERE c.IdPaciente = @Paciente AND t2.Fecha = @Hoy
                AND t2.HoraInicio < t.HoraFin AND t2.HoraFin > t.HoraInicio
          )
          AND NOT EXISTS (
              SELECT 1 FROM CITA c
              JOIN TURNO t2 ON t2.IdTurno = c.IdTurno
              JOIN HORARIO h2 ON h2.IdHorario = t2.IdHorario
              WHERE t2.Fecha = @Hoy
                AND c.Estado IN ('PROGRAMADA','CONFIRMADA','ATENDIDA')
                AND h2.IdMedico = h.IdMedico AND t2.IdTurno <> t.IdTurno
                AND t2.HoraInicio < t.HoraFin AND t2.HoraFin > t.HoraInicio
          )
        ORDER BY CASE WHEN t.HoraInicio >= '07:00:00' THEN 0 ELSE 1 END,
                 t.HoraInicio, t.IdTurno;

        -- 2) Si faltan turnos, crear uno de 60 minutos en una franja libre.
        -- Los horarios de prueba también serán semanales; no pisan horarios existentes.
        IF @Turno IS NULL
        BEGIN
            SET @Medico = NULL;

            ;WITH Horas AS (
                SELECT v.h FROM (VALUES
                    (0),(1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),
                    (12),(13),(14),(15),(16),(17),(18),(19),(20),(21),(22)
                ) v(h)
            ), Opciones AS (
                SELECT m.IdMedico, co.IdConsultorio,
                       TIMEFROMPARTS(hr.h,0,0,0,0) AS Inicio,
                       TIMEFROMPARTS(hr.h+1,0,0,0,0) AS Fin,
                       hr.h AS HoraNumero
                FROM MEDICO m
                CROSS JOIN CONSULTORIO co
                CROSS JOIN Horas hr
                WHERE m.DNI BETWEEN '70000001' AND '70000025'
                  AND DATEADD(HOUR, hr.h+1, CAST(@Hoy AS DATETIME2)) <= SYSDATETIME()
            )
            SELECT TOP (1)
                @Medico = o.IdMedico,
                @Consultorio = o.IdConsultorio,
                @HoraInicio = o.Inicio,
                @HoraFin = o.Fin
            FROM Opciones o
            WHERE NOT EXISTS (
                SELECT 1 FROM HORARIO h
                WHERE h.DiaSemana = @Dia
                  AND (h.IdMedico = o.IdMedico OR h.IdConsultorio = o.IdConsultorio)
                  AND h.HoraInicio < o.Fin AND h.HoraFin > o.Inicio
            )
            AND NOT EXISTS (
                SELECT 1 FROM TURNO t
                JOIN HORARIO h ON h.IdHorario = t.IdHorario
                WHERE t.Fecha = @Hoy
                  AND (h.IdMedico = o.IdMedico OR h.IdConsultorio = o.IdConsultorio)
                  AND t.HoraInicio < o.Fin AND t.HoraFin > o.Inicio
            )
            AND NOT EXISTS (
                SELECT 1 FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
                WHERE c.IdPaciente = @Paciente AND t.Fecha = @Hoy
                  AND t.HoraInicio < o.Fin AND t.HoraFin > o.Inicio
            )
            ORDER BY CASE WHEN o.HoraNumero BETWEEN 7 AND 16 THEN 0 ELSE 1 END,
                     o.HoraNumero, o.IdConsultorio, o.IdMedico;

            IF @Medico IS NULL
                THROW 51101, 'No hay suficientes horas pasadas y consultorios sin cruces para 40 pacientes.', 1;

            INSERT INTO HORARIO (IdMedico, IdConsultorio, DiaSemana, HoraInicio, HoraFin)
            VALUES (@Medico, @Consultorio, @Dia, @HoraInicio, @HoraFin);
            SET @Horario = SCOPE_IDENTITY();

            INSERT INTO TURNO (IdHorario, Fecha, HoraInicio, HoraFin, Estado)
            VALUES (@Horario, @Hoy, @HoraInicio, @HoraFin, 'DISPONIBLE');
            SET @Turno = SCOPE_IDENTITY();
        END;

        SET @Contador += 1;
        SET @Estado = CASE @Contador % 5
            WHEN 0 THEN 'CANCELADA'
            WHEN 1 THEN 'PROGRAMADA'
            WHEN 2 THEN 'CONFIRMADA'
            WHEN 3 THEN 'NO ASISTIO'
            ELSE 'PROGRAMADA' END;

        INSERT INTO CITA (IdPaciente, IdTurno, Estado, MotivoCancelacion)
        VALUES (@Paciente, @Turno, @Estado,
            CASE WHEN @Estado = 'CANCELADA'
                 THEN 'Cancelacion de prueba' ELSE NULL END);

        UPDATE TURNO
        SET Estado = CASE WHEN @Estado = 'CANCELADA'
                          THEN 'DISPONIBLE' ELSE 'RESERVADO' END
        WHERE IdTurno = @Turno;

        FETCH NEXT FROM curPac INTO @Paciente;
    END;

    CLOSE curPac;
    DEALLOCATE curPac;

    IF (
        SELECT COUNT(DISTINCT c.IdPaciente)
        FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
        JOIN #ObjetivoHoy o ON o.IdPaciente = c.IdPaciente
        WHERE t.Fecha = @Hoy AND t.HoraFin <= @Ahora
    ) <> 40
        THROW 51102, 'No se alcanzaron las 40 personas con citas en horas pasadas de hoy.', 1;

    COMMIT TRAN;

    SELECT COUNT(DISTINCT c.IdPaciente) AS PacientesDistintosConCitaPasadaHoy,
           COUNT(*) AS TotalCitasPasadasHoy
    FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
    WHERE t.Fecha = CAST(GETDATE() AS DATE)
      AND t.HoraFin <= CAST(GETDATE() AS TIME)
      AND c.IdPaciente IN (SELECT IdPaciente FROM #ObjetivoHoy);

    SELECT c.Estado, COUNT(*) AS Citas, COUNT(DISTINCT c.IdPaciente) AS Pacientes
    FROM CITA c JOIN TURNO t ON t.IdTurno = c.IdTurno
    WHERE t.Fecha = CAST(GETDATE() AS DATE)
      AND t.HoraFin <= CAST(GETDATE() AS TIME)
      AND c.IdPaciente IN (SELECT IdPaciente FROM #ObjetivoHoy)
    GROUP BY c.Estado
    ORDER BY c.Estado;

END TRY
BEGIN CATCH
    IF CURSOR_STATUS('local','curPac') >= 0 CLOSE curPac;
    IF CURSOR_STATUS('local','curPac') >= -1 DEALLOCATE curPac;
    IF @@TRANCOUNT > 0 ROLLBACK TRAN;
    THROW;
END CATCH;
GO

USE master
GO