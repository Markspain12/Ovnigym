package com.ovnigym.app.ui.fragments;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ovnigym.app.R;
import com.ovnigym.app.database.AppDatabase;
import com.ovnigym.app.database.entities.MisionEntity;
import com.ovnigym.app.logic.WgerService;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private LinearLayout misionesContainer, calendarContainer;
    private ProgressBar pbMisiones;
    private TextView tvProgreso;
    private AppDatabase db;
    private String fechaSeleccionada;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle saved) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);
        db = AppDatabase.getDatabase(requireContext());

        misionesContainer = view.findViewById(R.id.misiones_container);
        calendarContainer = view.findViewById(R.id.calendar_container);
        pbMisiones = view.findViewById(R.id.pb_misiones);
        tvProgreso = view.findViewById(R.id.tv_progreso_texto);

        if (pbMisiones != null) {
            pbMisiones.getProgressDrawable().setColorFilter(Color.parseColor("#39FF14"), PorterDuff.Mode.SRC_IN);
        }

        // Botón Generar IA
        view.findViewById(R.id.btn_generate_ai).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                obtenerMisionDesdeLocal();
            }
        });

        // Botón Planificar Manual
        view.findViewById(R.id.btn_planificar_manual).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_home_to_planificacion);
            }
        });

        // BOTÓN MAPA
        View btnMapa = view.findViewById(R.id.btn_mapa);
        if (btnMapa != null) {
            btnMapa.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Navigation.findNavController(v).navigate(R.id.action_home_to_mapa);
                    } catch (Exception e) {
                        Log.e("OVNI_NAV", "Error mapa: " + e.getMessage());
                    }
                }
            });
        }

        // Botón Limpiar
        view.findViewById(R.id.btn_limpiar_misiones).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Context ctx = getContext();
                        if (ctx == null) return;
                        String nick = ctx.getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE).getString("nick_actual", "Invitado");
                        db.misionDao().borrarMisionesDeFecha(fechaSeleccionada, nick);
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                actualizarInterfaz();
                            }
                        });
                    }
                }).start();
            }
        });

        fechaSeleccionada = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        setupCalendario();
        actualizarInterfaz();
    }

    private void lanzarAnimacionMisionCompletada(int xp) {
        if (getContext() == null) return;
        final Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.pop_up_xp);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setDimAmount(0.7f);
        }

        TextView tvXp = dialog.findViewById(R.id.tv_xp_ganada);
        if (tvXp != null) tvXp.setText("+" + xp + " XP");

        dialog.show();

        View layout = dialog.findViewById(R.id.tv_xp_ganada);
        if (layout != null) {
            Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.pop_in);
            layout.startAnimation(anim);
        }

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                dialog.dismiss();
            }
        }, 2000);
    }

    private void mostrarPopUpAscenso(int nuevoNivel) {
        if (getContext() == null) return;
        final Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.pop_up_ascenso);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setDimAmount(0.9f);
        }

        TextView tvRango = dialog.findViewById(R.id.tv_nuevo_rango);
        if (tvRango != null) tvRango.setText("RANGO NIVEL " + nuevoNivel);

        Button btnAceptar = dialog.findViewById(R.id.btn_aceptar_ascenso);
        if (btnAceptar != null) {
            btnAceptar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
        }
        dialog.show();
    }

    private void actualizarInterfaz() {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences p = getContext().getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
        final String nick = p.getString("nick_actual", "Invitado");

        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<MisionEntity> misiones = db.misionDao().obtenerMisionesPorFecha(fechaSeleccionada, nick);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (!isAdded() || misionesContainer == null) return;
                        misionesContainer.removeAllViews();
                        int completadas = 0;

                        if (misiones != null && !misiones.isEmpty()) {
                            for (final MisionEntity m : misiones) {
                                if (m.completada) completadas++;
                                View v = LayoutInflater.from(getContext()).inflate(R.layout.item_mision_resumen, misionesContainer, false);

                                TextView tvTitulo = v.findViewById(R.id.tv_mision_titulo);
                                // IMPORTANTE: Usamos m.titulo para respetar el nombre guardado (IA o Manual)
                                tvTitulo.setText(m.titulo);
                                ((TextView)v.findViewById(R.id.tv_mision_desc)).setText(m.descripcion);
                                ((TextView)v.findViewById(R.id.tv_mision_fecha)).setText(m.fecha);

                                if ("ESPECIAL".equals(m.tipo)) {
                                    tvTitulo.setTextColor(Color.YELLOW);
                                }

                                if (m.completada) {
                                    v.setAlpha(0.4f);
                                } else {
                                    v.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View view) {
                                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                                            if ("ESPECIAL".equals(m.tipo)) {
                                                completarMisionAscenso(m);
                                            } else {
                                                manejarCumplimientoMision(m, nick);
                                            }
                                        }
                                    });
                                }
                                misionesContainer.addView(v);
                            }
                            pbMisiones.setMax(misiones.size());
                            pbMisiones.setProgress(completadas);
                            tvProgreso.setText(nick + ": " + completadas + "/" + misiones.size());
                        } else {
                            pbMisiones.setProgress(0);
                            tvProgreso.setText("SECTOR VACÍO");
                        }
                    }
                });
            }
        }).start();
    }

    private void completarMisionAscenso(final MisionEntity m) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                m.completada = true;
                db.misionDao().actualizarMision(m);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        mostrarPopUpAscenso(m.nivelRequerido);
                        actualizarInterfaz();
                    }
                });
            }
        }).start();
    }

    private void manejarCumplimientoMision(final MisionEntity m, final String nick) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                m.completada = true;
                db.misionDao().actualizarMision(m);
                sumarXP(100);
                sumarMisionTotal();

                SharedPreferences p = requireContext().getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
                int xpTotal = p.getInt("xp_" + nick, 0);

                // Solo genera ascenso si el XP es múltiplo de 500 y mayor que 0
                final boolean desbloqueaPrueba = (xpTotal > 0 && xpTotal % 500 == 0);
                final int nivelSiguiente = (xpTotal / 500) + 1;

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        lanzarAnimacionMisionCompletada(100);
                        if (desbloqueaPrueba) {
                            generarMisionAscenso(nivelSiguiente);
                        }
                        actualizarInterfaz();
                    }
                });
            }
        }).start();
    }

    private void generarMisionAscenso(final int nuevoNivel) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Context ctx = getContext();
                if (ctx == null) return;
                String nick = ctx.getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE).getString("nick_actual", "Invitado");
                MisionEntity m = new MisionEntity(nick, fechaSeleccionada, "🚀 PRUEBA DE RANGO " + nuevoNivel, "Misión especial de ascenso.", nuevoNivel, "ESPECIAL");
                db.misionDao().insertarMision(m);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        actualizarInterfaz();
                    }
                });
            }
        }).start();
    }

    private void obtenerMisionDesdeLocal() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Context ctx = getContext();
                    if (ctx == null) return;
                    InputStream is = ctx.getAssets().open("ejercicios.json");
                    byte[] buffer = new byte[is.available()];
                    is.read(buffer); is.close();
                    List<WgerService.ExerciseDetailed> lista = new Gson().fromJson(new String(buffer, StandardCharsets.UTF_8), new TypeToken<List<WgerService.ExerciseDetailed>>(){}.getType());

                    if (lista != null && !lista.isEmpty()) {
                        Collections.shuffle(lista);
                        final WgerService.ExerciseDetailed ej = lista.get(0);
                        final String nick = ctx.getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE).getString("nick_actual", "Invitado");
                        db.misionDao().insertarMision(new MisionEntity(nick, fechaSeleccionada, "MISION: " + ej.name.toUpperCase(), ej.description, 1, "IA"));
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                actualizarInterfaz();
                            }
                        });
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }).start();
    }

    private void sumarXP(int cant) {
        if (!isAdded()) return;
        SharedPreferences p = requireContext().getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
        String nick = p.getString("nick_actual", "Invitado");
        p.edit().putInt("xp_" + nick, p.getInt("xp_" + nick, 0) + cant).apply();
    }

    private void sumarMisionTotal() {
        if (!isAdded()) return;
        SharedPreferences p = requireContext().getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
        String nick = p.getString("nick_actual", "Invitado");
        p.edit().putInt("misiones_total_" + nick, p.getInt("misiones_total_" + nick, 0) + 1).apply();
    }

    private void setupCalendario() {
        if (calendarContainer == null) return;
        calendarContainer.removeAllViews();

        // Obtenemos la fecha de HOY real para compararla
        String hoyReal = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -2); // Empezamos hace 2 días

        for (int i = 0; i < 7; i++) {
            View dV = getLayoutInflater().inflate(R.layout.item_calendar_day, calendarContainer, false);
            final String fechaDelItem = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime());

            // Configurar número de día
            ((TextView) dV.findViewById(R.id.tv_day_number)).setText(new SimpleDateFormat("dd", Locale.getDefault()).format(cal.getTime()));

            // Configurar nombre del día (LUN, MAR, etc.)
            ((TextView) dV.findViewById(R.id.tv_day_name)).setText(new SimpleDateFormat("EEE", Locale.getDefault()).format(cal.getTime()));

            // LÓGICA DEL INDICADOR (Círculo verde)
            View indicador = dV.findViewById(R.id.current_day_indicator);
            if (indicador != null) {
                // SOLO es visible si la fecha de este item es la fecha de HOY real
                if (fechaDelItem.equals(hoyReal)) {
                    indicador.setVisibility(View.VISIBLE);
                } else {
                    indicador.setVisibility(View.INVISIBLE);
                }
            }

            // LÓGICA DE SELECCIÓN (Opacidad)
            // Si es el día que el usuario ha pulsado, se ve brillante, si no, medio transparente
            dV.setAlpha(fechaDelItem.equals(fechaSeleccionada) ? 1.0f : 0.5f);

            dV.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    fechaSeleccionada = fechaDelItem;
                    setupCalendario(); // Refrescamos el calendario para mover el Alpha
                    actualizarInterfaz(); // Cargamos misiones de ese día
                }
            });

            calendarContainer.addView(dV);
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
    }
}