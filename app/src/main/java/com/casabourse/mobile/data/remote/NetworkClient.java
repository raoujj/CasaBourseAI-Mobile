/*
 * Fichier : NetworkClient.java
 * Responsable : ALI RAOUJ
 * Rôle : Singleton de configuration du client HTTP Retrofit 2, OkHttp 4 et Gson
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.remote;

import android.util.Log;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class NetworkClient {

    private static final String TAG = "CASABOURSE_API";

    // Adresse du backend ASP.NET Core sur le PC.
    // 10.0.2.2 = localhost de Windows depuis l'émulateur.
    private static String baseUrl =
            "http://127.0.0.1:5000/";

    private static Retrofit retrofit;

    private static ApiService apiService;

    private NetworkClient() {
    }

    public static synchronized ApiService getApiService() {

        if (apiService == null) {

            Log.d(TAG,
                    "Initialisation Retrofit");

            Log.d(TAG,
                    "Base URL = " + baseUrl);

            HttpLoggingInterceptor logging =
                    new HttpLoggingInterceptor(
                            message -> Log.d("CASABOURSE_HTTP", message)
                    );

            // Journalisation limitée aux requêtes et statuts.
            // Ne pas journaliser les mots de passe ou JWT.
            logging.setLevel(
                    HttpLoggingInterceptor.Level.BASIC
            );

            OkHttpClient okHttpClient =
                    new OkHttpClient.Builder()
                            .addInterceptor(logging)
                            .connectTimeout(
                                    15,
                                    TimeUnit.SECONDS
                            )
                            .readTimeout(
                                    20,
                                    TimeUnit.SECONDS
                            )
                            .writeTimeout(
                                    20,
                                    TimeUnit.SECONDS
                            )
                            .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();

            apiService = retrofit.create(
                    ApiService.class
            );

            Log.d(TAG,
                    "Client Retrofit initialisé");
        }

        return apiService;
    }

    public static synchronized void setBaseUrl(
            String newBaseUrl
    ) {

        if (newBaseUrl == null
                || newBaseUrl.trim().isEmpty()) {

            Log.e(TAG,
                    "Nouvelle URL invalide");
            return;
        }

        String normalizedUrl = newBaseUrl.trim();

        if (!normalizedUrl.endsWith("/")) {
            normalizedUrl += "/";
        }

        if (!normalizedUrl.startsWith("http://")
                && !normalizedUrl.startsWith("https://")) {

            Log.e(TAG,
                    "L'URL doit commencer par HTTP ou HTTPS");
            return;
        }

        baseUrl = normalizedUrl;

        // Recréer Retrofit lors du prochain appel.
        retrofit = null;
        apiService = null;

        Log.d(TAG,
                "Nouvelle Base URL = " + baseUrl);
    }

    public static synchronized String getBaseUrl() {
        return baseUrl;
    }
}
