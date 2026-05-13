package com.ovnigym.app.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.ovnigym.app.R;

public class NotificationHelper {
    private static final String CHANNEL_ID = "OVNI_GYM_ALERT";

    public static void sendMotiveNotification(Context context, String musculo) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Crear el canal (Obligatorio para Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Órdenes de AstroIA",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Comunicaciones de la flota OVNIGym");
            channel.enableVibration(true);
            manager.createNotificationChannel(channel);
        }

        // Construcción de la notificación con estilo expandible
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info) // Puedes cambiarlo por R.drawable.tu_icono
                .setContentTitle("🛸 ORDEN DE LA FLOTA")
                .setContentText("AstroIA detecta debilidad en: " + musculo)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Recluta, la IA ha analizado tus datos. El sector " + musculo + " requiere atención inmediata. Inicia el protocolo ahora."))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVibrate(new long[]{1000, 500, 1000}) // Patrón de vibración (espera, vibra, espera)
                .setAutoCancel(true);

        manager.notify(101, builder.build());
    }
}