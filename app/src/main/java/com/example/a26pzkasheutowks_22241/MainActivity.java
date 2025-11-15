package com.example.a26pzkasheutowks_22241;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // ваш ключ API
    private static final String API_KEY = "374e0ad002af463a92d73922251311";

    // элементы интерфейса
    private TextView city, temp, condition;
    private ImageView icon;
    private RecyclerView recyclerView;

    // список данных для RecyclerView
    private final ArrayList<JSONObject> forecastList = new ArrayList<>();

    // очередь запросов
    private RequestQueue queue;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        city = findViewById(R.id.city);
        temp = findViewById(R.id.temp);
        condition = findViewById(R.id.condition);
        icon = findViewById(R.id.icon);
        recyclerView = findViewById(R.id.list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        queue = Volley.newRequestQueue(this);

        // Проверка разрешений
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getLocationAndFetch();
        }
    }

    private void getLocationAndFetch() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        Location location = null;
        try {
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                location = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            if (location == null && lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                location = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
        } catch (SecurityException e) {
            Log.e("WeatherApp", "Location error: " + e.getMessage());
        }

        if (location != null) {
            double lat = location.getLatitude();
            double lon = location.getLongitude();
            getWeather(lat + "," + lon);
        } else {
            getWeather("Moscow");
        }
    }

    private void getWeather(String query) {
        String url = "https://api.weatherapi.com/v1/forecast.json?key=" + API_KEY
                + "&q=" + query + "&days=7&aqi=no&alerts=no";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        // Текущая погода
                        JSONObject location = response.getJSONObject("location");
                        JSONObject current = response.getJSONObject("current");
                        JSONObject cond = current.getJSONObject("condition");

                        String cityName = location.getString("name");
                        String tempC = current.getString("temp_c");
                        String conditionText = cond.getString("text");
                        String iconUrl = "https:" + cond.getString("icon");

                        city.setText(cityName);
                        temp.setText(tempC + "°C");
                        condition.setText(conditionText);
                        Picasso.get().load(iconUrl).fit().centerInside().into(icon);

                        // Прогноз
                        forecastList.clear();
                        JSONArray days = response.getJSONObject("forecast").getJSONArray("forecastday");
                        for (int i = 0; i < days.length(); i++) {
                            forecastList.add(days.getJSONObject(i));
                        }

                        recyclerView.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                            @NonNull
                            @Override
                            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                                View view = LayoutInflater.from(parent.getContext())
                                        .inflate(R.layout.item, parent, false);
                                return new RecyclerView.ViewHolder(view) {};
                            }

                            @Override
                            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                                View v = holder.itemView;
                                TextView dateView = v.findViewById(R.id.textView4);
                                TextView tempView = v.findViewById(R.id.textView5);
                                ImageView img = v.findViewById(R.id.imageView);

                                try {
                                    JSONObject day = forecastList.get(position).getJSONObject("day");
                                    JSONObject cond = day.getJSONObject("condition");

                                    dateView.setText(forecastList.get(position).getString("date"));
                                    tempView.setText(day.getString("maxtemp_c") + " °C");
                                    String iconUrl = "https:" + cond.getString("icon");
                                    Picasso.get().load(iconUrl).fit().centerInside().into(img);

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }

                            @Override
                            public int getItemCount() {
                                return forecastList.size();
                            }
                        });

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Ошибка обработки данных", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(MainActivity.this, "Ошибка запроса", Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocationAndFetch();
            } else {
                Toast.makeText(this, "Разрешение отклонено. Используется Москва.", Toast.LENGTH_SHORT).show();
                getWeather("Moscow");
            }
        }
    }
}