package org.example.weatherapp.services;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Properties;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class WeatherService {
    private final HttpClient client = HttpClient.newHttpClient();
    private final String apiKey;
    private final String baseUrl;

    public WeatherService() {
        Properties properties = new Properties();
        try {
            var inputStream = getClass().getResourceAsStream("/org/example/weatherapp/application.properties");
            if (inputStream == null) {
                throw new IOException("Properties file not found");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Could not load properties file. Please check if the file exists in the correct path.", e);
        }
        this.apiKey = properties.getProperty("weatherapi.key");
        this.baseUrl = properties.getProperty("weatherapi.base", "https://api.weatherapi.com/v1");
    }

    // Fetch current weather
    public JsonObject current(String query, boolean aqi) throws IOException, InterruptedException {

        String url = String.format("%s/current.json?q=%s&aqi=%s&key=%s", baseUrl, query, aqi ? "yes" : "no", apiKey);
        System.out.println("Fetching data from: " + url);  // Debugging the URL

        JsonObject response = fetchWeatherData(url);
        System.out.println("API Response: " + response);  // Debug the API response

        return response;
    }

    // Fetch 3-day forecast
    public JsonObject forecast(String query, int days) throws IOException, InterruptedException {
        String url = String.format("%s/forecast.json?q=%s&days=%d&key=%s", baseUrl, query, days, apiKey);
        return fetchWeatherData(url);
    }

    // Fetch historical weather for a specific date
    public List<JsonObject> getLastSevenDaysHistory(String query) throws IOException {
        List<JsonObject> historyData = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();

        // Loop through the last 7 days
        for (int i = 0; i < 7; i++) {
            // Calculate the date for each of the last 7 days
            String date = currentDate.minusDays(i).toString(); // Format as YYYY-MM-DD
            String url = "https://api.weatherapi.com/v1/history.json?q=" + query + "&dt=" + date + "&key=" + apiKey;

            // Send the request and get the response
            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Parse the response into a JSON object and add to the list
            JsonParser parser = new JsonParser();
            JsonObject jsonResponse = parser.parse(response.toString()).getAsJsonObject();
            historyData.add(jsonResponse);
        }

        return historyData;
    }

    // Helper method to fetch data from the API
    private JsonObject fetchWeatherData(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            throw new IOException("Error fetching weather data: " + response.statusCode());
        }

        String responseBody = response.body();
        return JsonParser.parseString(responseBody).getAsJsonObject();
    }
}
