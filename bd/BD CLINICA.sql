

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
    ORDER BY p.IdPaciente;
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

-- Catalogo_diagnosticos 
CREATE OR ALTER PROC USP_ListarDiagnosticos
AS
BEGIN
    SET NOCOUNT ON;
    SELECT IdDiagnostico, Descripcion, TipoDiagnostico
    FROM DIAGNOSTICO
    ORDER BY IdDiagnostico DESC;
END
GO

-- Selector de atenciones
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

--diagnosticos asociados a una atencion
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
