package com.devst.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ConfigActivity extends AppCompatActivity {

    // Archivo y claves para guardar configuración simple en SharedPreferences
    private static final String PREF_FILE  = "app_prefs";
    private static final String PREF_URL   = "pref_url";
    private static final String PREF_PHONE = "pref_phone";

    // Inputs del layout para editar URL y teléfono
    private TextInputEditText etUrl, etPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config);    // Infla la vista de configuración

        // Este layout no tiene Toolbar; por eso no configuramos setSupportActionBar ni back button aquí.

        // Referencias a las vistas del XML
        etUrl   = findViewById(R.id.etUrl);
        etPhone = findViewById(R.id.etPhone);
        MaterialButton btnGuardar = findViewById(R.id.btnGuardar);

        // Abrimos el archivo de preferencias privado de la app
        SharedPreferences prefs = getSharedPreferences(PREF_FILE, MODE_PRIVATE);

        // Cargamos valores guardados (o usamos defaults si es la primera vez)
        String url   = prefs.getString(PREF_URL, "https://www.santotomas.cl");
        String phone = prefs.getString(PREF_PHONE, "+56984715248");

        // Mostramos los valores actuales en los campos de texto
        etUrl.setText(url);
        etPhone.setText(phone);

        // Al tocar "Guardar": validamos y persistimos en SharedPreferences
        btnGuardar.setOnClickListener(v -> {
            String nuevaUrl  = String.valueOf(etUrl.getText()).trim();
            String nuevoFono = String.valueOf(etPhone.getText()).trim();

            // Validación básica: que ambos campos tengan algo
            if (TextUtils.isEmpty(nuevaUrl) || TextUtils.isEmpty(nuevoFono)) {
                Toast.makeText(this, "Completa ambos campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Guardamos asincrónicamente (apply) para no bloquear la UI
            prefs.edit()
                    .putString(PREF_URL, nuevaUrl)
                    .putString(PREF_PHONE, nuevoFono)
                    .apply();

            // Feedback al usuario y devolvemos OK a quien abrió esta Activity
            Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();   // Cerramos la pantalla de configuración
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Si luego agregas una Toolbar con flecha atrás, esto hará que cierre la Activity.
        // Evitamos onBackPressed() porque está deprecado.
        finish();
        return true;
    }
}
