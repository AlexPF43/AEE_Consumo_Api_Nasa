package com.example.consumoapinasa;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageView;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;
import java.net.URL;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    // 1. Declaramos las variables para nuestros componentes visuales
    private TextView tvTitle, tvDate, tvExplanation;
    private ImageView ivApod;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 2. Enlazamos las variables con los IDs del layout activity_main.xml
        tvTitle = findViewById(R.id.tvTitle);
        tvDate = findViewById(R.id.tvDate);
        tvExplanation = findViewById(R.id.tvExplanation);
        ivApod = findViewById(R.id.ivApod);

        // 3. Ejecutamos el método para obtener los datos
        cargarDatosNasa();
    }

    private void cargarDatosNasa() {
        // Creamos un hilo secundario para no bloquear la interfaz gráfica
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Instanciamos tu clase cliente
                    NasaApodClient clienteNasa = new NasaApodClient();

                    // Hacemos la llamada y obtenemos el objeto JSON
                    JSONObject apodData = clienteNasa.getApodData();

                    // Extraemos la información del JSON según las claves de la API
                    String titulo = apodData.getString("title");
                    String fecha = apodData.getString("date");
                    String explicacion = apodData.getString("explanation");
                    String urlImagen = apodData.getString("url");

                    // (Extra) Descargamos la imagen como un Bitmap
                    Bitmap mapaDeBits = null;
                    try {
                        InputStream entrada = new URL(urlImagen).openStream();
                        mapaDeBits = BitmapFactory.decodeStream(entrada);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    // Necesitamos una variable 'final' para pasarla al hilo principal
                    final Bitmap imagenFinal = mapaDeBits;

                    // Volvemos al hilo principal (UI Thread) para modificar la pantalla
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            // Cambiamos el texto de los TextViews con los datos extraídos
                            tvTitle.setText(titulo);
                            tvDate.setText(fecha);
                            tvExplanation.setText(explicacion);

                            // Si la imagen se descargó correctamente, la mostramos
                            if (imagenFinal != null) {
                                ivApod.setImageBitmap(imagenFinal);
                            }
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    // Si ocurre un error (como no tener internet), mostramos un aviso
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvTitle.setText("Error al conectar con la NASA");
                            tvExplanation.setText(e.getMessage());
                        }
                    });
                }
            }
        }).start(); // ¡Importante! No olvidar el .start() para arrancar el hilo
    }
}