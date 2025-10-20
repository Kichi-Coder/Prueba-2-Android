package com.devst.app;

/**
 * Clase estática y final que almacena todas las claves y nombres de archivo
 * utilizados en SharedPreferences y para Intents.
 * Esto garantiza que todas las referencias sean consistentes y previene errores (Buena Práctica).
 */
public final class Prefs {

    private Prefs() {}                 // Evita que la clase sea instanciada (es solo un contenedor)

    // ===================================
    // NOMBRES DE ARCHIVOS XML (SharedPreferences)
    // ===================================
    public static final String FILE_CONFIG  = "app_config_prefs";   // Archivo para URL y Teléfono (ConfigActivity)
    public static final String FILE_PERFIL  = "perfil_usuario_prefs"; // Archivo para Nombre y Correo (PerfilActivity)

    // (Tu antigua constante FILE ha sido renombrada a FILE_CONFIG para mayor claridad)

    // ===================================
    // CLAVES DE CONFIGURACIÓN (Usadas en HomeActivity y ConfigActivity)
    // ===================================
    public static final String KEY_URL   = "pref_url";    // Clave para la URL por defecto
    public static final String KEY_PHONE = "pref_phone";  // Clave para el número de teléfono

    // ===================================
    // CLAVES DE PERFIL (Usadas en PerfilActivity)
    // ===================================
    public static final String KEY_NOMBRE = "nombreUsuario"; // Clave para el nombre del usuario
    public static final String KEY_CORREO = "correoUsuario"; // Clave para el correo del usuario

    // ===================================
    // CLAVE DE INTENT (Comunicación Home <-> Perfil)
    // ===================================
    // Esta clave es usada por PerfilActivity para devolver el nombre a HomeActivity.
    // Usamos la misma clave que KEY_NOMBRE para mantener la consistencia.
    public static final String INTENT_NOMBRE_EDITADO = KEY_NOMBRE;
}