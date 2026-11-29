use master
GO
USE ClinicaDB;
GO

-- Completa hasta 40 PACIENTES DISTINTOS de prueba con al menos una cita
-- en horas YA FINALIZADAS de HOY. No elimina ni modifica citas existentes.
-- Ejecutar despues del script principal de datos de prueba.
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