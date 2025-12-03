package com.example.proyectointegrador1.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Placa;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.models.Usuario;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "maquinaria_db";
    private static final int DATABASE_VERSION = 6;
    
    // Tabla usuarios
    private static final String TABLE_USUARIOS = "usuarios";
    private static final String COL_USUARIO_ID = "id";
    private static final String COL_USUARIO_NOMBRE = "nombre";
    private static final String COL_USUARIO_EMAIL = "email";
    private static final String COL_USUARIO_TELEFONO = "telefono";
    private static final String COL_USUARIO_USERNAME = "usuario";
    private static final String COL_USUARIO_PASSWORD = "password";
    private static final String COL_USUARIO_ROL = "rol";
    private static final String COL_USUARIO_FECHA = "fechaRegistro";
    private static final String COL_USUARIO_VERIFICADO = "verificado";
    private static final String COL_USUARIO_VER_COMO_CLIENTE = "verComoCliente";
    
    // Tabla maquinarias
    private static final String TABLE_MAQUINARIAS = "maquinarias";
    private static final String COL_MAQ_ID = "id";
    private static final String COL_MAQ_NOMBRE = "nombre";
    private static final String COL_MAQ_TIPO = "tipo";
    private static final String COL_MAQ_CATEGORIA = "categoria";
    private static final String COL_MAQ_DESCRIPCION = "descripcion";
    private static final String COL_MAQ_PRECIO = "precioPorDia";
    private static final String COL_MAQ_UBICACION = "ubicacion";
    private static final String COL_MAQ_PRESTADOR_ID = "prestadorId";
    private static final String COL_MAQ_IMAGENES = "imagenes";
    private static final String COL_MAQ_FECHA_INICIO_DISPONIBLE = "fechaInicioDisponible";
    private static final String COL_MAQ_FECHA_FIN_DISPONIBLE = "fechaFinDisponible";
    private static final String COL_MAQ_ESTADO = "estado";
    private static final String COL_MAQ_METODO_PAGO = "metodoPago";
    private static final String COL_MAQ_AREA_HECTAREAS = "areaHectareas";
    private static final String COL_MAQ_PLACAS = "placas";
    private static final String COL_MAQ_FECHA = "fechaCreacion";
    
    // Tabla reservas
    private static final String TABLE_RESERVAS = "reservas";
    private static final String COL_RES_ID = "id";
    private static final String COL_RES_CLIENTE_ID = "clienteId";
    private static final String COL_RES_MAQ_ID = "maquinariaId";
    private static final String COL_RES_FECHA_INICIO = "fechaInicio";
    private static final String COL_RES_FECHA_FIN = "fechaFin";
    private static final String COL_RES_DIAS = "dias";
    private static final String COL_RES_PRECIO_TOTAL = "precioTotal";
    private static final String COL_RES_ESTADO = "estado";
    private static final String COL_RES_FECHA = "fechaCreacion";
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    private Gson gson = new Gson();

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
//CUENTA CLIENTE ROBERTO 123456
    //prstador julio 123456
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Crear tabla usuarios
        String createUsuariosTable = "CREATE TABLE " + TABLE_USUARIOS + " (" +
                COL_USUARIO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USUARIO_NOMBRE + " TEXT NOT NULL, " +
                COL_USUARIO_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_USUARIO_TELEFONO + " TEXT, " +
                COL_USUARIO_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_USUARIO_PASSWORD + " TEXT NOT NULL, " +
                COL_USUARIO_ROL + " TEXT NOT NULL, " +
                COL_USUARIO_FECHA + " TEXT, " +
                COL_USUARIO_VERIFICADO + " INTEGER DEFAULT 0, " +
                COL_USUARIO_VER_COMO_CLIENTE + " INTEGER DEFAULT 0" +
                ")";
        db.execSQL(createUsuariosTable);

        // Crear tabla maquinarias
        String createMaquinariasTable = "CREATE TABLE " + TABLE_MAQUINARIAS + " (" +
                COL_MAQ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MAQ_NOMBRE + " TEXT NOT NULL, " +
                COL_MAQ_TIPO + " TEXT, " +
                COL_MAQ_CATEGORIA + " TEXT, " +
                COL_MAQ_DESCRIPCION + " TEXT, " +
                COL_MAQ_PRECIO + " REAL, " +
                COL_MAQ_UBICACION + " TEXT, " +
                COL_MAQ_PRESTADOR_ID + " INTEGER, " +
                COL_MAQ_IMAGENES + " TEXT, " +
                COL_MAQ_FECHA_INICIO_DISPONIBLE + " TEXT, " +
                COL_MAQ_FECHA_FIN_DISPONIBLE + " TEXT, " +
                COL_MAQ_ESTADO + " TEXT DEFAULT 'DISPONIBLE', " +
                COL_MAQ_METODO_PAGO + " TEXT, " +
                COL_MAQ_AREA_HECTAREAS + " REAL DEFAULT 0, " +
                COL_MAQ_PLACAS + " TEXT DEFAULT '[]', " +
                COL_MAQ_FECHA + " TEXT" +
                ")";
        db.execSQL(createMaquinariasTable);

        // Crear tabla reservas
        String createReservasTable = "CREATE TABLE " + TABLE_RESERVAS + " (" +
                COL_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_RES_CLIENTE_ID + " INTEGER NOT NULL, " +
                COL_RES_MAQ_ID + " INTEGER NOT NULL, " +
                COL_RES_FECHA_INICIO + " TEXT, " +
                COL_RES_FECHA_FIN + " TEXT, " +
                COL_RES_DIAS + " INTEGER, " +
                COL_RES_PRECIO_TOTAL + " REAL, " +
                COL_RES_ESTADO + " TEXT DEFAULT 'PENDIENTE', " +
                COL_RES_FECHA + " TEXT" +
                ")";
        db.execSQL(createReservasTable);
        
        // Insertar datos de ejemplo
        insertarDatosEjemplo(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Agregar columna imagenes si no existe
            try {
                db.execSQL("ALTER TABLE " + TABLE_MAQUINARIAS + " ADD COLUMN " + COL_MAQ_IMAGENES + " TEXT DEFAULT '[]'");
                android.util.Log.d("DatabaseHelper", "Columna imagenes agregada exitosamente");
            } catch (Exception e) {
                // Si la columna ya existe, ignorar el error
                android.util.Log.d("DatabaseHelper", "Columna imagenes ya existe o error: " + e.getMessage());
            }
        }
        if (oldVersion < 3) {
            // Agregar columnas de fechas disponibles
            try {
                db.execSQL("ALTER TABLE " + TABLE_MAQUINARIAS + " ADD COLUMN " + COL_MAQ_FECHA_INICIO_DISPONIBLE + " TEXT");
                android.util.Log.d("DatabaseHelper", "Columna fechaInicioDisponible agregada exitosamente");
            } catch (Exception e) {
                android.util.Log.d("DatabaseHelper", "Columna fechaInicioDisponible ya existe o error: " + e.getMessage());
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_MAQUINARIAS + " ADD COLUMN " + COL_MAQ_FECHA_FIN_DISPONIBLE + " TEXT");
                android.util.Log.d("DatabaseHelper", "Columna fechaFinDisponible agregada exitosamente");
            } catch (Exception e) {
                android.util.Log.d("DatabaseHelper", "Columna fechaFinDisponible ya existe o error: " + e.getMessage());
            }
        }
        if (oldVersion < 4) {
            // Agregar columna de placas
            try {
                db.execSQL("ALTER TABLE " + TABLE_MAQUINARIAS + " ADD COLUMN " + COL_MAQ_PLACAS + " TEXT DEFAULT '[]'");
                android.util.Log.d("DatabaseHelper", "Columna placas agregada exitosamente");
            } catch (Exception e) {
                android.util.Log.d("DatabaseHelper", "Columna placas ya existe o error: " + e.getMessage());
            }
        }
        if (oldVersion < 5) {
            // Agregar columnas de metodoPago y areaHectareas
            try {
                db.execSQL("ALTER TABLE " + TABLE_MAQUINARIAS + " ADD COLUMN " + COL_MAQ_METODO_PAGO + " TEXT");
                android.util.Log.d("DatabaseHelper", "Columna metodoPago agregada exitosamente");
            } catch (Exception e) {
                android.util.Log.d("DatabaseHelper", "Columna metodoPago ya existe o error: " + e.getMessage());
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_MAQUINARIAS + " ADD COLUMN " + COL_MAQ_AREA_HECTAREAS + " REAL DEFAULT 0");
                android.util.Log.d("DatabaseHelper", "Columna areaHectareas agregada exitosamente");
            } catch (Exception e) {
                android.util.Log.d("DatabaseHelper", "Columna areaHectareas ya existe o error: " + e.getMessage());
            }
        }
        if (oldVersion < 6) {
            // Agregar columnas de verificación y verComoCliente
            try {
                db.execSQL("ALTER TABLE " + TABLE_USUARIOS + " ADD COLUMN " + COL_USUARIO_VERIFICADO + " INTEGER DEFAULT 0");
                android.util.Log.d("DatabaseHelper", "Columna verificado agregada exitosamente");
            } catch (Exception e) {
                android.util.Log.d("DatabaseHelper", "Columna verificado ya existe o error: " + e.getMessage());
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_USUARIOS + " ADD COLUMN " + COL_USUARIO_VER_COMO_CLIENTE + " INTEGER DEFAULT 0");
                android.util.Log.d("DatabaseHelper", "Columna verComoCliente agregada exitosamente");
            } catch (Exception e) {
                android.util.Log.d("DatabaseHelper", "Columna verComoCliente ya existe o error: " + e.getMessage());
            }
        }
    }

    private void insertarDatosEjemplo(SQLiteDatabase db) {
        // Usuario 1 - Prestador
        ContentValues u1 = new ContentValues();
        u1.put(COL_USUARIO_NOMBRE, "Juan Pérez");
        u1.put(COL_USUARIO_EMAIL, "prestador@ejemplo.com");
        u1.put(COL_USUARIO_TELEFONO, "70012345");
        u1.put(COL_USUARIO_USERNAME, "prestador");
        u1.put(COL_USUARIO_PASSWORD, "123456"); // Contraseña simple para pruebas
        u1.put(COL_USUARIO_ROL, "PRESTADOR");
        u1.put(COL_USUARIO_FECHA, dateFormat.format(new Date()));
        db.insert(TABLE_USUARIOS, null, u1);

        // Usuario 2 - Cliente
        ContentValues u2 = new ContentValues();
        u2.put(COL_USUARIO_NOMBRE, "María García");
        u2.put(COL_USUARIO_EMAIL, "cliente@ejemplo.com");
        u2.put(COL_USUARIO_TELEFONO, "70067890");
        u2.put(COL_USUARIO_USERNAME, "cliente");
        u2.put(COL_USUARIO_PASSWORD, "123456"); // Contraseña simple para pruebas
        u2.put(COL_USUARIO_ROL, "CLIENTE");
        u2.put(COL_USUARIO_FECHA, dateFormat.format(new Date()));
        db.insert(TABLE_USUARIOS, null, u2);

        // Usuario 3 - Prestador 2
        ContentValues u3 = new ContentValues();
        u3.put(COL_USUARIO_NOMBRE, "Carlos Rodríguez");
        u3.put(COL_USUARIO_EMAIL, "prestador2@ejemplo.com");
        u3.put(COL_USUARIO_TELEFONO, "70011111");
        u3.put(COL_USUARIO_USERNAME, "prestador2");
        u3.put(COL_USUARIO_PASSWORD, "123456"); // Contraseña simple para pruebas
        u3.put(COL_USUARIO_ROL, "PRESTADOR");
        u3.put(COL_USUARIO_FECHA, dateFormat.format(new Date()));
        db.insert(TABLE_USUARIOS, null, u3);

        // Usuario 4 - Cliente 2
        ContentValues u4 = new ContentValues();
        u4.put(COL_USUARIO_NOMBRE, "Ana López");
        u4.put(COL_USUARIO_EMAIL, "cliente2@ejemplo.com");
        u4.put(COL_USUARIO_TELEFONO, "70022222");
        u4.put(COL_USUARIO_USERNAME, "cliente2");
        u4.put(COL_USUARIO_PASSWORD, "123456"); // Contraseña simple para pruebas
        u4.put(COL_USUARIO_ROL, "CLIENTE");
        u4.put(COL_USUARIO_FECHA, dateFormat.format(new Date()));
        db.insert(TABLE_USUARIOS, null, u4);

        // Las maquinarias de ejemplo han sido eliminadas
        // Los usuarios pueden publicar sus propias maquinarias
    }

    // ========== MÉTODOS PARA USUARIOS ==========
    
    public long insertUsuario(Usuario usuario, String hashedPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USUARIO_NOMBRE, usuario.getNombre());
        values.put(COL_USUARIO_EMAIL, usuario.getEmail());
        values.put(COL_USUARIO_TELEFONO, usuario.getTelefono());
        values.put(COL_USUARIO_USERNAME, usuario.getUsuario());
        values.put(COL_USUARIO_PASSWORD, hashedPassword);
        values.put(COL_USUARIO_ROL, usuario.getRol());
        values.put(COL_USUARIO_FECHA, dateFormat.format(usuario.getFechaRegistro()));
        values.put(COL_USUARIO_VERIFICADO, usuario.isVerificado() ? 1 : 0);
        values.put(COL_USUARIO_VER_COMO_CLIENTE, usuario.isVerComoCliente() ? 1 : 0);
        long id = db.insert(TABLE_USUARIOS, null, values);
        db.close();
        return id;
    }

    public Usuario getUsuarioByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, null, COL_USUARIO_EMAIL + "=?", 
                new String[]{email}, null, null, null);
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = cursorToUsuario(cursor);
        }
        cursor.close();
        db.close();
        return usuario;
    }

    public Usuario getUsuarioByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, null, COL_USUARIO_USERNAME + "=?", 
                new String[]{username}, null, null, null);
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = cursorToUsuario(cursor);
        }
        cursor.close();
        db.close();
        return usuario;
    }

    public Usuario login(String emailOrUsername, String hashedPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, null, 
                "(" + COL_USUARIO_EMAIL + "=? OR " + COL_USUARIO_USERNAME + "=?) AND " + COL_USUARIO_PASSWORD + "=?", 
                new String[]{emailOrUsername, emailOrUsername, hashedPassword}, null, null, null);
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = cursorToUsuario(cursor);
        }
        cursor.close();
        db.close();
        return usuario;
    }

    public List<Usuario> getAllUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, null, null, null, null, null, COL_USUARIO_FECHA + " DESC");
        if (cursor.moveToFirst()) {
            do {
                Usuario usuario = cursorToUsuario(cursor);
                if (usuario != null) {
                    usuarios.add(usuario);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usuarios;
    }

    private Usuario cursorToUsuario(Cursor cursor) {
        try {
            Usuario usuario = new Usuario();
            usuario.setId(String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COL_USUARIO_ID))));
            usuario.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_NOMBRE)));
            usuario.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_EMAIL)));
            usuario.setTelefono(cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_TELEFONO)));
            usuario.setUsuario(cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_USERNAME)));
            usuario.setRol(cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_ROL)));
            try {
                String fechaStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_FECHA));
                usuario.setFechaRegistro(dateFormat.parse(fechaStr));
            } catch (Exception e) {
                usuario.setFechaRegistro(new Date());
            }
            // Leer campos de verificación (pueden no existir en versiones antiguas)
            try {
                int verificadoIndex = cursor.getColumnIndex(COL_USUARIO_VERIFICADO);
                if (verificadoIndex >= 0) {
                    usuario.setVerificado(cursor.getInt(verificadoIndex) == 1);
                }
            } catch (Exception e) {
                usuario.setVerificado(false);
            }
            try {
                int verComoClienteIndex = cursor.getColumnIndex(COL_USUARIO_VER_COMO_CLIENTE);
                if (verComoClienteIndex >= 0) {
                    usuario.setVerComoCliente(cursor.getInt(verComoClienteIndex) == 1);
                }
            } catch (Exception e) {
                usuario.setVerComoCliente(false);
            }
            return usuario;
        } catch (Exception e) {
            return null;
        }
    }

    // Actualizar estado de verificación de un prestador
    public void updateVerificacionUsuario(long usuarioId, boolean verificado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USUARIO_VERIFICADO, verificado ? 1 : 0);
        db.update(TABLE_USUARIOS, values, COL_USUARIO_ID + "=?", new String[]{String.valueOf(usuarioId)});
        db.close();
    }

    // Actualizar estado de verComoCliente de un prestador
    public void updateVerComoClienteUsuario(long usuarioId, boolean verComoCliente) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USUARIO_VER_COMO_CLIENTE, verComoCliente ? 1 : 0);
        db.update(TABLE_USUARIOS, values, COL_USUARIO_ID + "=?", new String[]{String.valueOf(usuarioId)});
        db.close();
    }

    // Obtener usuario por ID
    public Usuario getUsuarioById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, null, COL_USUARIO_ID + "=?", 
                new String[]{String.valueOf(id)}, null, null, null);
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = cursorToUsuario(cursor);
        }
        cursor.close();
        db.close();
        return usuario;
    }

    // Obtener todos los prestadores
    public List<Usuario> getPrestadores() {
        List<Usuario> prestadores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, null, COL_USUARIO_ROL + "=?", 
                new String[]{Usuario.ROL_PRESTADOR}, null, null, COL_USUARIO_FECHA + " DESC");
        if (cursor.moveToFirst()) {
            do {
                Usuario usuario = cursorToUsuario(cursor);
                if (usuario != null) {
                    prestadores.add(usuario);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return prestadores;
    }

    // Obtener prestadores no verificados
    public List<Usuario> getPrestadoresNoVerificados() {
        List<Usuario> prestadores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USUARIOS, null, 
                COL_USUARIO_ROL + "=? AND (" + COL_USUARIO_VERIFICADO + "=0 OR " + COL_USUARIO_VERIFICADO + " IS NULL)", 
                new String[]{Usuario.ROL_PRESTADOR}, null, null, COL_USUARIO_FECHA + " DESC");
        if (cursor.moveToFirst()) {
            do {
                Usuario usuario = cursorToUsuario(cursor);
                if (usuario != null && !usuario.isVerificado()) {
                    prestadores.add(usuario);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return prestadores;
    }

    // ========== MÉTODOS PARA MAQUINARIAS ==========
    
    public List<Maquinaria> getAllMaquinarias() {
        List<Maquinaria> maquinarias = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MAQUINARIAS, null, COL_MAQ_ESTADO + "=?", 
                new String[]{"DISPONIBLE"}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Maquinaria maquinaria = cursorToMaquinaria(cursor);
                if (maquinaria != null) {
                    maquinarias.add(maquinaria);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return maquinarias;
    }

    public List<Maquinaria> getMaquinariasByCategoria(String categoria) {
        List<Maquinaria> maquinarias = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MAQUINARIAS, null, 
                COL_MAQ_CATEGORIA + "=? AND " + COL_MAQ_ESTADO + "=?", 
                new String[]{categoria, "DISPONIBLE"}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                maquinarias.add(cursorToMaquinaria(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return maquinarias;
    }

    public Maquinaria getMaquinariaById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MAQUINARIAS, null, COL_MAQ_ID + "=?", 
                new String[]{String.valueOf(id)}, null, null, null);
        Maquinaria maquinaria = null;
        if (cursor.moveToFirst()) {
            maquinaria = cursorToMaquinaria(cursor);
        }
        cursor.close();
        db.close();
        return maquinaria;
    }

    public List<Maquinaria> searchMaquinarias(String searchText) {
        List<Maquinaria> maquinarias = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MAQUINARIAS, null, 
                COL_MAQ_ESTADO + "=? AND (" + COL_MAQ_NOMBRE + " LIKE ? OR " + COL_MAQ_DESCRIPCION + " LIKE ?)", 
                new String[]{"DISPONIBLE", "%" + searchText + "%", "%" + searchText + "%"}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Maquinaria maquinaria = cursorToMaquinaria(cursor);
                if (maquinaria != null) {
                    maquinarias.add(maquinaria);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return maquinarias;
    }

    public List<Maquinaria> getMaquinariasByPrestador(long prestadorId) {
        List<Maquinaria> maquinarias = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        android.util.Log.d("DatabaseHelper", "Buscando maquinarias para prestadorId: " + prestadorId);
        
        Cursor cursor = db.query(TABLE_MAQUINARIAS, null, 
                COL_MAQ_PRESTADOR_ID + "=?", 
                new String[]{String.valueOf(prestadorId)}, null, null, COL_MAQ_FECHA + " DESC");
        
        int count = cursor.getCount();
        android.util.Log.d("DatabaseHelper", "Maquinarias encontradas en BD: " + count);
        
        if (cursor.moveToFirst()) {
            do {
                Maquinaria maquinaria = cursorToMaquinaria(cursor);
                if (maquinaria != null) {
                    maquinarias.add(maquinaria);
                    android.util.Log.d("DatabaseHelper", "  - Agregada: " + maquinaria.getNombre() + " (ID: " + maquinaria.getId() + ")");
                } else {
                    android.util.Log.w("DatabaseHelper", "  - Maquinaria null, saltando");
                }
            } while (cursor.moveToNext());
        }
        
        android.util.Log.d("DatabaseHelper", "Total maquinarias retornadas: " + maquinarias.size());
        cursor.close();
        db.close();
        return maquinarias;
    }

    public long insertMaquinaria(Maquinaria maquinaria) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MAQ_NOMBRE, maquinaria.getNombre());
        values.put(COL_MAQ_TIPO, maquinaria.getTipo());
        values.put(COL_MAQ_CATEGORIA, maquinaria.getCategoria());
        values.put(COL_MAQ_DESCRIPCION, maquinaria.getDescripcion());
        values.put(COL_MAQ_PRECIO, maquinaria.getPrecioPorDia());
        values.put(COL_MAQ_UBICACION, maquinaria.getUbicacion());
        if (maquinaria.getPrestadorId() != null && !maquinaria.getPrestadorId().isEmpty()) {
            try {
                long prestadorIdLong = Long.parseLong(maquinaria.getPrestadorId());
                values.put(COL_MAQ_PRESTADOR_ID, prestadorIdLong);
                android.util.Log.d("DatabaseHelper", "Guardando maquinaria con prestadorId: " + prestadorIdLong);
            } catch (NumberFormatException e) {
                android.util.Log.e("DatabaseHelper", "Error parseando prestadorId: " + maquinaria.getPrestadorId());
            }
        } else {
            android.util.Log.w("DatabaseHelper", "⚠ prestadorId es null o vacío al insertar maquinaria: " + maquinaria.getNombre());
        }
        // Guardar imágenes como JSON
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            values.put(COL_MAQ_IMAGENES, gson.toJson(maquinaria.getImagenes()));
        } else {
            values.put(COL_MAQ_IMAGENES, "[]");
        }
        // Guardar placas como JSON
        if (maquinaria.getPlacas() != null && !maquinaria.getPlacas().isEmpty()) {
            values.put(COL_MAQ_PLACAS, gson.toJson(maquinaria.getPlacas()));
            android.util.Log.d("DatabaseHelper", "Guardando placas: " + gson.toJson(maquinaria.getPlacas()));
        } else {
            values.put(COL_MAQ_PLACAS, "[]");
        }
        // Guardar fechas disponibles
        if (maquinaria.getFechasDisponibles() != null && !maquinaria.getFechasDisponibles().isEmpty() && maquinaria.getFechasDisponibles().size() >= 2) {
            Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
            Date fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
            values.put(COL_MAQ_FECHA_INICIO_DISPONIBLE, dateFormat.format(fechaInicio));
            values.put(COL_MAQ_FECHA_FIN_DISPONIBLE, dateFormat.format(fechaFin));
        }
        // Guardar método de pago
        if (maquinaria.getMetodoPago() != null && !maquinaria.getMetodoPago().isEmpty()) {
            values.put(COL_MAQ_METODO_PAGO, maquinaria.getMetodoPago());
        }
        // Guardar área en hectáreas
        values.put(COL_MAQ_AREA_HECTAREAS, maquinaria.getAreaHectareas());
        // Asegurar que el estado sea DISPONIBLE
        String estado = maquinaria.getEstado();
        if (estado == null || estado.isEmpty()) {
            estado = Maquinaria.ESTADO_DISPONIBLE;
        }
        values.put(COL_MAQ_ESTADO, estado);
        values.put(COL_MAQ_FECHA, dateFormat.format(maquinaria.getFechaCreacion()));
        
        long id = -1;
        try {
            id = db.insert(TABLE_MAQUINARIAS, null, values);
            android.util.Log.d("DatabaseHelper", "Maquinaria insertada con ID: " + id + ", Nombre: " + maquinaria.getNombre() + ", Categoría: " + maquinaria.getCategoria() + ", Estado: " + estado + ", Método Pago: " + (maquinaria.getMetodoPago() != null ? maquinaria.getMetodoPago() : "null"));
            if (id > 0) {
                android.util.Log.d("DatabaseHelper", "✓ Maquinaria guardada exitosamente con ID: " + id);
            } else {
                android.util.Log.e("DatabaseHelper", "✗ ERROR: No se pudo insertar la maquinaria, ID retornado: " + id);
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "✗ EXCEPCIÓN al insertar maquinaria: " + e.getMessage(), e);
            e.printStackTrace();
        } finally {
            db.close();
        }
        return id;
    }

    public boolean updateMaquinaria(Maquinaria maquinaria) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MAQ_NOMBRE, maquinaria.getNombre());
        values.put(COL_MAQ_TIPO, maquinaria.getTipo());
        values.put(COL_MAQ_CATEGORIA, maquinaria.getCategoria());
        values.put(COL_MAQ_DESCRIPCION, maquinaria.getDescripcion());
        values.put(COL_MAQ_PRECIO, maquinaria.getPrecioPorDia());
        values.put(COL_MAQ_UBICACION, maquinaria.getUbicacion());
        if (maquinaria.getPrestadorId() != null && !maquinaria.getPrestadorId().isEmpty()) {
            try {
                values.put(COL_MAQ_PRESTADOR_ID, Long.parseLong(maquinaria.getPrestadorId()));
            } catch (NumberFormatException e) {
                android.util.Log.e("DatabaseHelper", "Error parseando prestadorId en update: " + maquinaria.getPrestadorId());
            }
        }
        // Guardar imágenes como JSON
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            values.put(COL_MAQ_IMAGENES, gson.toJson(maquinaria.getImagenes()));
        } else {
            values.put(COL_MAQ_IMAGENES, "[]");
        }
        // Guardar placas como JSON
        if (maquinaria.getPlacas() != null && !maquinaria.getPlacas().isEmpty()) {
            values.put(COL_MAQ_PLACAS, gson.toJson(maquinaria.getPlacas()));
        } else {
            values.put(COL_MAQ_PLACAS, "[]");
        }
        // Guardar fechas disponibles
        if (maquinaria.getFechasDisponibles() != null && !maquinaria.getFechasDisponibles().isEmpty() && maquinaria.getFechasDisponibles().size() >= 2) {
            Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
            Date fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
            values.put(COL_MAQ_FECHA_INICIO_DISPONIBLE, dateFormat.format(fechaInicio));
            values.put(COL_MAQ_FECHA_FIN_DISPONIBLE, dateFormat.format(fechaFin));
        }
        // Guardar método de pago
        if (maquinaria.getMetodoPago() != null && !maquinaria.getMetodoPago().isEmpty()) {
            values.put(COL_MAQ_METODO_PAGO, maquinaria.getMetodoPago());
        }
        // Guardar área en hectáreas
        values.put(COL_MAQ_AREA_HECTAREAS, maquinaria.getAreaHectareas());
        // Estado
        String estado = maquinaria.getEstado();
        if (estado == null || estado.isEmpty()) {
            estado = Maquinaria.ESTADO_DISPONIBLE;
        }
        values.put(COL_MAQ_ESTADO, estado);
        // No actualizamos fechaCreacion
        
        int rowsAffected = db.update(TABLE_MAQUINARIAS, values, COL_MAQ_ID + "=?", 
                new String[]{maquinaria.getId()});
        db.close();
        return rowsAffected > 0;
    }

    public boolean deleteMaquinaria(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_MAQUINARIAS, COL_MAQ_ID + "=?", 
                new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    private Maquinaria cursorToMaquinaria(Cursor cursor) {
        try {
            Maquinaria maquinaria = new Maquinaria();
            maquinaria.setId(String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COL_MAQ_ID))));
            maquinaria.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_NOMBRE)));
            maquinaria.setTipo(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_TIPO)));
            maquinaria.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_CATEGORIA)));
            maquinaria.setDescripcion(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_DESCRIPCION)));
            maquinaria.setPrecioPorDia(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_MAQ_PRECIO)));
            maquinaria.setUbicacion(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_UBICACION)));
            maquinaria.setPrestadorId(String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COL_MAQ_PRESTADOR_ID))));
            // Leer imágenes desde JSON
            try {
                String imagenesJson = cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_IMAGENES));
                if (imagenesJson != null && !imagenesJson.isEmpty() && !imagenesJson.equals("[]")) {
                    Type listType = new TypeToken<List<String>>(){}.getType();
                    List<String> imagenes = gson.fromJson(imagenesJson, listType);
                    maquinaria.setImagenes(imagenes != null ? imagenes : new ArrayList<>());
                } else {
                    maquinaria.setImagenes(new ArrayList<>());
                }
            } catch (Exception e) {
                maquinaria.setImagenes(new ArrayList<>());
            }
            // Leer placas desde JSON
            try {
                int colIndexPlacas = cursor.getColumnIndex(COL_MAQ_PLACAS);
                if (colIndexPlacas >= 0) {
                    String placasJson = cursor.getString(colIndexPlacas);
                    if (placasJson != null && !placasJson.isEmpty() && !placasJson.equals("[]")) {
                        Type listTypePlacas = new TypeToken<List<Placa>>(){}.getType();
                        List<Placa> placas = gson.fromJson(placasJson, listTypePlacas);
                        maquinaria.setPlacas(placas != null ? placas : new ArrayList<>());
                    } else {
                        maquinaria.setPlacas(new ArrayList<>());
                    }
                } else {
                    maquinaria.setPlacas(new ArrayList<>());
                }
            } catch (Exception e) {
                android.util.Log.e("DatabaseHelper", "Error leyendo placas: " + e.getMessage());
                maquinaria.setPlacas(new ArrayList<>());
            }
            maquinaria.setEstado(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_ESTADO)));
            // Leer método de pago
            try {
                int colIndexMetodoPago = cursor.getColumnIndex(COL_MAQ_METODO_PAGO);
                if (colIndexMetodoPago >= 0) {
                    String metodoPago = cursor.getString(colIndexMetodoPago);
                    maquinaria.setMetodoPago(metodoPago);
                }
            } catch (Exception e) {
                android.util.Log.e("DatabaseHelper", "Error leyendo metodoPago: " + e.getMessage());
            }
            // Leer área en hectáreas
            try {
                int colIndexArea = cursor.getColumnIndex(COL_MAQ_AREA_HECTAREAS);
                if (colIndexArea >= 0) {
                    double area = cursor.getDouble(colIndexArea);
                    maquinaria.setAreaHectareas(area);
                }
            } catch (Exception e) {
                android.util.Log.e("DatabaseHelper", "Error leyendo areaHectareas: " + e.getMessage());
            }
            // Leer fechas disponibles
            List<Date> fechasDisponibles = new ArrayList<>();
            try {
                int colIndexInicio = cursor.getColumnIndex(COL_MAQ_FECHA_INICIO_DISPONIBLE);
                int colIndexFin = cursor.getColumnIndex(COL_MAQ_FECHA_FIN_DISPONIBLE);
                if (colIndexInicio >= 0 && colIndexFin >= 0) {
                    String fechaInicioStr = cursor.getString(colIndexInicio);
                    String fechaFinStr = cursor.getString(colIndexFin);
                    if (fechaInicioStr != null && !fechaInicioStr.isEmpty() && 
                        fechaFinStr != null && !fechaFinStr.isEmpty()) {
                        Date fechaInicio = dateFormat.parse(fechaInicioStr);
                        Date fechaFin = dateFormat.parse(fechaFinStr);
                        fechasDisponibles.add(fechaInicio);
                        fechasDisponibles.add(fechaFin);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("DatabaseHelper", "Error leyendo fechas disponibles: " + e.getMessage());
            }
            maquinaria.setFechasDisponibles(fechasDisponibles);
            try {
                String fechaStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_FECHA));
                maquinaria.setFechaCreacion(dateFormat.parse(fechaStr));
            } catch (Exception e) {
                maquinaria.setFechaCreacion(new Date());
            }
            return maquinaria;
        } catch (Exception e) {
            return null;
        }
    }

    // ========== MÉTODOS PARA RESERVAS ==========
    
    public long insertReserva(Reserva reserva) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (reserva.getClienteId() != null && !reserva.getClienteId().isEmpty()) {
            values.put(COL_RES_CLIENTE_ID, Long.parseLong(reserva.getClienteId()));
        }
        if (reserva.getMaquinariaId() != null && !reserva.getMaquinariaId().isEmpty()) {
            values.put(COL_RES_MAQ_ID, Long.parseLong(reserva.getMaquinariaId()));
        }
        values.put(COL_RES_FECHA_INICIO, dateFormat.format(reserva.getFechaInicio()));
        values.put(COL_RES_FECHA_FIN, dateFormat.format(reserva.getFechaFin()));
        values.put(COL_RES_DIAS, reserva.getDias());
        values.put(COL_RES_PRECIO_TOTAL, reserva.getPrecioTotal());
        values.put(COL_RES_ESTADO, reserva.getEstado());
        values.put(COL_RES_FECHA, dateFormat.format(reserva.getFechaCreacion()));
        long id = db.insert(TABLE_RESERVAS, null, values);
        db.close();
        return id;
    }

    public List<Reserva> getReservasByCliente(long clienteId) {
        List<Reserva> reservas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RESERVAS, null, COL_RES_CLIENTE_ID + "=?", 
                new String[]{String.valueOf(clienteId)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                reservas.add(cursorToReserva(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reservas;
    }

    public Reserva getReservaById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RESERVAS, null, COL_RES_ID + "=?", 
                new String[]{String.valueOf(id)}, null, null, null);
        Reserva reserva = null;
        if (cursor.moveToFirst()) {
            reserva = cursorToReserva(cursor);
        }
        cursor.close();
        db.close();
        return reserva;
    }

    public void updateReservaEstado(long id, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_RES_ESTADO, estado);
        db.update(TABLE_RESERVAS, values, COL_RES_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Obtener reservas por prestador (haciendo JOIN con maquinarias)
    public List<Reserva> getReservasByPrestador(long prestadorId) {
        List<Reserva> reservas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.* FROM " + TABLE_RESERVAS + " r " +
                "INNER JOIN " + TABLE_MAQUINARIAS + " m ON r." + COL_RES_MAQ_ID + " = m." + COL_MAQ_ID + " " +
                "WHERE m." + COL_MAQ_PRESTADOR_ID + " = ? " +
                "ORDER BY r." + COL_RES_FECHA + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(prestadorId)});
        if (cursor.moveToFirst()) {
            do {
                reservas.add(cursorToReserva(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reservas;
    }

    // Obtener reservas por cliente con filtros
    public List<Reserva> getReservasByClienteWithFilters(long clienteId, String estado, Date fechaDesde, Date fechaHasta) {
        List<Reserva> reservas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder query = new StringBuilder("SELECT * FROM " + TABLE_RESERVAS + " WHERE " + COL_RES_CLIENTE_ID + " = ?");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(clienteId));

        if (estado != null && !estado.isEmpty() && !estado.equals("TODAS")) {
            query.append(" AND ").append(COL_RES_ESTADO).append(" = ?");
            args.add(estado);
        }

        if (fechaDesde != null) {
            query.append(" AND ").append(COL_RES_FECHA_INICIO).append(" >= ?");
            args.add(dateFormat.format(fechaDesde));
        }

        if (fechaHasta != null) {
            query.append(" AND ").append(COL_RES_FECHA_INICIO).append(" <= ?");
            args.add(dateFormat.format(fechaHasta));
        }

        query.append(" ORDER BY ").append(COL_RES_FECHA).append(" DESC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                reservas.add(cursorToReserva(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reservas;
    }

    // Obtener reservas por prestador con filtros
    public List<Reserva> getReservasByPrestadorWithFilters(long prestadorId, String estado, Date fechaDesde, Date fechaHasta) {
        List<Reserva> reservas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder query = new StringBuilder("SELECT r.* FROM " + TABLE_RESERVAS + " r " +
                "INNER JOIN " + TABLE_MAQUINARIAS + " m ON r." + COL_RES_MAQ_ID + " = m." + COL_MAQ_ID + " " +
                "WHERE m." + COL_MAQ_PRESTADOR_ID + " = ?");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(prestadorId));

        if (estado != null && !estado.isEmpty() && !estado.equals("TODAS")) {
            query.append(" AND r.").append(COL_RES_ESTADO).append(" = ?");
            args.add(estado);
        }

        if (fechaDesde != null) {
            query.append(" AND r.").append(COL_RES_FECHA_INICIO).append(" >= ?");
            args.add(dateFormat.format(fechaDesde));
        }

        if (fechaHasta != null) {
            query.append(" AND r.").append(COL_RES_FECHA_INICIO).append(" <= ?");
            args.add(dateFormat.format(fechaHasta));
        }

        query.append(" ORDER BY r.").append(COL_RES_FECHA).append(" DESC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                reservas.add(cursorToReserva(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reservas;
    }

    private Reserva cursorToReserva(Cursor cursor) {
        try {
            Reserva reserva = new Reserva();
            reserva.setId(String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COL_RES_ID))));
            reserva.setClienteId(String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COL_RES_CLIENTE_ID))));
            reserva.setMaquinariaId(String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COL_RES_MAQ_ID))));
            try {
                String fechaInicioStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_FECHA_INICIO));
                reserva.setFechaInicio(dateFormat.parse(fechaInicioStr));
            } catch (Exception e) {
                reserva.setFechaInicio(new Date());
            }
            try {
                String fechaFinStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_FECHA_FIN));
                reserva.setFechaFin(dateFormat.parse(fechaFinStr));
            } catch (Exception e) {
                reserva.setFechaFin(new Date());
            }
            reserva.setDias(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RES_DIAS)));
            reserva.setPrecioTotal(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_RES_PRECIO_TOTAL)));
            reserva.setEstado(cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_ESTADO)));
            try {
                String fechaStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_RES_FECHA));
                reserva.setFechaCreacion(dateFormat.parse(fechaStr));
            } catch (Exception e) {
                reserva.setFechaCreacion(new Date());
            }
            return reserva;
        } catch (Exception e) {
            return null;
        }
    }

    // Obtener reservas activas (no canceladas) de una maquinaria específica
    public List<Reserva> getReservasActivasByMaquinaria(long maquinariaId) {
        List<Reserva> reservas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_RESERVAS + " WHERE " + COL_RES_MAQ_ID + " = ? " +
                "AND " + COL_RES_ESTADO + " != ? " +
                "ORDER BY " + COL_RES_FECHA_INICIO + " ASC";
        Cursor cursor = db.rawQuery(query, new String[]{
                String.valueOf(maquinariaId),
                Reserva.ESTADO_CANCELADA
        });
        if (cursor.moveToFirst()) {
            do {
                reservas.add(cursorToReserva(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reservas;
    }

    // Normalizar fecha para comparar solo días (sin horas)
    private Date normalizarFecha(Date fecha) {
        if (fecha == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    // Verificar si hay conflicto de fechas (si alguna reserva activa se solapa con el rango dado)
    public boolean hayConflictoFechas(long maquinariaId, Date fechaInicio, Date fechaFin) {
        List<Reserva> reservasActivas = getReservasActivasByMaquinaria(maquinariaId);
        
        // Normalizar las fechas de la nueva reserva para comparar solo días
        Date inicioNormalizado = normalizarFecha(fechaInicio);
        Date finNormalizado = normalizarFecha(fechaFin);
        
        if (inicioNormalizado == null || finNormalizado == null) {
            return false; // Si no hay fechas válidas, no hay conflicto
        }
        
        for (Reserva reserva : reservasActivas) {
            // Verificar si hay solapamiento de fechas
            // Hay conflicto si hay solapamiento (las fechas se superponen en al menos un día)
            if (reserva.getFechaInicio() != null && reserva.getFechaFin() != null) {
                Date reservaInicio = normalizarFecha(reserva.getFechaInicio());
                Date reservaFin = normalizarFecha(reserva.getFechaFin());
                
                if (reservaInicio != null && reservaFin != null) {
                    // Hay solapamiento si:
                    // - La nueva reserva empieza antes o igual que la reserva existente termina
                    // Y la nueva reserva termina después o igual que la reserva existente empieza
                    boolean solapa = !(finNormalizado.before(reservaInicio) || 
                                      inicioNormalizado.after(reservaFin));
                    if (solapa) {
                        return true; // Hay conflicto
                    }
                }
            }
        }
        return false; // No hay conflicto
    }
}

