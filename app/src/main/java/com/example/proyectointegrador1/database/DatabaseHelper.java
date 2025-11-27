package com.example.proyectointegrador1.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.models.Usuario;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "maquinaria_db";
    private static final int DATABASE_VERSION = 2;
    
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
    private static final String COL_MAQ_ESTADO = "estado";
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
                COL_USUARIO_FECHA + " TEXT" +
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
                COL_MAQ_ESTADO + " TEXT DEFAULT 'DISPONIBLE', " +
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
            return usuario;
        } catch (Exception e) {
            return null;
        }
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
        Cursor cursor = db.query(TABLE_MAQUINARIAS, null, 
                COL_MAQ_PRESTADOR_ID + "=?", 
                new String[]{String.valueOf(prestadorId)}, null, null, COL_MAQ_FECHA + " DESC");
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

    public long insertMaquinaria(Maquinaria maquinaria) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MAQ_NOMBRE, maquinaria.getNombre());
        values.put(COL_MAQ_TIPO, maquinaria.getTipo());
        values.put(COL_MAQ_CATEGORIA, maquinaria.getCategoria());
<<<<<<< HEAD
        String descripcion = maquinaria.getDescripcion();
        android.util.Log.d("DatabaseHelper", "Guardando descripción - Longitud: " + 
                (descripcion != null ? descripcion.length() : 0));
        values.put(COL_MAQ_DESCRIPCION, descripcion);
=======
        values.put(COL_MAQ_DESCRIPCION, maquinaria.getDescripcion());
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
        values.put(COL_MAQ_PRECIO, maquinaria.getPrecioPorDia());
        values.put(COL_MAQ_UBICACION, maquinaria.getUbicacion());
        if (maquinaria.getPrestadorId() != null && !maquinaria.getPrestadorId().isEmpty()) {
            try {
                values.put(COL_MAQ_PRESTADOR_ID, Long.parseLong(maquinaria.getPrestadorId()));
            } catch (NumberFormatException e) {
                android.util.Log.e("DatabaseHelper", "Error parseando prestadorId: " + maquinaria.getPrestadorId());
            }
        }
        // Guardar imágenes como JSON
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            values.put(COL_MAQ_IMAGENES, gson.toJson(maquinaria.getImagenes()));
        } else {
            values.put(COL_MAQ_IMAGENES, "[]");
        }
        // Asegurar que el estado sea DISPONIBLE
        String estado = maquinaria.getEstado();
        if (estado == null || estado.isEmpty()) {
            estado = Maquinaria.ESTADO_DISPONIBLE;
        }
        values.put(COL_MAQ_ESTADO, estado);
        values.put(COL_MAQ_FECHA, dateFormat.format(maquinaria.getFechaCreacion()));
        
        long id = db.insert(TABLE_MAQUINARIAS, null, values);
        android.util.Log.d("DatabaseHelper", "Maquinaria insertada con ID: " + id + ", Nombre: " + maquinaria.getNombre() + ", Categoría: " + maquinaria.getCategoria() + ", Estado: " + estado);
        db.close();
        return id;
    }

    private Maquinaria cursorToMaquinaria(Cursor cursor) {
        try {
            Maquinaria maquinaria = new Maquinaria();
            maquinaria.setId(String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COL_MAQ_ID))));
            maquinaria.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_NOMBRE)));
            maquinaria.setTipo(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_TIPO)));
            maquinaria.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_CATEGORIA)));
<<<<<<< HEAD
            String descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_DESCRIPCION));
            android.util.Log.d("DatabaseHelper", "Leyendo descripción - Longitud: " + 
                    (descripcion != null ? descripcion.length() : 0));
            maquinaria.setDescripcion(descripcion);
=======
            maquinaria.setDescripcion(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_DESCRIPCION)));
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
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
            maquinaria.setEstado(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAQ_ESTADO)));
            maquinaria.setFechasDisponibles(new ArrayList<>());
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
}

