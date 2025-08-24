module org.example.weatherapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires com.google.gson;
    requires java.net.http;

    opens org.example.weatherapp to javafx.fxml;
    opens org.example.weatherapp.controllers to javafx.fxml;  // Add this line to allow FXMLLoader to access controllers

    exports org.example.weatherapp;
}
