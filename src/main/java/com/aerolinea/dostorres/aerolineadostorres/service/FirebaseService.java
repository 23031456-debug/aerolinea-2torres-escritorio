package com.aerolinea.dostorres.aerolineadostorres.service;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseService {

    private static Firestore db;

    public static void inicializar() {
        if (db != null) return;

        try (FileInputStream serviceAccount = new FileInputStream("service-account-key.json")) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
            db = FirestoreClient.getFirestore();
            System.out.println("Conexión exitosa con Firebase Firestore (Aerolíneas 2Torres).");
        } catch (IOException e) {
            System.err.println("ERROR: No se encontró 'service-account-key.json' en la raíz del proyecto.");
            e.printStackTrace();
        }
    }

    public static Firestore getFirestore() {
        if (db == null) {
            inicializar();
        }
        return db;
    }
}