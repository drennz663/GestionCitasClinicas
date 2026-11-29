

USE master;
GO

IF DB_ID('ClinicaDB') IS NULL
BEGIN
    CREATE DATABASE ClinicaDB;
END
GO


USE ClinicaDB
GO

-- =============================================
-- 1. SEGURO
-- =============================================

IF OBJECT_ID('dbo.SEGURO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.SEGURO (
    IdSeguro INT IDENTITY(1,1) PRIMARY KEY,
    NombreSeguro VARCHAR(100) NOT NULL
);
END
GO

-- =============================================
-- 2. ESPECIALIDAD
-- =============================================

IF OBJECT_ID('dbo.ESPECIALIDAD', 'U') IS NULL
BEGIN
CREATE TABLE dbo.ESPECIALIDAD (
    IdEspecialidad INT IDENTITY(1,1) PRIMARY KEY,
    Descripcion VARCHAR(150) NOT NULL
);
END
GO

-- =============================================
-- 3. PACIENTE
-- =============================================

IF OBJECT_ID('dbo.PACIENTE', 'U') IS NULL
BEGIN
CREATE TABLE dbo.PACIENTE (
    IdPaciente INT IDENTITY(1,1) PRIMARY KEY,
    DNI VARCHAR(8) NOT NULL,
    Nombres VARCHAR(100) NOT NULL,
    ApellidoPaterno VARCHAR(100) NOT NULL,
    ApellidoMaterno VARCHAR(100) NOT NULL,
    FechaNacimiento DATE NOT NULL,
    Sexo CHAR(1) NOT NULL,
    Direccion VARCHAR(200) NOT NULL,
    Telefono VARCHAR(20) NOT NULL,
    Correo VARCHAR(200) NOT NULL,
    IdSeguro INT NOT NULL,

    CONSTRAINT UQ_Paciente_DNI
        UNIQUE (DNI),

    CONSTRAINT CK_Paciente_Sexo
        CHECK (Sexo IN ('M', 'F')),

    CONSTRAINT FK_Paciente_Seguro
        FOREIGN KEY (IdSeguro)
        REFERENCES SEGURO(IdSeguro)
);
END
GO

-- =============================================
-- 4. MEDICO
-- =============================================

IF OBJECT_ID('dbo.MEDICO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.MEDICO (
    IdMedico INT IDENTITY(1,1) PRIMARY KEY,
    DNI VARCHAR(8) NOT NULL,
    Nombres VARCHAR(100) NOT NULL,
    ApellidoPaterno VARCHAR(100) NOT NULL,
    ApellidoMaterno VARCHAR(100) NOT NULL,
    FechaNacimiento DATE NOT NULL,
    Sexo CHAR(1) NOT NULL,
    CMP VARCHAR(20) NOT NULL,
    Activo BIT NOT NULL DEFAULT 1,
    CONSTRAINT UQ_Medico_DNI
        UNIQUE (DNI),

    CONSTRAINT UQ_Medico_CMP
        UNIQUE (CMP),

    CONSTRAINT CK_Medico_Sexo
        CHECK (Sexo IN ('M', 'F'))
);
END
GO

-- =============================================
-- 5. MEDICO_ESPECIALIDAD
-- RELACION MUCHOS A MUCHOS
-- =============================================

IF OBJECT_ID('dbo.MEDICO_ESPECIALIDAD', 'U') IS NULL
BEGIN
CREATE TABLE dbo.MEDICO_ESPECIALIDAD (
    IdMedico INT NOT NULL,
    IdEspecialidad INT NOT NULL,

    CONSTRAINT PK_MedicoEspecialidad
        PRIMARY KEY (IdMedico, IdEspecialidad),

    CONSTRAINT FK_ME_Medico
        FOREIGN KEY (IdMedico)
        REFERENCES MEDICO(IdMedico),

    CONSTRAINT FK_ME_Especialidad
        FOREIGN KEY (IdEspecialidad)
        REFERENCES ESPECIALIDAD(IdEspecialidad)
);
END
GO

-- =============================================
-- 6. CONSULTORIO
-- =============================================

IF OBJECT_ID('dbo.CONSULTORIO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.CONSULTORIO (
    IdConsultorio INT IDENTITY(1,1) PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    Distrito VARCHAR(100) NOT NULL,
    Direccion VARCHAR(200) NOT NULL
);
END
GO

-- =============================================
-- 7. MEDICAMENTO
-- =============================================

IF OBJECT_ID('dbo.MEDICAMENTO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.MEDICAMENTO (
    IdMedicamento INT IDENTITY(1,1) PRIMARY KEY,
    Descripcion VARCHAR(200) NOT NULL
);
END
GO

-- =============================================
-- 8. HORARIO
-- HORARIO HABITUAL DEL MEDICO
-- 1 = LUNES, 7 = DOMINGO
-- =============================================

IF OBJECT_ID('dbo.HORARIO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.HORARIO (
    IdHorario INT IDENTITY(1,1) PRIMARY KEY,
    IdMedico INT NOT NULL,
    IdConsultorio INT NOT NULL,
    DiaSemana INT NOT NULL,
    HoraInicio TIME(0) NOT NULL,
    HoraFin TIME(0) NOT NULL,

    CONSTRAINT FK_Horario_Medico
        FOREIGN KEY (IdMedico)
        REFERENCES MEDICO(IdMedico),

    CONSTRAINT FK_Horario_Consultorio
        FOREIGN KEY (IdConsultorio)
        REFERENCES CONSULTORIO(IdConsultorio),

    CONSTRAINT CK_Horario_DiaSemana
        CHECK (DiaSemana BETWEEN 1 AND 7),

    CONSTRAINT CK_Horario_Horas
        CHECK (HoraInicio < HoraFin)
);
END
GO

-- =============================================
-- 9. TURNO
-- TURNOS POR FECHA Y HORA
-- =============================================

IF OBJECT_ID('dbo.TURNO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.TURNO (
    IdTurno INT IDENTITY(1,1) PRIMARY KEY,
    IdHorario INT NOT NULL,
    Fecha DATE NOT NULL,
    HoraInicio TIME(0) NOT NULL,
    HoraFin TIME(0) NOT NULL,
    Estado VARCHAR(30) NOT NULL
        DEFAULT 'DISPONIBLE',

    CONSTRAINT FK_Turno_Horario
        FOREIGN KEY (IdHorario)
        REFERENCES HORARIO(IdHorario),

    CONSTRAINT CK_Turno_Horas
        CHECK (HoraInicio < HoraFin),

    CONSTRAINT CK_Turno_Estado
        CHECK (
            Estado IN (
                'DISPONIBLE',
                'RESERVADO',
                'BLOQUEADO'
            )
        ),

    CONSTRAINT UQ_Turno_HorarioFechaHora
        UNIQUE (IdHorario, Fecha, HoraInicio)
);
END
GO

-- =============================================
-- 10. CITA
-- RELACION CON PACIENTE Y TURNO
-- =============================================

IF OBJECT_ID('dbo.CITA', 'U') IS NULL
BEGIN
CREATE TABLE dbo.CITA (
    IdCita INT IDENTITY(1,1) PRIMARY KEY,
    IdPaciente INT NOT NULL,
    IdTurno INT NOT NULL,
    Estado VARCHAR(50) NOT NULL DEFAULT 'PROGRAMADA',
    MotivoCancelacion VARCHAR(500) NULL,

    CONSTRAINT FK_Cita_Paciente
        FOREIGN KEY (IdPaciente)
        REFERENCES PACIENTE(IdPaciente),

    CONSTRAINT FK_Cita_Turno
        FOREIGN KEY (IdTurno)
        REFERENCES TURNO(IdTurno),

    CONSTRAINT CK_Cita_Estado
        CHECK (
            Estado IN (
                'PROGRAMADA',
                'CONFIRMADA',
                'ATENDIDA',
                'CANCELADA',
                'NO ASISTIO'
            )
        )
);
END
GO

-- Evitar dos citas activas para el mismo turno
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_Cita_TurnoActivo')
BEGIN
    CREATE UNIQUE INDEX UX_Cita_TurnoActivo
    ON dbo.CITA(IdTurno)
    WHERE Estado IN ('PROGRAMADA', 'CONFIRMADA');
END
GO

-- =============================================
-- 11. ATENCION
-- SOLO SE RELACIONA DIRECTAMENTE CON CITA
-- =============================================

IF OBJECT_ID('dbo.ATENCION', 'U') IS NULL
BEGIN
CREATE TABLE dbo.ATENCION (
    IdAtencion INT IDENTITY(1,1) PRIMARY KEY,
    IdCita INT NOT NULL,
    FechaAtencion DATE NOT NULL,
    Motivo VARCHAR(500) NOT NULL,

    CONSTRAINT FK_Atencion_Cita
        FOREIGN KEY (IdCita)
        REFERENCES CITA(IdCita),

    -- Una cita solamente puede tener una atencion
    CONSTRAINT UQ_Atencion_Cita
        UNIQUE (IdCita)
);
END
GO

-- =============================================
-- 12. HISTORIAL_CLINICO
-- UN HISTORIAL POR PACIENTE
-- =============================================

IF OBJECT_ID('dbo.HISTORIAL_CLINICO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.HISTORIAL_CLINICO (
    IdHistorial INT IDENTITY(1,1) PRIMARY KEY,
    IdPaciente INT NOT NULL,
    FechaCreacion DATETIME NOT NULL
        DEFAULT GETDATE(),
    Antecedentes VARCHAR(MAX),
    TipoSangre VARCHAR(10),

    CONSTRAINT FK_Historial_Paciente
        FOREIGN KEY (IdPaciente)
        REFERENCES PACIENTE(IdPaciente),

    CONSTRAINT UQ_Historial_Paciente
        UNIQUE (IdPaciente)
);
END
GO

-- =============================================
-- 13. DIAGNOSTICO
-- =============================================

IF OBJECT_ID('dbo.DIAGNOSTICO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.DIAGNOSTICO (
    IdDiagnostico INT IDENTITY(1,1) PRIMARY KEY,
    Descripcion VARCHAR(250) NOT NULL,
    TipoDiagnostico VARCHAR(50) NOT NULL
);
END
GO



IF OBJECT_ID('dbo.ATENCION_DIAGNOSTICO', 'U') IS NULL
BEGIN
CREATE TABLE dbo.ATENCION_DIAGNOSTICO (
    IdAtencion INT NOT NULL,
    IdDiagnostico INT NOT NULL,

    CONSTRAINT PK_AtencionDiagnostico
        PRIMARY KEY (IdAtencion, IdDiagnostico),

    CONSTRAINT FK_AD_Atencion
        FOREIGN KEY (IdAtencion)
        REFERENCES ATENCION(IdAtencion),

    CONSTRAINT FK_AD_Diagnostico
        FOREIGN KEY (IdDiagnostico)
        REFERENCES DIAGNOSTICO(IdDiagnostico)
);
END
GO

-- =============================================
-- 15. RECETA
-- =============================================

IF OBJECT_ID('dbo.RECETA', 'U') IS NULL
BEGIN
CREATE TABLE dbo.RECETA (
    IdReceta INT IDENTITY(1,1) PRIMARY KEY,
    IdAtencion INT NOT NULL,
    FechaReceta DATE NOT NULL,

    CONSTRAINT FK_Receta_Atencion
        FOREIGN KEY (IdAtencion)
        REFERENCES ATENCION(IdAtencion)
);
END
GO

-- =============================================
-- 16. DETALLE_RECETA
-- RELACION ENTRE RECETA Y MEDICAMENTO
-- =============================================

IF OBJECT_ID('dbo.DETALLE_RECETA', 'U') IS NULL
BEGIN
CREATE TABLE dbo.DETALLE_RECETA (
    IdDetalleReceta INT IDENTITY(1,1) PRIMARY KEY,
    IdReceta INT NOT NULL,
    IdMedicamento INT NOT NULL,
    Dosis VARCHAR(100) NOT NULL,
    Frecuencia VARCHAR(100) NOT NULL,
    Duracion INT NOT NULL,

    CONSTRAINT FK_DR_Receta
        FOREIGN KEY (IdReceta)
        REFERENCES RECETA(IdReceta),

    CONSTRAINT FK_DR_Medicamento
        FOREIGN KEY (IdMedicamento)
        REFERENCES MEDICAMENTO(IdMedicamento),

    CONSTRAINT CK_DR_Duracion
        CHECK (Duracion > 0)
);
END
GO




CREATE OR ALTER PROCEDURE USP_ListarPacientes
AS
BEGIN
    SELECT p.*, s.NombreSeguro
    FROM PACIENTE p
    INNER JOIN SEGURO s ON p.IdSeguro = s.IdSeguro
    ORDER BY p.Nombres;
END;
GO


CREATE OR ALTER PROC USP_RegistrarPaciente
    @DNI VARCHAR(8),
    @Nombres VARCHAR(100),
    @ApellidoPaterno VARCHAR(100),
    @ApellidoMaterno VARCHAR(100),
    @FechaNacimiento DATE,
    @Sexo VARCHAR(1),
    @Direccion VARCHAR(255),
    @Telefono VARCHAR(20),
    @Correo VARCHAR(150),
    @IdSeguro INT
AS
BEGIN
    INSERT INTO PACIENTE (DNI, Nombres, ApellidoPaterno, ApellidoMaterno, FechaNacimiento, Sexo, Direccion, Telefono, Correo, IdSeguro)
    VALUES (@DNI, @Nombres, @ApellidoPaterno, @ApellidoMaterno, @FechaNacimiento, @Sexo, @Direccion, @Telefono, @Correo, @IdSeguro);
END
GO

CREATE OR ALTER PROC USP_ModificarPaciente
    @IdPaciente INT,
    @Nombres VARCHAR(100),
    @ApellidoPaterno VARCHAR(100),
    @ApellidoMaterno VARCHAR(100),
    @FechaNacimiento DATE,
    @Sexo VARCHAR(1),
    @Direccion VARCHAR(255),
    @Telefono VARCHAR(20),
    @Correo VARCHAR(150),
    @IdSeguro INT
AS
BEGIN
    UPDATE PACIENTE
    SET Nombres = @Nombres,
        ApellidoPaterno = @ApellidoPaterno,
        ApellidoMaterno = @ApellidoMaterno,
        FechaNacimiento = @FechaNacimiento,
        Sexo = @Sexo,
        Direccion = @Direccion,
        Telefono = @Telefono,
        Correo = @Correo,
        IdSeguro = @IdSeguro
    WHERE IdPaciente = @IdPaciente
END
GO

CREATE OR ALTER PROC USP_EliminarPaciente
    @IdPaciente INT
AS
BEGIN
    DELETE FROM PACIENTE
    WHERE IdPaciente = @IdPaciente
END
GO

CREATE OR ALTER PROCEDURE USP_ListarSeguros
AS
BEGIN
    SELECT IdSeguro, NombreSeguro
    FROM SEGURO
    ORDER BY NombreSeguro
END
GO

CREATE OR ALTER PROCEDURE USP_ListarMedicos
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        m.IdMedico,
        m.DNI,
        m.Nombres,
        m.ApellidoPaterno,
        m.ApellidoMaterno,
        m.FechaNacimiento,
        m.Sexo,
        m.CMP,
        m.Activo,

        e.IdEspecialidad,
        e.Descripcion AS DescripcionEspecialidad

    FROM MEDICO m

    LEFT JOIN MEDICO_ESPECIALIDAD me
        ON m.IdMedico = me.IdMedico

    LEFT JOIN ESPECIALIDAD e
        ON me.IdEspecialidad = e.IdEspecialidad

    ORDER BY m.IdMedico;
END;
GO

CREATE OR ALTER PROC USP_ListarCitas
AS
BEGIN
    SELECT
        -- CITA
        c.IdCita,
        c.IdPaciente,
        c.IdTurno,
        c.Estado,
        c.MotivoCancelacion,
        -- PACIENTE
        p.DNI AS DniPaciente,
        p.Nombres AS NombresPaciente,
        p.ApellidoPaterno AS PaternoPaciente,
        p.ApellidoMaterno AS MaternoPaciente,
        p.FechaNacimiento,
        p.Sexo AS SexoPaciente,
        p.Direccion AS DireccionPaciente,
        p.Telefono,
        p.Correo,
        p.IdSeguro,
        s.NombreSeguro,
        -- MEDICO
        m.IdMedico,
        m.DNI AS DniMedico,
        m.Nombres AS NombresMedico,
        m.ApellidoPaterno AS PaternoMedico,
        m.ApellidoMaterno AS MaternoMedico,
        m.FechaNacimiento AS FechaNacimientoMedico,
        m.Sexo AS SexoMedico,
        m.CMP,
        m.Activo,
        -- CONSULTORIO
        co.IdConsultorio,
        co.Nombre AS NombreConsultorio,
        co.Distrito,
        co.Direccion AS DireccionConsultorio,
        -- HORARIO
        h.IdHorario,
        h.DiaSemana,
        h.HoraInicio AS InicioHorario,
        h.HoraFin AS FinHorario,
        -- TURNO
        t.Fecha,
        t.HoraInicio,
        t.HoraFin,
        t.Estado AS EstadoTurno
    FROM CITA c
    INNER JOIN PACIENTE p ON c.IdPaciente = p.IdPaciente
    INNER JOIN SEGURO s ON p.IdSeguro = s.IdSeguro
    INNER JOIN TURNO t ON c.IdTurno = t.IdTurno
    INNER JOIN HORARIO h ON t.IdHorario = h.IdHorario
    INNER JOIN MEDICO m ON h.IdMedico = m.IdMedico
    INNER JOIN CONSULTORIO co ON h.IdConsultorio = co.IdConsultorio
    ORDER BY c.IdCita
END
GO

CREATE OR ALTER PROC USP_RegistrarCita
    @IdPaciente INT,
    @IdTurno INT,
    @Estado VARCHAR(50)
AS
BEGIN
    INSERT INTO CITA (IdPaciente, IdTurno, Estado)
    VALUES (@IdPaciente, @IdTurno, @Estado);

    UPDATE TURNO
    SET Estado = 'RESERVADO'
    WHERE IdTurno = @IdTurno
END
GO

CREATE OR ALTER PROC USP_ModificarCita
    @IdCita INT,
    @IdPaciente INT,
    @IdTurno INT,
    @Estado VARCHAR(50)
AS
BEGIN
    UPDATE CITA
    SET IdPaciente = @IdPaciente,
        IdTurno = @IdTurno,
        Estado = @Estado
    WHERE IdCita = @IdCita
END
GO

CREATE OR ALTER PROC USP_CancelarCita
    @IdCita INT,
    @Motivo VARCHAR(500)
AS
BEGIN
    UPDATE CITA
    SET Estado = 'CANCELADA',
        MotivoCancelacion = @Motivo
    WHERE IdCita = @IdCita
END
GO

CREATE OR ALTER PROC USP_CancelarCita
    @IdCita INT,
    @Motivo VARCHAR(500)
AS
BEGIN
    DECLARE @IdTurno INT;

    SELECT @IdTurno = IdTurno
    FROM CITA
    WHERE IdCita = @IdCita
      AND Estado IN ('PROGRAMADA', 'CONFIRMADA');

    UPDATE CITA
    SET Estado = 'CANCELADA',
        MotivoCancelacion = @Motivo
    WHERE IdCita = @IdCita
      AND Estado IN ('PROGRAMADA', 'CONFIRMADA');

    UPDATE TURNO
    SET Estado = 'DISPONIBLE'
    WHERE IdTurno = @IdTurno
      AND Estado = 'RESERVADO'
      AND NOT EXISTS (SELECT 1 FROM CITA WHERE IdTurno = @IdTurno AND Estado IN ('PROGRAMADA', 'CONFIRMADA'))
END
GO

CREATE OR ALTER PROC USP_ListarTurnosDisponibles
    @IdMedico INT,
    @IdConsultorio INT,
    @Fecha DATE
AS
BEGIN
    SELECT
        t.IdTurno,
        t.Fecha,
        t.HoraInicio,
        t.HoraFin
    FROM TURNO t
    INNER JOIN HORARIO h ON t.IdHorario = h.IdHorario
    WHERE h.IdMedico = @IdMedico
      AND h.IdConsultorio = @IdConsultorio
      AND t.Fecha = @Fecha
      AND t.Estado = 'DISPONIBLE'
      AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno = t.IdTurno AND c.Estado IN ('PROGRAMADA', 'CONFIRMADA'))
    ORDER BY t.HoraInicio
END
GO

CREATE OR ALTER PROC USP_ListarTurnosDisponibles
    @IdMedico INT,
    @IdConsultorio INT,
    @Fecha DATE,
    @IdTurnoActual INT
AS
BEGIN
    SELECT
        t.IdTurno,
        t.HoraInicio,
        t.HoraFin,
        t.Estado,
        h.IdHorario,
        h.DiaSemana,
        h.HoraInicio AS InicioHorario,
        h.HoraFin AS FinHorario
    FROM TURNO t
    INNER JOIN HORARIO h ON t.IdHorario = h.IdHorario
    WHERE h.IdMedico = @IdMedico
      AND h.IdConsultorio = @IdConsultorio
      AND t.Fecha = @Fecha
      AND ((t.Estado = 'DISPONIBLE'
           AND NOT EXISTS (SELECT 1 FROM CITA c WHERE c.IdTurno = t.IdTurno AND c.Estado IN ('PROGRAMADA', 'CONFIRMADA')))
           OR t.IdTurno = @IdTurnoActual)
    ORDER BY t.HoraInicio
END
GO

CREATE OR ALTER PROC USP_ListarConsultorios
AS
BEGIN
    SELECT IdConsultorio, Nombre, Distrito, Direccion
    FROM CONSULTORIO
    ORDER BY Nombre;
END
GO

CREATE OR ALTER PROC USP_ObtenerMotivoCancelacion
    @IdCita INT
AS
BEGIN
    SELECT MotivoCancelacion
    FROM CITA
    WHERE IdCita = @IdCita;
END
GO


CREATE OR ALTER PROCEDURE USP_ListarHistorial
AS
BEGIN
    SET NOCOUNT ON;

    SELECT h.IdHistorial,p.DNI,
p.Nombres,
p.ApellidoPaterno,
p.ApellidoMaterno,h.FechaCreacion,h.Antecedentes,h.TipoSangre FROM HISTORIAL_CLINICO h INNER JOIN PACIENTE p ON h.IdPaciente = p.IdPaciente
    ORDER BY h.IdHistorial;
END;
GO

-- Jenny Graciela Guambuguete Solozano
CREATE OR ALTER PROC USP_RegistrarDiagnostico
    @Descripcion VARCHAR(250),
    @TipoDiagnostico VARCHAR(50)
AS
BEGIN
    SET NOCOUNT ON;

    SET @Descripcion = LTRIM(RTRIM(@Descripcion));
    SET @TipoDiagnostico = UPPER(LTRIM(RTRIM(@TipoDiagnostico)));

    IF @Descripcion = '' OR @TipoDiagnostico = ''
    BEGIN
        RAISERROR('La descripcion y el tipo de diagnostico son obligatorios.', 16, 1);
        RETURN;
    END

    IF EXISTS (SELECT 1 FROM DIAGNOSTICO
               WHERE Descripcion = @Descripcion
                 AND TipoDiagnostico = @TipoDiagnostico)
    BEGIN
        RAISERROR('Ya existe un diagnostico con la misma descripcion y tipo.', 16, 1);
        RETURN;
    END

    INSERT INTO DIAGNOSTICO (Descripcion, TipoDiagnostico)
    VALUES (@Descripcion, @TipoDiagnostico);

    SELECT SCOPE_IDENTITY() AS IdDiagnostico;
END

GO

CREATE OR ALTER PROC USP_ListarDiagnosticos
AS
BEGIN
    SET NOCOUNT ON;
    SELECT IdDiagnostico, Descripcion, TipoDiagnostico
    FROM DIAGNOSTICO
    ORDER BY IdDiagnostico DESC;
END
GO

CREATE OR ALTER PROC USP_ListarAtencionesResumen
AS
BEGIN
    SET NOCOUNT ON;
    SELECT a.IdAtencion,
           a.FechaAtencion,
           a.Motivo,
           p.DNI,
           p.Nombres + ' ' + p.ApellidoPaterno + ' ' + p.ApellidoMaterno AS Paciente
    FROM ATENCION a
    INNER JOIN CITA c ON a.IdCita = c.IdCita
    INNER JOIN PACIENTE p ON c.IdPaciente = p.IdPaciente
    ORDER BY a.FechaAtencion DESC, a.IdAtencion DESC;
END
GO

CREATE OR ALTER PROC USP_ListarDiagnosticosPorAtencion
    @IdAtencion INT
AS
BEGIN

    SET NOCOUNT ON;
    SELECT d.IdDiagnostico, d.Descripcion, d.TipoDiagnostico
    FROM ATENCION_DIAGNOSTICO ad
    INNER JOIN DIAGNOSTICO d ON ad.IdDiagnostico = d.IdDiagnostico
    WHERE ad.IdAtencion = @IdAtencion
    ORDER BY d.IdDiagnostico;
END
GO
        




-- REGISTRAR CONSULTORIO
CREATE OR ALTER PROC USP_RegistrarConsultorio
    @Nombre VARCHAR(100),
    @Distrito VARCHAR(100),
    @Direccion VARCHAR(200)
AS
BEGIN
    INSERT INTO CONSULTORIO (Nombre, Distrito, Direccion)
    VALUES (@Nombre, @Distrito, @Direccion)
END
GO

-- MODIFICAR CONSULTORIO
CREATE OR ALTER PROC USP_ModificarConsultorio
    @IdConsultorio INT,
    @Nombre VARCHAR(100),
    @Distrito VARCHAR(100),
    @Direccion VARCHAR(200)
AS
BEGIN
    UPDATE CONSULTORIO
    SET Nombre = @Nombre,
        Distrito = @Distrito,
        Direccion = @Direccion
    WHERE IdConsultorio = @IdConsultorio
END
GO

-- LISTAR HORARIOS
CREATE OR ALTER PROC USP_ListarHorarios
AS
BEGIN
    SELECT IdHorario, IdMedico, IdConsultorio,
           DiaSemana, HoraInicio, HoraFin
    FROM HORARIO
    ORDER BY IdMedico, DiaSemana, HoraInicio
END
GO

-- REGISTRAR HORARIO
CREATE OR ALTER PROC USP_RegistrarHorario
    @IdMedico INT,
    @IdConsultorio INT,
    @DiaSemana INT,
    @HoraInicio TIME,
    @HoraFin TIME
AS
BEGIN
    IF @DiaSemana NOT BETWEEN 1 AND 7
       OR @HoraInicio >= @HoraFin
       OR NOT EXISTS (
           SELECT 1 FROM MEDICO
           WHERE IdMedico = @IdMedico AND Activo = 1
       )
       OR NOT EXISTS (
           SELECT 1 FROM CONSULTORIO
           WHERE IdConsultorio = @IdConsultorio
       )
       OR EXISTS (
           SELECT 1 FROM HORARIO
           WHERE DiaSemana = @DiaSemana
             AND HoraInicio < @HoraFin
             AND HoraFin > @HoraInicio
             AND (IdMedico = @IdMedico OR IdConsultorio = @IdConsultorio)
       )
    BEGIN
        SELECT 0 AS Resultado
        RETURN
    END

    INSERT INTO HORARIO (IdMedico, IdConsultorio, DiaSemana, HoraInicio, HoraFin)
    VALUES (@IdMedico, @IdConsultorio, @DiaSemana, @HoraInicio, @HoraFin);
    SELECT 1 AS Resultado
END
GO

-- MODIFICAR HORARIO (RF-12)
CREATE OR ALTER PROC USP_ModificarHorario
    @IdHorario INT,
    @IdMedico INT,
    @IdConsultorio INT,
    @DiaSemana INT,
    @HoraInicio TIME,
    @HoraFin TIME
AS
BEGIN
    IF @DiaSemana NOT BETWEEN 1 AND 7
       OR @HoraInicio >= @HoraFin
       OR NOT EXISTS (
           SELECT 1 FROM HORARIO
           WHERE IdHorario = @IdHorario
       )
       OR NOT EXISTS (
           SELECT 1 FROM MEDICO
           WHERE IdMedico = @IdMedico
       )
       OR NOT EXISTS (
           SELECT 1 FROM CONSULTORIO
           WHERE IdConsultorio = @IdConsultorio
       )
       OR EXISTS (
           SELECT 1 FROM TURNO
           WHERE IdHorario = @IdHorario
       )
       OR EXISTS (
           SELECT 1 FROM HORARIO
           WHERE IdHorario <> @IdHorario
             AND DiaSemana = @DiaSemana
             AND HoraInicio < @HoraFin
             AND HoraFin > @HoraInicio
             AND (IdMedico = @IdMedico OR IdConsultorio = @IdConsultorio)
       )
    BEGIN
        SELECT 0 AS Resultado
        RETURN;
    END

    UPDATE HORARIO
    SET IdMedico = @IdMedico,
        IdConsultorio = @IdConsultorio,
        DiaSemana = @DiaSemana,
        HoraInicio = @HoraInicio,
        HoraFin = @HoraFin
    WHERE IdHorario = @IdHorario

    SELECT 1 AS Resultado
END
GO

-- LISTAR TURNOS DE UN HORARIO
CREATE OR ALTER PROC USP_ListarTurnosHorario
    @IdHorario INT
AS
BEGIN
    SELECT IdTurno, Fecha, HoraInicio, HoraFin, Estado
    FROM TURNO
    WHERE IdHorario = @IdHorario
    ORDER BY Fecha, HoraInicio
END
GO

-- GENERAR TURNOS
CREATE OR ALTER PROC USP_GenerarTurnos
    @IdHorario INT,
    @Fecha DATE,
    @Minutos INT
AS
BEGIN
    SET NOCOUNT ON
    DECLARE @Inicio TIME, @Fin TIME, @Generados INT = 0;

    SELECT @Inicio = HoraInicio, @Fin = HoraFin FROM HORARIO WHERE IdHorario = @IdHorario;

    IF @Inicio IS NULL OR @Minutos <= 0
    BEGIN
        SELECT 0 AS Generados;
        RETURN;
    END

    WHILE DATEADD(MINUTE, @Minutos, @Inicio) <= @Fin
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM TURNO
            WHERE IdHorario = @IdHorario
              AND Fecha = @Fecha
              AND HoraInicio < DATEADD(MINUTE, @Minutos, @Inicio)
              AND HoraFin > @Inicio
        )
        BEGIN
            INSERT INTO TURNO (IdHorario, Fecha, HoraInicio, HoraFin, Estado)
            VALUES (@IdHorario, @Fecha, @Inicio,
                    DATEADD(MINUTE, @Minutos, @Inicio), 'DISPONIBLE');

            SET @Generados = @Generados + 1;
        END

        SET @Inicio = DATEADD(MINUTE, @Minutos, @Inicio)
    END
    SELECT @Generados AS Generados
END
GO

CREATE OR ALTER PROC USP_EliminarHorario
    @IdHorario INT
AS
BEGIN
    DELETE FROM HORARIO
    WHERE IdHorario = @IdHorario
    AND NOT EXISTS (
        SELECT 1 FROM TURNO
        WHERE IdHorario = @IdHorario
    )
END
GO

--RF-26
-- REGISTRAR ATENCION
CREATE OR ALTER PROC USP_RegistrarAtencion
    @IdCita INT,
    @FechaAtencion DATE,
    @Motivo VARCHAR(500),
    @IdAtencion INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET @IdAtencion = NULL;

    IF EXISTS (
        SELECT IdCita FROM CITA
        WHERE IdCita = @IdCita
          AND Estado IN ('PROGRAMADA', 'CONFIRMADA'))
    BEGIN
        --RF-27
        INSERT INTO ATENCION (IdCita, FechaAtencion, Motivo)
        VALUES (@IdCita, @FechaAtencion, @Motivo);

        SET @IdAtencion = SCOPE_IDENTITY();

        UPDATE CITA
        SET Estado = 'ATENDIDA'
        WHERE IdCita = @IdCita
    END
END
GO

--RF-32
-- ASOCIAR DIAGNOSTICO
CREATE OR ALTER PROC USP_AgregarDiagnosticoAtencion
    @IdAtencion INT,
    @IdDiagnostico INT
AS
BEGIN
    INSERT INTO ATENCION_DIAGNOSTICO (IdAtencion, IdDiagnostico)
    VALUES (@IdAtencion, @IdDiagnostico)
END
GO



-- CONSULTAR ATENCION DE UNA CITA
CREATE OR ALTER PROC USP_ObtenerAtencionPorCita
    @IdCita INT
AS
BEGIN
    SELECT IdAtencion, FechaAtencion, Motivo
    FROM ATENCION
    WHERE IdCita = @IdCita;
END
GO

-- CONSULTAR MEDICAMENTOS RECETADOS
CREATE OR ALTER PROC USP_ListarRecetaPorAtencion
    @IdAtencion INT
AS
BEGIN
    SELECT m.Descripcion, d.Dosis, d.Frecuencia, d.Duracion
    FROM RECETA r
    INNER JOIN DETALLE_RECETA d ON r.IdReceta = d.IdReceta
    INNER JOIN MEDICAMENTO m ON d.IdMedicamento = m.IdMedicamento
    WHERE r.IdAtencion = @IdAtencion
    ORDER BY d.IdDetalleReceta;
END
GO

CREATE OR ALTER PROC USP_ListarAtencionesResumen
AS
BEGIN
    SET NOCOUNT ON;
SELECT a.IdAtencion,
       a.FechaAtencion,
       a.Motivo,
       p.DNI,
       p.Nombres + ' ' + p.ApellidoPaterno + ' ' + p.ApellidoMaterno AS Paciente
FROM ATENCION a
         INNER JOIN CITA c ON a.IdCita = c.IdCita
         INNER JOIN PACIENTE p ON c.IdPaciente = p.IdPaciente
ORDER BY a.FechaAtencion DESC, a.IdAtencion DESC;
END
GO

CREATE OR ALTER PROC USP_ListarDiagnosticosPorAtencion
    @IdAtencion INT
AS
BEGIN
    SET NOCOUNT ON;
SELECT d.IdDiagnostico, d.Descripcion, d.TipoDiagnostico
FROM ATENCION_DIAGNOSTICO ad
         INNER JOIN DIAGNOSTICO d ON ad.IdDiagnostico = d.IdDiagnostico
WHERE ad.IdAtencion = @IdAtencion
ORDER BY d.IdDiagnostico;
END
GO


CREATE OR ALTER PROC USP_ListarRecetasPorDni
    @DNI VARCHAR(8)
AS
BEGIN
    SET NOCOUNT ON;
SELECT r.IdReceta, r.FechaReceta, m.Descripcion, dr.Dosis, dr.Frecuencia, dr.Duracion
FROM PACIENTE p
         INNER JOIN CITA c ON c.IdPaciente = p.IdPaciente
         INNER JOIN ATENCION a ON a.IdCita = c.IdCita
         INNER JOIN RECETA r ON r.IdAtencion = a.IdAtencion
         INNER JOIN DETALLE_RECETA dr ON dr.IdReceta = r.IdReceta
         INNER JOIN MEDICAMENTO m ON m.IdMedicamento = dr.IdMedicamento
WHERE p.DNI = @DNI
ORDER BY r.FechaReceta DESC, r.IdReceta DESC, dr.IdDetalleReceta;
END
GO

CREATE OR ALTER PROC USP_ListarMedicamentosPorAtencion
    @IdAtencion INT
AS
BEGIN
    SET NOCOUNT ON;
SELECT r.IdReceta, r.FechaReceta, m.Descripcion, dr.Dosis, dr.Frecuencia, dr.Duracion
FROM RECETA r
         INNER JOIN DETALLE_RECETA dr ON dr.IdReceta = r.IdReceta
         INNER JOIN MEDICAMENTO m ON m.IdMedicamento = dr.IdMedicamento
WHERE r.IdAtencion = @IdAtencion
ORDER BY r.IdReceta, dr.IdDetalleReceta;
END
GO



CREATE OR ALTER PROC USP_MarcarNoAsistio
    @IdCita INT
AS
BEGIN
    UPDATE CITA
    SET Estado = 'NO ASISTIO'
    WHERE IdCita = @IdCita
      AND Estado IN ('PROGRAMADA', 'CONFIRMADA')
      AND EXISTS (
          SELECT t.IdTurno
          FROM TURNO t
          WHERE t.IdTurno = CITA.IdTurno
            AND DATEADD(
                SECOND,
                DATEDIFF(SECOND, CAST('00:00:00' AS TIME), t.HoraFin),
                CAST(t.Fecha AS DATETIME2)
            ) < SYSDATETIME()
      );
END
GO


CREATE OR ALTER PROC USP_ResumenInicio
AS
BEGIN
    SELECT
        (SELECT COUNT(*) FROM PACIENTE) AS Pacientes,
        (SELECT COUNT(*) FROM MEDICO WHERE Activo = 1) AS Medicos,
        (SELECT COUNT(*)
         FROM CITA c
         INNER JOIN TURNO t ON c.IdTurno = t.IdTurno
         WHERE t.Fecha = CAST(GETDATE() AS DATE)
           AND c.Estado IN ('PROGRAMADA', 'CONFIRMADA')) AS CitasHoy,
        (SELECT COUNT(*) FROM ATENCION) AS Atenciones;
END
GO


CREATE OR ALTER PROC USP_RegistrarReceta
    @IdAtencion INT,
    @FechaReceta DATE,
    @IdReceta INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO RECETA (IdAtencion, FechaReceta)
    VALUES (@IdAtencion, @FechaReceta)

    SET @IdReceta = SCOPE_IDENTITY()
END
GO
-- REGISTRAR MEDICAMENTO DE LA RECETA
CREATE OR ALTER PROC USP_RegistrarDetalleReceta
    @IdReceta INT,
    @IdMedicamento INT,
    @Dosis VARCHAR(100),
    @Frecuencia VARCHAR(100),
    @Duracion INT
AS
BEGIN
    INSERT INTO DETALLE_RECETA (IdReceta, IdMedicamento, Dosis, Frecuencia, Duracion)
    VALUES (@IdReceta, @IdMedicamento, @Dosis, @Frecuencia, @Duracion);
END
GO
   
CREATE OR ALTER PROC USP_ReporteRecetas
AS
BEGIN
    SELECT
        r.IdReceta,
        r.FechaReceta,
        p.Nombres + ' ' + p.ApellidoPaterno + ' ' + p.ApellidoMaterno AS Paciente,
        m.Descripcion,
        dr.Dosis,
        dr.Frecuencia,
        dr.Duracion
    FROM RECETA r
    INNER JOIN ATENCION a ON r.IdAtencion = a.IdAtencion
    INNER JOIN CITA c ON a.IdCita = c.IdCita
    INNER JOIN PACIENTE p ON c.IdPaciente = p.IdPaciente
    INNER JOIN DETALLE_RECETA dr ON r.IdReceta = dr.IdReceta
    INNER JOIN MEDICAMENTO m ON dr.IdMedicamento = m.IdMedicamento
    ORDER BY r.FechaReceta DESC, r.IdReceta DESC
END
GO


USE ClinicaDB;
GO

CREATE OR ALTER PROC USP_ReporteDiagnosticosFrecuentes
AS
BEGIN
    SELECT
        d.IdDiagnostico,
        d.Descripcion,
        d.TipoDiagnostico,
        COUNT(*) AS Cantidad
    FROM ATENCION_DIAGNOSTICO ad
    INNER JOIN DIAGNOSTICO d
        ON ad.IdDiagnostico = d.IdDiagnostico
    GROUP BY
        d.IdDiagnostico,
        d.Descripcion,
        d.TipoDiagnostico
    ORDER BY Cantidad DESC, d.Descripcion
END
GO


USE ClinicaDB;
GO

CREATE OR ALTER PROC USP_ListarFechasDisponibles
    @IdMedico INT,
    @IdConsultorio INT,
    @IdTurnoActual INT = -1
AS
BEGIN
    SELECT DISTINCT t.Fecha
    FROM TURNO t
    INNER JOIN HORARIO h ON t.IdHorario = h.IdHorario
    WHERE h.IdMedico = @IdMedico
      AND h.IdConsultorio = @IdConsultorio
      AND (( t.Estado = 'DISPONIBLE'
                AND (t.Fecha > CAST(GETDATE() AS DATE)
                    OR (t.Fecha = CAST(GETDATE() AS DATE)
                        AND t.HoraInicio >= CAST(GETDATE() AS TIME))))
            OR t.IdTurno = @IdTurnoActual)
    ORDER BY t.Fecha
END
GO


USE master;
GO