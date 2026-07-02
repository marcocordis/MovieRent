package com.example.movierent;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;

public class App extends Application {

    public static final String CHANNEL_ID = "rental_expiry";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        scheduleRentalExpiryCheck();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Vencimiento de alquileres",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notificaciones cuando un alquiler esté próximo a vencer");
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }
    }

    private void scheduleRentalExpiryCheck() {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                RentalExpiryWorker.class, 6, TimeUnit.HOURS)
                .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "rental_expiry_check",
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }
}
