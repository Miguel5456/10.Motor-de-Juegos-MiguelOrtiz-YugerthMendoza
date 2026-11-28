
package com.motorjuegos.persistencia;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;


public class ConexionBD {

    private static final String RUTA_BD =
            Path.of(
                    System.getProperty(
                            "motorjuegos.db",
                            Path.of(System.getProperty("user.dir"), "motorjuegos.db")
                                    .toString()
                    )
            ).toAbsolutePath().toString();

    private static final String URL =
            "jdbc:sqlite:" + RUTA_BD;

    private ConexionBD() {
    }

    public static Connection conectar() throws SQLException {
        Connection conexion = DriverManager.getConnection(URL);

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        }

        return conexion;
    }

    public static void inicializarBD() {

        String sql = """
                CREATE TABLE IF NOT EXISTS jugadores (
                    id INTEGER PRIMARY KEY,
                    nombre_usuario TEXT NOT NULL,
                    correo TEXT NOT NULL UNIQUE,
                    perfil_nombre TEXT,
                    avatar TEXT,
                    descripcion TEXT,
                    partidas_jugadas INTEGER DEFAULT 0,
                    victorias INTEGER DEFAULT 0,
                    derrotas INTEGER DEFAULT 0,
                    puntos INTEGER DEFAULT 0
                );
                
                """;



        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement()) {

            sentencia.execute(sql);


// =========================================
// MIGRACIÓN: CONTADOR DE EMPATES
// =========================================

            boolean tieneColumnaEmpates = false;

            try (ResultSet columnas = sentencia.executeQuery(
                    "PRAGMA table_info(jugadores)")) {

                while (columnas.next()) {
                    if ("empates".equalsIgnoreCase(
                            columnas.getString("name"))) {
                        tieneColumnaEmpates = true;
                        break;
                    }
                }
            }

            if (!tieneColumnaEmpates) {
                sentencia.execute("""
        ALTER TABLE jugadores
        ADD COLUMN empates INTEGER NOT NULL DEFAULT 0
    """);
            }
            // =========================================
// MIGRACIÓN: COSMÉTICOS DEL PERFIL
// =========================================

            boolean tieneMarco = false;
            boolean tieneFondo = false;

            try (ResultSet columnas = sentencia.executeQuery(
                    "PRAGMA table_info(jugadores)")) {

                while (columnas.next()) {

                    String nombreColumna = columnas.getString("name");

                    if ("marco".equalsIgnoreCase(nombreColumna)) {
                        tieneMarco = true;
                    }

                    if ("fondo".equalsIgnoreCase(nombreColumna)) {
                        tieneFondo = true;
                    }
                }
            }

            if (!tieneMarco) {
                sentencia.execute("""
        ALTER TABLE jugadores
        ADD COLUMN marco TEXT NOT NULL DEFAULT 'marco_default'
    """);
            }

            if (!tieneFondo) {
                sentencia.execute("""
        ALTER TABLE jugadores
        ADD COLUMN fondo TEXT NOT NULL DEFAULT 'fondo_default'
    """);
            }

            // =================================
// TABLA DE CUENTAS Y AUTENTICACIÓN
// =================================
            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS cuentas (
        jugador_id INTEGER PRIMARY KEY,
        password_hash BLOB NOT NULL,
        salt BLOB NOT NULL,
        iteraciones INTEGER NOT NULL,
        fecha_creacion TEXT DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (jugador_id) REFERENCES jugadores(id)
            ON DELETE CASCADE
    );
    """);

            // =================================
// TABLA DE MENSAJES PRIVADOS
// =================================
            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS mensajes (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        remitente_id INTEGER NOT NULL,
        destinatario_id INTEGER NOT NULL,
        contenido TEXT NOT NULL,
        fecha_envio TEXT DEFAULT CURRENT_TIMESTAMP,
        leido INTEGER DEFAULT 0,

        FOREIGN KEY (remitente_id)
            REFERENCES jugadores(id),

        FOREIGN KEY (destinatario_id)
            REFERENCES jugadores(id)
    );
    """);

            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS partidas (
        id INTEGER PRIMARY KEY,
        nombre TEXT NOT NULL,
        capacidad_maxima INTEGER NOT NULL,
        regla_nombre TEXT NOT NULL,
        regla_descripcion TEXT,
        estado TEXT NOT NULL,
        ganador_id INTEGER,
        puntuacion INTEGER,
        FOREIGN KEY (ganador_id) REFERENCES jugadores(id)
    );
    """);

            // =================================
            // TABLA DE MENSAJES DE COMUNIDADES
            // =================================
            sentencia.execute("""
                CREATE TABLE IF NOT EXISTS mensajes_comunidad (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    comunidad_id INTEGER NOT NULL,
                    remitente_id INTEGER NOT NULL,
                    contenido TEXT NOT NULL,
                    fecha_envio TEXT DEFAULT CURRENT_TIMESTAMP,

                    FOREIGN KEY (comunidad_id)
                        REFERENCES comunidades(id)
                        ON DELETE CASCADE,

                    FOREIGN KEY (remitente_id)
                        REFERENCES jugadores(id)
                );
            """);

            sentencia.execute("""
                CREATE INDEX IF NOT EXISTS idx_mensajes_comunidad
                ON mensajes_comunidad(comunidad_id, fecha_envio);
            """);

            // =========================================
            // MIGRACIÓN: RESULTADOS EMPATADOS
            // =========================================

            boolean tieneColumnaEmpate = false;

            try (ResultSet columnas = sentencia.executeQuery(
                    "PRAGMA table_info(partidas)")) {

                while (columnas.next()) {
                    if ("empate".equalsIgnoreCase(
                            columnas.getString("name"))) {
                        tieneColumnaEmpate = true;
                        break;
                    }
                }
            }

            if (!tieneColumnaEmpate) {
                sentencia.execute("""
                ALTER TABLE partidas
                ADD COLUMN empate INTEGER NOT NULL DEFAULT 0
            """);
            }

            // =========================================
// MIGRACIÓN: CONFIGURACIÓN DE MINIJUEGOS
// =========================================

            boolean tieneTipoMinijuego = false;
            boolean tieneModalidadMinijuego = false;

            try (ResultSet columnas = sentencia.executeQuery(
                    "PRAGMA table_info(partidas)")) {

                while (columnas.next()) {

                    String nombreColumna = columnas.getString("name");

                    if ("tipo_minijuego".equalsIgnoreCase(nombreColumna)) {
                        tieneTipoMinijuego = true;
                    }

                    if ("modalidad_minijuego".equalsIgnoreCase(nombreColumna)) {
                        tieneModalidadMinijuego = true;
                    }
                }
            }

            if (!tieneTipoMinijuego) {
                sentencia.execute("""
        ALTER TABLE partidas
        ADD COLUMN tipo_minijuego TEXT NOT NULL
        DEFAULT 'SIN_MINIJUEGO'
    """);
            }

            if (!tieneModalidadMinijuego) {
                sentencia.execute("""
        ALTER TABLE partidas
        ADD COLUMN modalidad_minijuego TEXT NOT NULL
        DEFAULT 'CASUAL'
    """);
            }

            System.out.println(
                    "Migración de configuración de minijuegos verificada correctamente."
            );

            // =================================
// MIGRACIÓN: ANFITRIÓN DE LA PARTIDA
// =================================
            boolean existeAnfitrion = false;

            try (ResultSet columnas = sentencia.executeQuery(
                    "PRAGMA table_info(partidas)")) {

                while (columnas.next()) {
                    if ("anfitrion_id".equalsIgnoreCase(
                            columnas.getString("name"))) {
                        existeAnfitrion = true;
                        break;
                    }
                }
            }

            if (!existeAnfitrion) {
                sentencia.execute("""
        ALTER TABLE partidas
        ADD COLUMN anfitrion_id INTEGER
        REFERENCES jugadores(id)
    """);

                System.out.println(
                        "Migración aplicada: columna anfitrion_id agregada."
                );
            }


            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS partida_jugadores (
        partida_id INTEGER NOT NULL,
        jugador_id INTEGER NOT NULL,
        PRIMARY KEY (partida_id, jugador_id),
        FOREIGN KEY (partida_id) REFERENCES partidas(id)
            ON DELETE CASCADE,
        FOREIGN KEY (jugador_id) REFERENCES jugadores(id)
    );
    """);
// =========================================
// TABLA DE PUBLICACIONES DEL MERCADO
// =========================================

            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS publicaciones_mercado (
        id INTEGER PRIMARY KEY AUTOINCREMENT,

        vendedor_id INTEGER NOT NULL,
        articulo_id INTEGER NOT NULL,

        cantidad INTEGER NOT NULL
            CHECK (cantidad > 0),

        precio_unitario INTEGER NOT NULL
            CHECK (precio_unitario > 0),

        estado TEXT NOT NULL DEFAULT 'ACTIVA'
            CHECK (estado IN ('ACTIVA', 'VENDIDA', 'CANCELADA')),

        fecha_publicacion TEXT DEFAULT CURRENT_TIMESTAMP,

        FOREIGN KEY (vendedor_id)
            REFERENCES jugadores(id)
            ON DELETE CASCADE,

        FOREIGN KEY (articulo_id)
            REFERENCES articulos(id)
    );
    """);
            // =================================
// TABLA DE COMUNIDADES
// =================================
            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS comunidades (
        id INTEGER PRIMARY KEY,
        nombre TEXT NOT NULL,
        descripcion TEXT,
        capacidad_maxima INTEGER NOT NULL
    );
    """);


            // =================================
            // MIGRACIÓN: DATOS GEOGRÁFICOS Y CREADOR
            // =================================

            boolean tienePais = false;
            boolean tieneDepartamento = false;
            boolean tieneCiudad = false;
            boolean tieneCreadorId = false;

            try (java.sql.ResultSet columnas =
                         sentencia.executeQuery("PRAGMA table_info(comunidades)")) {

                while (columnas.next()) {

                    String nombreColumna = columnas.getString("name");

                    switch (nombreColumna) {
                        case "pais" ->
                                tienePais = true;
                        case "departamento" ->
                                tieneDepartamento = true;
                        case "ciudad" ->
                                tieneCiudad = true;
                        case "creador_id" ->
                                tieneCreadorId = true;
                    }
                }
            }

            if (!tienePais) {
                sentencia.execute(
                        "ALTER TABLE comunidades ADD COLUMN pais TEXT DEFAULT ''"
                );
            }

            if (!tieneDepartamento) {
                sentencia.execute(
                        "ALTER TABLE comunidades ADD COLUMN departamento TEXT DEFAULT ''"
                );
            }

            if (!tieneCiudad) {
                sentencia.execute(
                        "ALTER TABLE comunidades ADD COLUMN ciudad TEXT DEFAULT ''"
                );
            }

            if (!tieneCreadorId) {
                sentencia.execute(
                        "ALTER TABLE comunidades ADD COLUMN creador_id INTEGER"
                );
            }

            System.out.println(
                    "Migración de comunidades verificada correctamente."
            );


// =================================
// RELACIÓN COMUNIDADES - JUGADORES
// =================================
            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS comunidad_jugadores (
        comunidad_id INTEGER NOT NULL,
        jugador_id INTEGER NOT NULL,
        PRIMARY KEY (comunidad_id, jugador_id),
        FOREIGN KEY (comunidad_id) REFERENCES comunidades(id)
            ON DELETE CASCADE,
        FOREIGN KEY (jugador_id) REFERENCES jugadores(id)
    );
    """);
// =================================
// TABLAS DE ECONOMÍA VIRTUAL
// =================================

            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS billeteras (
        jugador_id INTEGER PRIMARY KEY,
        saldo INTEGER NOT NULL DEFAULT 0
            CHECK (saldo >= 0),
        fecha_creacion TEXT DEFAULT CURRENT_TIMESTAMP,
        fecha_actualizacion TEXT DEFAULT CURRENT_TIMESTAMP,

        FOREIGN KEY (jugador_id)
            REFERENCES jugadores(id)
    );
    """);

            // =========================================
// TABLA DE ARTICULOS
// =========================================

            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS articulos (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        nombre TEXT NOT NULL,
        descripcion TEXT,
        categoria TEXT NOT NULL,
        precio INTEGER NOT NULL CHECK (precio >= 0),
        rareza TEXT NOT NULL DEFAULT 'COMUN',
        imagen TEXT,
        disponible INTEGER NOT NULL DEFAULT 1
            CHECK (disponible IN (0, 1)),
        fecha_creacion TEXT DEFAULT CURRENT_TIMESTAMP
    )
""");// =========================================
// TABLA DE INVENTARIO
// =========================================

            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS inventario (
        jugador_id INTEGER NOT NULL,
        articulo_id INTEGER NOT NULL,
        cantidad INTEGER NOT NULL CHECK (cantidad > 0),
        fecha_adquisicion TEXT DEFAULT CURRENT_TIMESTAMP,

        PRIMARY KEY (jugador_id, articulo_id),

        FOREIGN KEY (jugador_id)
            REFERENCES jugadores(id),

        FOREIGN KEY (articulo_id)
            REFERENCES articulos(id)
    )
""");
            // =========================================
// INDICE DE INVENTARIO
// =========================================

            sentencia.execute("""
    CREATE INDEX IF NOT EXISTS idx_inventario_articulo
    ON inventario(articulo_id)
""");

            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS movimientos_economicos (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        jugador_id INTEGER NOT NULL,
        tipo TEXT NOT NULL
            CHECK (tipo IN ('CREDITO', 'DEBITO')),
        concepto TEXT NOT NULL,
        cantidad INTEGER NOT NULL
            CHECK (cantidad > 0),
        saldo_anterior INTEGER NOT NULL
            CHECK (saldo_anterior >= 0),
        saldo_posterior INTEGER NOT NULL
            CHECK (saldo_posterior >= 0),
        referencia TEXT,
        fecha TEXT DEFAULT CURRENT_TIMESTAMP,

        FOREIGN KEY (jugador_id)
            REFERENCES jugadores(id)
    );
    """);

            sentencia.execute("""
    CREATE INDEX IF NOT EXISTS idx_movimientos_jugador_fecha
    ON movimientos_economicos(jugador_id, fecha DESC);
    """);
            // =================================
// TABLA DE RECOMPENSAS
// =================================
            sentencia.execute("""
    CREATE TABLE IF NOT EXISTS recompensas (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        nombre TEXT NOT NULL,
        descripcion TEXT,
        tipo TEXT NOT NULL,
        cantidad INTEGER NOT NULL,
        tipo_bono TEXT,
        beneficio TEXT,
        jugador_id INTEGER,
entregada INTEGER DEFAULT 0,
referencia TEXT,
FOREIGN KEY (jugador_id) REFERENCES jugadores(id)
    );
    """);
// =================================
// MIGRACIÓN: FECHA DE ENTREGA
// =================================
            boolean tieneFechaEntrega = false;

            try (ResultSet columnas = sentencia.executeQuery(
                    "PRAGMA table_info(recompensas)")) {

                while (columnas.next()) {
                    if ("fecha_entrega".equalsIgnoreCase(
                            columnas.getString("name"))) {

                        tieneFechaEntrega = true;
                        break;
                    }
                }
            }

            if (!tieneFechaEntrega) {
                sentencia.execute("""
            ALTER TABLE recompensas
            ADD COLUMN fecha_entrega TEXT
            """);

                System.out.println(
                        "Migración aplicada: columna fecha_entrega agregada."
                );
            }

            // =================================
// MIGRACIÓN: REFERENCIA DE RECOMPENSA
// =================================
            boolean tieneReferencia = false;

            try (ResultSet columnas = sentencia.executeQuery(
                    "PRAGMA table_info(recompensas)")) {

                while (columnas.next()) {
                    if ("referencia".equalsIgnoreCase(
                            columnas.getString("name"))) {

                        tieneReferencia = true;
                        break;
                    }
                }
            }

            if (!tieneReferencia) {
                sentencia.execute("""
        ALTER TABLE recompensas
        ADD COLUMN referencia TEXT
        """);

                System.out.println(
                        "Migración aplicada: columna referencia agregada."
                );
            }

// =================================
// ÍNDICE ÚNICO: EVITAR RECOMPENSAS DUPLICADAS
// =================================
            sentencia.execute("""
    CREATE UNIQUE INDEX IF NOT EXISTS
    idx_recompensas_jugador_referencia
    ON recompensas(jugador_id, referencia)
    WHERE referencia IS NOT NULL;
    """);


            System.out.println("Base de datos inicializada correctamente.");
            System.out.println("Ubicación: " + RUTA_BD);

        } catch (SQLException e) {
            System.err.println("Error al inicializar la base de datos:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        inicializarBD();
    }
}

