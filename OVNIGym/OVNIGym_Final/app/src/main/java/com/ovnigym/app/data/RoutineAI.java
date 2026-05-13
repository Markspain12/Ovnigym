package com.ovnigym.app.data;

import android.content.Context;
import com.ovnigym.app.utils.NotificationHelper;
import java.util.Random;

public class RoutineAI {
    public static void generateProtocol(Context context) {
        String[] grupos = {"ESPALDA (Misión de Tracción)", "PECHO (Misión de Empuje)", "PIERNAS (Propulsión)", "HOMBROS"};
        String hoy = grupos[new Random().nextInt(grupos.length)];

        // Lanzamos la notificación con ánimos
        NotificationHelper.sendMotiveNotification(context, hoy);
    }
}