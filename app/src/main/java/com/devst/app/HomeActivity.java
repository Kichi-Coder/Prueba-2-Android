package com.devst.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * HomeActivity:
 * - Pantalla principal con botones de acciones (perfil, web, compartir, cámara, mapa, teléfono, config).
 * - Muestra un saludo con el correo (o nombre) del usuario.
 * - Ejemplifica Intents: EXPLÍCITOS e IMPLÍCITOS.
 * - Lee URL y teléfono desde SharedPreferences (usando la clase Prefs).
 */
public class HomeActivity extends AppCompatActivity {

    // ============
    // Estado UI
    // ============

    private String emailUsuario = "";
    private TextView tvBienvenida;
    private SharedPreferences perfilPrefs; // Necesario para leer el nombre guardado al inicio

    // =====================
    // Activity Result API
    // =====================

    // Lanzador para abrir PerfilActivity esperando un resultado: nombre editado
    private final ActivityResultLauncher<Intent> editarPerfilLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // 🌟 CORRECCIÓN: Usamos la clave INTENT_NOMBRE_EDITADO de Prefs 🌟
                    String nombre = result.getData().getStringExtra(Prefs.INTENT_NOMBRE_EDITADO);
                    if (nombre != null && !nombre.isEmpty()) {
                        tvBienvenida.setText("Hola, " + nombre);
                    }
                }
            });

    // Lanzador para ConfigActivity (solo para ejecutar al volver, si es necesario)
    private final ActivityResultLauncher<Intent> configLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                // Al volver de Configuración, no es necesario hacer nada,
                // ya que los datos de configuración se leen justo al presionar el botón.
                Toast.makeText(this, "Configuración actualizada", Toast.LENGTH_SHORT).show();
            });


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        // Inicializamos la referencia a las preferencias de perfil
        perfilPrefs = getSharedPreferences(Prefs.FILE_PERFIL, MODE_PRIVATE);

        // ----
        // AppBar
        // ----
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // ---------------------------
        // Referencias a los widgets
        // ---------------------------
        tvBienvenida           = findViewById(R.id.tvBienvenida);
        Button btnIrPerfil     = findViewById(R.id.btnIrPerfil);
        Button btnAbrirWeb     = findViewById(R.id.btnAbrirWeb);
        Button btnEnviarCorreo = findViewById(R.id.btnEnviarCorreo);
        Button btnCompartir    = findViewById(R.id.btnCompartir);
        Button btnCamara       = findViewById(R.id.btnCamara);
        Button btnMapa         = findViewById(R.id.btnMapa);
        Button btnTelefono     = findViewById(R.id.btnTelefono);
        Button btnConfig       = findViewById(R.id.btnConfig);

        // ----------------------------------------------------
        // Recibo el email desde LoginActivity
        // ----------------------------------------------------
        emailUsuario = getIntent().getStringExtra("email_usuario");
        if (emailUsuario == null) emailUsuario = "";

        // Inicializar el saludo (prioriza el nombre guardado, si existe)
        actualizarSaludoInicial();


        // ==================================================
        // INTENT EXPLÍCITO → PerfilActivity (con resultado)
        // ==================================================
        btnIrPerfil.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, PerfilActivity.class);
            i.putExtra(Prefs.KEY_CORREO, emailUsuario); // Paso el email actual
            editarPerfilLauncher.launch(i);
        });

        // ==============================================================
        // INTENT IMPLÍCITO → abrir web
        // ==============================================================
        btnAbrirWeb.setOnClickListener(v -> {
            String url = getUrlPredeterminada();

            if (url == null || url.trim().isEmpty()) {
                url = "https://www.santotomas.cl"; // Usamos un default simple
            }

            url = url.trim();
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }

            Uri webpage = Uri.parse(url);
            Intent viewWeb = new Intent(Intent.ACTION_VIEW, webpage);
            viewWeb.addCategory(Intent.CATEGORY_BROWSABLE);

            try {
                startActivity(viewWeb);
            } catch (Exception e) {
                // Simplificación: Eliminamos el fallback a Chrome, solo informamos error.
                Toast.makeText(this, "No hay navegador disponible", Toast.LENGTH_SHORT).show();
            }
        });

        // ===================================================
        // INTENT IMPLÍCITO → enviar correo
        // ===================================================
        btnEnviarCorreo.setOnClickListener(v -> {
            Intent email = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            email.putExtra(Intent.EXTRA_EMAIL, new String[]{emailUsuario});
            email.putExtra(Intent.EXTRA_SUBJECT, "Prueba desde la app");
            email.putExtra(Intent.EXTRA_TEXT, "Hola, esto es un intento de correo.");
            startActivity(Intent.createChooser(email, "Enviar correo con:"));
        });

        // ============================================
        // INTENT IMPLÍCITO → compartir texto
        // ============================================
        btnCompartir.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, "Hola desde mi app Android 😎");
            startActivity(Intent.createChooser(share, "Compartir usando:"));
        });

        // ======================================
        // INTENT EXPLÍCITO → ir a CamaraActivity
        // ======================================
        btnCamara.setOnClickListener(v ->
                startActivity(new Intent(this, CamaraActivity.class))
        );

        // ==========================================================
        // INTENT IMPLÍCITO → abrir mapa
        // ==========================================================
        btnMapa.setOnClickListener(v -> {
            String direccion = "Vergara 165, 8370014 Santiago, Región Metropolitana";

            Uri gmm = Uri.parse("geo:0,0?q=" + Uri.encode(direccion));
            Intent maps = new Intent(Intent.ACTION_VIEW, gmm);
            maps.setPackage("com.google.android.apps.maps");

            if (maps.resolveActivity(getPackageManager()) != null) {
                startActivity(maps);
            } else {
                // Fallback: Google Maps en el navegador
                Uri web = Uri.parse("http://maps.google.com/search?q=" + Uri.encode(direccion));
                startActivity(new Intent(Intent.ACTION_VIEW, web));
            }
        });

        // ===========================================================
        // INTENT IMPLÍCITO → abrir marcador telefónico (ACTION_DIAL)
        // ===========================================================
        btnTelefono.setOnClickListener(v -> {
            String telefono = getTelefonoPredeterminado();
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + telefono));
            startActivity(dial);
        });

        // =====================================
        // INTENT EXPLÍCITO → ir a ConfigActivity (usando el lanzador para saber si vuelve)
        // =====================================
        btnConfig.setOnClickListener(v ->
                configLauncher.launch(new Intent(this, ConfigActivity.class))
        );
    }

    // Método para actualizar el saludo inicial (revisa si hay nombre guardado)
    private void actualizarSaludoInicial() {
        // Lee el nombre guardado con la clave Prefs.KEY_NOMBRE
        String nombreGuardado = perfilPrefs.getString(Prefs.KEY_NOMBRE, null);

        if (nombreGuardado != null && !nombreGuardado.isEmpty()) {
            tvBienvenida.setText("Hola, " + nombreGuardado);
        } else {
            tvBienvenida.setText("Bienvenido: " + emailUsuario);
        }
    }


    // ======================
    // Menú (opciones toolbar)
    // ======================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_perfil) {
            Intent i = new Intent(this, PerfilActivity.class);
            i.putExtra(Prefs.KEY_CORREO, emailUsuario);
            editarPerfilLauncher.launch(i);
            return true;
        } else if (id == R.id.action_web) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com")));
            return true;
        } else if (id == R.id.action_salir) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ======================
    // Helpers (SharedPreferences)
    // ======================

    // 🌟 CORRECCIÓN: Usamos las constantes de Prefs actualizadas 🌟
    private String getUrlPredeterminada() {
        SharedPreferences prefs = getSharedPreferences(Prefs.FILE_CONFIG, MODE_PRIVATE);
        return prefs.getString(Prefs.KEY_URL, "https://www.santotomas.cl");
    }

    // 🌟 CORRECCIÓN: Usamos las constantes de Prefs actualizadas 🌟
    private String getTelefonoPredeterminado() {
        SharedPreferences prefs = getSharedPreferences(Prefs.FILE_CONFIG, MODE_PRIVATE);
        return prefs.getString(Prefs.KEY_PHONE, "+56984715248");
    }
}