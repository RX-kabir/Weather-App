package org.example.weatherapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.Scene;
import org.example.weatherapp.services.WeatherService;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import java.util.List;

public class MainController {

    @FXML private Label tempLabel;
    @FXML private Label conditionLabel;
    @FXML private Label feelsLikeLabel;
    @FXML private Label windLabel;
    @FXML private Label windDirLabel;
    @FXML private Label humidityLabel;
    @FXML private Label precipitationLabel;
    @FXML private Label aqiLabel;
    @FXML private Label coLabel;
    @FXML private Label pmLabel;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button themeToggleButton;
    @FXML private ImageView weatherIcon;
    @FXML private ImageView currentWeatherIcon;
    @FXML private VBox forecastPane;
    @FXML private VBox historyPane;
    @FXML private VBox forecastContainer;
    @FXML private VBox historyContainer;

    @FXML private HBox weatherBox;
    @FXML private VBox windBox;
    @FXML private VBox humidityBox;
    @FXML private VBox airQualityBox;

    private final WeatherService weatherService = new WeatherService();
    private boolean isDarkMode = false;

    @FXML
    public void initialize() {
        // Clear labels when the app starts
        tempLabel.setText("");
        conditionLabel.setText("");
        feelsLikeLabel.setText("");
        windLabel.setText("");
        windDirLabel.setText("");
        humidityLabel.setText("");
        precipitationLabel.setText("");
        aqiLabel.setText("");
        coLabel.setText("");
        pmLabel.setText("");
        weatherIcon.setImage(new Image("https://cdn.weatherapi.com/weather/64x64/day/113.png")); // Default icon
        forecastPane.getChildren().clear();
        historyPane.getChildren().clear();

        // Initially hide the weather info sections
        weatherBox.setVisible(false);
        windBox.setVisible(false);
        humidityBox.setVisible(false);
        airQualityBox.setVisible(false);
        forecastContainer.setVisible(false);
        historyContainer.setVisible(false);
    }

    @FXML
    public void toggleTheme() {
        isDarkMode = !isDarkMode;
        updateTheme();
    }

    private void updateTheme() {
        Scene scene = searchButton.getScene();
        if (scene != null) {
            if (isDarkMode) {
                // Apply dark theme
                scene.getStylesheets().clear();
                scene.getStylesheets().add(getClass().getResource("/org/example/weatherapp/styles/dark.css").toExternalForm());
                themeToggleButton.setText("☀️ Light");
            } else {
                // Apply light theme (remove dark theme)
                scene.getStylesheets().clear();
                themeToggleButton.setText("🌙 Dark");
            }
        }
    }

    @FXML
    public void onSearch() {
        String query = searchField.getText();
        if (query.isEmpty()) {
            showAlert("Please enter a city or coordinates.");
            return;
        }

        try {
            // Fetch current weather data
            JsonObject currentWeather = weatherService.current(query, true);
            displayCurrentWeather(currentWeather);

            // Fetch 3-day forecast data
            JsonObject forecast = weatherService.forecast(query, 3);
            displayForecast(forecast);

            // Fetch last 7 days of weather history
            List<JsonObject> historyData = weatherService.getLastSevenDaysHistory(query);
            displayHistory(historyData);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error fetching weather data. Please try again.");
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Weather App");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void displayCurrentWeather(JsonObject currentWeather) {
        JsonObject current = currentWeather.getAsJsonObject("current");

        // Update labels with current weather data
        tempLabel.setText(current.get("temp_c").getAsString() + "°C");
        conditionLabel.setText(current.getAsJsonObject("condition").get("text").getAsString());
        feelsLikeLabel.setText("Feels like " + current.get("feelslike_c").getAsString() + "°C");

        // Wind Info
        windLabel.setText("Speed: " + current.get("wind_kph").getAsString() + " km/h");
        windDirLabel.setText("Direction: " + current.get("wind_dir").getAsString());

        // Humidity and Precipitation
        humidityLabel.setText("Humidity: " + current.get("humidity").getAsString() + "%");
        precipitationLabel.setText("Precipitation: " + current.get("precip_mm").getAsString() + " mm");

        // Air Quality
        JsonObject airQuality = current.getAsJsonObject("air_quality");
        aqiLabel.setText("AQI: " + airQuality.get("us-epa-index").getAsString());
        coLabel.setText("CO: " + airQuality.get("co").getAsString() + " µg/m³");
        pmLabel.setText("PM2.5: " + airQuality.get("pm2_5").getAsString() + " µg/m³");

        // Weather Icon
        String iconUrl = "https:" + current.getAsJsonObject("condition").get("icon").getAsString();
        currentWeatherIcon.setImage(new Image(iconUrl));

        // Make weather info visible
        weatherBox.setVisible(true);
        windBox.setVisible(true);
        humidityBox.setVisible(true);
        airQualityBox.setVisible(true);
    }

    private void displayForecast(JsonObject forecast) {
        JsonArray forecastArray = forecast.getAsJsonObject("forecast").getAsJsonArray("forecastday");

        forecastPane.getChildren().clear(); // Clear previous data

        for (int i = 0; i < forecastArray.size(); i++) {
            JsonObject dayForecast = forecastArray.get(i).getAsJsonObject();
            String date = dayForecast.get("date").getAsString();
            String temp = dayForecast.getAsJsonObject("day").get("avgtemp_c").getAsString() + "°C";
            String condition = dayForecast.getAsJsonObject("day").getAsJsonObject("condition").get("text").getAsString();
            String iconUrl = "https:" + dayForecast.getAsJsonObject("day").getAsJsonObject("condition").get("icon").getAsString();

            // Create forecast item with icon
            HBox forecastItem = new HBox(10);
            forecastItem.setStyle("-fx-padding: 10px; -fx-background-color: white; -fx-background-radius: 8;");
            forecastItem.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            ImageView icon = new ImageView(new Image(iconUrl));
            icon.setFitHeight(40);
            icon.setFitWidth(40);

            VBox textContainer = new VBox(5);
            Text dateText = new Text(date);
            dateText.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            Text tempText = new Text("Temperature: " + temp);
            Text conditionText = new Text("Condition: " + condition);

            textContainer.getChildren().addAll(dateText, tempText, conditionText);
            forecastItem.getChildren().addAll(icon, textContainer);
            forecastPane.getChildren().add(forecastItem);
        }

        // Make forecast container visible
        forecastContainer.setVisible(true);
    }

    private void displayHistory(List<JsonObject> historyData) {
        historyPane.getChildren().clear(); // Clear previous history data

        // Loop through each historical day
        for (JsonObject dayHistory : historyData) {
            JsonObject dayData = dayHistory.getAsJsonObject("forecast").getAsJsonArray("forecastday").get(0).getAsJsonObject();
            String date = dayData.get("date").getAsString();

            // Aggregate hourly data for the day
            JsonArray hourlyData = dayData.getAsJsonArray("hour");
            double totalTemp = 0, totalHumidity = 0, totalPrecipitation = 0;
            int count = 0;

            // Loop through the hourly data and calculate the daily averages
            for (int i = 0; i < hourlyData.size(); i++) {
                JsonObject hourData = hourlyData.get(i).getAsJsonObject();
                totalTemp += hourData.get("temp_c").getAsDouble();
                totalHumidity += hourData.get("humidity").getAsDouble();
                totalPrecipitation += hourData.get("precip_mm").getAsDouble();
                count++;
            }

            // Calculate average temperature, humidity, and precipitation for the day
            double avgTemp = totalTemp / count;
            double avgHumidity = totalHumidity / count;
            double totalPrecip = totalPrecipitation;

            // Format average values to two decimal places
            String temp = String.format("Avg Temp: %.1f°C", avgTemp);
            String humidity = String.format("Avg Humidity: %.1f%%", avgHumidity);
            String precip = String.format("Precipitation: %.1f mm", totalPrecip);

            // Create history item
            HBox historyItem = new HBox(10);
            historyItem.setStyle("-fx-padding: 10px; -fx-background-color: white; -fx-background-radius: 8;");
            historyItem.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            ImageView icon = new ImageView(new Image("https://cdn.weatherapi.com/weather/64x64/day/113.png"));
            icon.setFitHeight(40);
            icon.setFitWidth(40);

            VBox textContainer = new VBox(5);
            Text dateText = new Text(date);
            dateText.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            Text detailsText = new Text(temp + " | " + humidity + " | " + precip);

            textContainer.getChildren().addAll(dateText, detailsText);
            historyItem.getChildren().addAll(icon, textContainer);
            historyPane.getChildren().add(historyItem);
        }

        // Make history container visible
        historyContainer.setVisible(true);
    }
}