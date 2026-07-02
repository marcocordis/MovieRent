package com.example.movierent;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class RentalExpiryWorker extends Worker {

    public RentalExpiryWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            QuerySnapshot snap = Tasks.await(
                    FirebaseFirestore.getInstance()
                            .collection("peliculas")
                            .whereEqualTo("estado", "alquilada")
                            .get(),
                    15, TimeUnit.SECONDS
            );

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date today = new Date();

            SharedPreferences prefs = getApplicationContext()
                    .getSharedPreferences("notified_rentals", Context.MODE_PRIVATE);

            for (com.google.firebase.firestore.DocumentSnapshot doc : snap.getDocuments()) {
                String fechaDevStr = doc.getString("fecha_devolucion");
                String titulo = doc.getString("titulo");
                String docId = doc.getId();

                if (fechaDevStr == null || titulo == null) continue;

                Date fechaDev = sdf.parse(fechaDevStr);
                if (fechaDev == null) continue;

                long diffMs = fechaDev.getTime() - today.getTime();
                long diffDays = TimeUnit.MILLISECONDS.toDays(diffMs);

                if (diffDays >= 1 && diffDays <= 3) {
                    String key = docId + "_" + diffDays;
                    if (!prefs.getBoolean(key, false)) {
                        String msg;
                        if (diffDays == 1) {
                            msg = "\"" + titulo + "\" vence MAÑANA. Devolución: " + fechaDevStr;
                        } else {
                            msg = "\"" + titulo + "\" vence en " + diffDays + " días. Devolución: " + fechaDevStr;
                        }
                        showNotification(msg);
                        prefs.edit().putBoolean(key, true).apply();
                    }
                }
            }
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
    }

    private void showNotification(String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(), App.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Alquiler próximo a vencer")
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_SOUND | NotificationCompat.DEFAULT_VIBRATE)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(getApplicationContext())
                    .notify(message.hashCode(), builder.build());
        } catch (SecurityException ignored) {
        }
    }
}
