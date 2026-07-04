package com.example.weatherapplication;

import android.os.Bundle;
import android.os.AsyncTask;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;

public class MainActivity extends AppCompatActivity {
    TextView cityName;
    Button search;
    TextView weather;

    TextView cityTitleText;
    TextView tempText;
    TextView feelsLikeText;
    TextView humidityText;
    TextView windText;
    TextView pressureText;
    TextView weatherEmoji;
    
    String url;

    class getWeather extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... urls) {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.connect();
                InputStream inputStream = urlConnection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line).append("\n");
                }
                return result.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (result == null) {
                weather.setText("Cannot find weather");
                return;
            }

            try {
                JSONObject jsonObject = new JSONObject(result);

                String name = jsonObject.getString("name");
                String country = "";
                if (jsonObject.has("sys")) {
                    JSONObject sys = jsonObject.getJSONObject("sys");
                    if (sys.has("country")) {
                        country = sys.getString("country");
                    }
                }
                String fullCityName = country.isEmpty() ? name : name + ", " + country;
                cityTitleText.setText(fullCityName);

                JSONObject main = jsonObject.getJSONObject("main");
                double tempKelvin = main.getDouble("temp");
                int tempCelsius = (int) Math.round(tempKelvin - 273.15);
                tempText.setText(tempCelsius + "°C");

                double feelsLikeKelvin = main.getDouble("feels_like");
                int feelsLikeCelsius = (int) Math.round(feelsLikeKelvin - 273.15);
                feelsLikeText.setText(feelsLikeCelsius + "°C");

                int humidity = main.getInt("humidity");
                humidityText.setText(humidity + "%");

                int pressure = main.getInt("pressure");
                pressureText.setText(pressure + " hPa");


                if (jsonObject.has("wind")) {
                    JSONObject wind = jsonObject.getJSONObject("wind");
                    double speed = wind.getDouble("speed");
                    windText.setText(speed + " m/s");
                } else {
                    windText.setText("-- m/s");
                }


                if (jsonObject.has("weather")) {
                    JSONArray weatherArray = jsonObject.getJSONArray("weather");
                    if (weatherArray.length() > 0) {
                        JSONObject weatherObj = weatherArray.getJSONObject(0);
                        String mainCondition = weatherObj.getString("main");
                        String description = weatherObj.getString("description");
                        if (description != null && !description.isEmpty()) {
                            // Capitalize the first letter
                            description = description.substring(0, 1).toUpperCase() + description.substring(1);
                        }
                        weather.setText(description);


                        String emoji = "🌍";
                        if (mainCondition != null) {
                            switch (mainCondition.trim()) {
                                case "Clear":
                                    emoji = "☀️";
                                    break;
                                case "Clouds":
                                    emoji = "☁️";
                                    break;
                                case "Rain":
                                    emoji = "🌧️";
                                    break;
                                case "Drizzle":
                                    emoji = "🌦️";
                                    break;
                                case "Thunderstorm":
                                    emoji = "⚡";
                                    break;
                                case "Snow":
                                    emoji = "❄️";
                                    break;
                                case "Mist":
                                case "Smoke":
                                case "Haze":
                                case "Dust":
                                case "Fog":
                                case "Sand":
                                case "Ash":
                                case "Squall":
                                case "Tornado":
                                    emoji = "🌫️";
                                    break;
                            }
                        }
                        weatherEmoji.setText(emoji);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                weather.setText("Error parsing weather data");
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        cityName = findViewById(R.id.cityName);
        search = findViewById(R.id.search);
        weather = findViewById(R.id.weather);


        cityTitleText = findViewById(R.id.cityTitleText);
        tempText = findViewById(R.id.tempText);
        feelsLikeText = findViewById(R.id.feelsLikeText);
        humidityText = findViewById(R.id.humidityText);
        windText = findViewById(R.id.windText);
        pressureText = findViewById(R.id.pressureText);
        weatherEmoji = findViewById(R.id.weatherEmoji);

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Fetching Weather...", Toast.LENGTH_SHORT).show();
                String city = cityName.getText().toString().trim();

                if (!city.isEmpty()) {
                    url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + Secrets.WEATHER_API_KEY;

                    getWeather task = new getWeather();
                    task.execute(url);
                } else {
                    Toast.makeText(MainActivity.this, "Enter City", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}