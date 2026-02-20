package com.example.consumoapinasa;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Random;
import org.json.JSONException;
import org.json.JSONObject;
// Clase que se encarga de realizar la solicitud a la API de la NASA para obtener los datos de la foto del día
public class NasaApodClient {
    // URL base de la API de la NASA para obtener la foto del día
    private static final String NASA_APOD_API_URL = "https://api.nasa.gov/planetary/apod";

    private static final String API_KEY = "IQA0Qmbm4bRKlMvpGBCymq2F5MsnHaCrRhZTxAJf";
    // Método público que realiza la solicitud a la API y devuelve un objeto JSON con los datos de la respuesta
    public JSONObject getApodData() throws IOException, JSONException {
// Generar una fecha aleatoria y agregarla a la URL
        String randomDate = getRandomDate();
        String urlWithParams = NASA_APOD_API_URL + "?api_key=" + API_KEY + "&date=" + randomDate;
// Se crea un objeto URL con la URL construida
        URL url = new URL(urlWithParams);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        int responseCode = conn.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Error en la solicitud: " + responseCode);
        }
        BufferedReader in = new BufferedReader(new
                InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        // Se convierte la respuesta en un objeto JSON y se retorna
        return new JSONObject(response.toString());
    }
    // Método para generar una fecha aleatoria en el pasado (por ejemplo, en los últimos 10 años)
    // Método para generar una fecha aleatoria en el pasado (en los últimos 10 años)
    private String getRandomDate() {
        // Obtenemos la fecha actual
        Calendar calendar = Calendar.getInstance();

        // Creamos un generador de números aleatorios
        Random random = new Random();

        // Calculamos un número aleatorio de días a restar (10 años son aprox. 3650 días)
        int diasAleatorios = random.nextInt(3650);

        // Restamos esos días aleatorios a la fecha de hoy
        calendar.add(Calendar.DAY_OF_YEAR, -diasAleatorios);

        // Creamos el formato deseado: Año-Mes-Día
        SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");

        // Convertimos la fecha calculada al texto con el formato y la devolvemos
        return formatoFecha.format(calendar.getTime());
    }
}