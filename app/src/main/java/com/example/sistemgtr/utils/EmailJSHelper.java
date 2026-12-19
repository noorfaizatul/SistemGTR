package com.example.sistemgtr.utils;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EmailJSHelper {

    private static final String SERVICE_ID = "service_71u9aqf";
    private static final String PUBLIC_KEY = "nSxvtstUtheMZ86XE";

    private static final String API_URL =
            "https://api.emailjs.com/api/v1.0/email/send";

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public interface EmailCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public static void sendEmail(
            String templateId,
            JSONObject templateParams,
            EmailCallback callback) {

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty(
                        "Content-Type", "application/json"
                );
                connection.setDoOutput(true);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                JSONObject request = new JSONObject();
                request.put("service_id", SERVICE_ID);
                request.put("template_id", templateId);
                request.put("user_id", PUBLIC_KEY);
                request.put("template_params", templateParams);

                byte[] body = request.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream output =
                             connection.getOutputStream()) {
                    output.write(body);
                }

                int responseCode = connection.getResponseCode();

                InputStream stream;

                if (responseCode >= 200 && responseCode < 300) {
                    stream = connection.getInputStream();
                } else {
                    stream = connection.getErrorStream();
                }

                StringBuilder response = new StringBuilder();

                if (stream != null) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    stream, StandardCharsets.UTF_8
                            )
                    );

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();
                }

                if (responseCode >= 200 && responseCode < 300) {
                    callback.onSuccess();
                } else {
                    callback.onFailure(
                            "HTTP " + responseCode + ": " + response
                    );
                }

            } catch (Exception e) {
                callback.onFailure(
                        e.getClass().getSimpleName() + ": "
                                + e.getMessage()
                );

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
