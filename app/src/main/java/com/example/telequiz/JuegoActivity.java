package com.example.telequiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class JuegoActivity extends AppCompatActivity {
    private TextView tvNombreApp, tvTematica, tvPregunta, tvPuntaje, tvNumeroPregunta;
    private Button btnVolver, btnPerfil, btnPistas, btnAnterior, btnSiguiente;
    private Button btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4;

    private String tematica;
    private List<Pregunta> preguntas;
    private int preguntaActual = 0;
    private int puntajeTotal = 0;
    private int pistasUsadas = 0;
    private boolean[] preguntasRespondidas = new boolean[7];
    private boolean[] respuestasCorrectas = new boolean[7];
    private int[] puntajesPorPregunta = new int[7];
    private int[] pistasUsadasPorPregunta = new int[7];
    private int rachaConsecutiva = 0;
    private boolean ultimaRespuestaCorrecta = false;
    private long tiempoInicio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_juego);

        tiempoInicio = System.currentTimeMillis();
        tematica = getIntent().getStringExtra("tematica");

        inicializarVistas();
        configurarListeners();
        generarPreguntas();
        mostrarPregunta();
    }

    private void inicializarVistas() {
        tvNombreApp = findViewById(R.id.tvNombreApp);
        tvTematica = findViewById(R.id.tvTematica);
        tvPregunta = findViewById(R.id.tvPregunta);
        tvPuntaje = findViewById(R.id.tvPuntaje);
        tvNumeroPregunta = findViewById(R.id.tvNumeroPregunta);

        btnVolver = findViewById(R.id.btnVolver);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnPistas = findViewById(R.id.btnPistas);
        btnAnterior = findViewById(R.id.btnAnterior);
        btnSiguiente = findViewById(R.id.btnSiguiente);

        btnOpcion1 = findViewById(R.id.btnOpcion1);
        btnOpcion2 = findViewById(R.id.btnOpcion2);
        btnOpcion3 = findViewById(R.id.btnOpcion3);
        btnOpcion4 = findViewById(R.id.btnOpcion4);

        tvTematica.setText("Temática: " + tematica);
        actualizarPuntaje();
    }

    private void configurarListeners() {
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Guardar partida cancelada
                guardarPartidaCancelada();
                finish();
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(JuegoActivity.this, PerfilEstadisticasActivity.class);
                intent.putExtra("partidaEnCurso", true);
                startActivity(intent);
            }
        });

        btnPistas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                usarPista();
            }
        });

        btnAnterior.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (preguntaActual > 0) {
                    preguntaActual--;
                    mostrarPregunta();
                }
            }
        });

        btnSiguiente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (preguntaActual < 6 && preguntasRespondidas[preguntaActual + 1]) {
                    preguntaActual++;
                    mostrarPregunta();
                }
            }
        });

        configurarListenersOpciones();
    }

    private void configurarListenersOpciones() {
        View.OnClickListener opcionListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!preguntasRespondidas[preguntaActual]) {
                    responderPregunta((Button) v);
                }
            }
        };

        btnOpcion1.setOnClickListener(opcionListener);
        btnOpcion2.setOnClickListener(opcionListener);
        btnOpcion3.setOnClickListener(opcionListener);
        btnOpcion4.setOnClickListener(opcionListener);
    }

    private void generarPreguntas() {
        preguntas = new ArrayList<>();

        if (tematica.equals("Redes")) {
            generarPreguntasRedes();
        } else if (tematica.equals("Ciberseguridad")) {
            generarPreguntasCiberseguridad();
        } else if (tematica.equals("Microondas")) {
            generarPreguntasMicroondas();
        }

        Collections.shuffle(preguntas);

        preguntas = preguntas.subList(0, 7);

        for (Pregunta pregunta : preguntas) {
            pregunta.mezclarOpciones();
        }
    }

    private void generarPreguntasRedes() {
        preguntas.add(new Pregunta("¿Qué significa TCP/IP?",
                new String[]{"Transmission Control Protocol / Internet Protocol", "Transport Control Packet / Internal Protocol", "Transfer Connection Program / Inter Protocol", "Telecom Control Protocol / Internet Package"}, 0));
        preguntas.add(new Pregunta("¿Cuál es el puerto por defecto del protocolo HTTPS?",
                new String[]{"443", "80", "22", "25"}, 0));
        preguntas.add(new Pregunta("¿Qué dirección IPv6 representa el loopback?",
                new String[]{"::1", "127.0.0.1", "fe80::1", "192.168.0.1"}, 0));
        preguntas.add(new Pregunta("¿Qué capa del modelo OSI se encarga del direccionamiento lógico?",
                new String[]{"Capa 3 - Red", "Capa 2 - Enlace de datos", "Capa 4 - Transporte", "Capa 1 - Física"}, 0));
        preguntas.add(new Pregunta("¿Cuál es la velocidad de transmisión típica de una red Ethernet 100BASE-TX?",
                new String[]{"100 Mbps", "10 Mbps", "1 Gbps", "10 Gbps"}, 0));
        preguntas.add(new Pregunta("¿Qué protocolo se utiliza para asignar direcciones IP dinámicas?",
                new String[]{"DHCP", "DNS", "ARP", "ICMP"}, 0));
        preguntas.add(new Pregunta("¿Cuál es el tamaño de la cabecera IPv4 sin opciones?",
                new String[]{"20 bytes", "32 bytes", "64 bytes", "8 bytes"}, 0));
        preguntas.add(new Pregunta("¿Qué protocolo se usa para traducir nombres de dominio a direcciones IP?",
                new String[]{"DNS", "NAT", "ICMP", "BGP"}, 0));
    }


    private void generarPreguntasCiberseguridad() {
        preguntas.add(new Pregunta("¿Qué es un firewall en telecomunicaciones?",
                new String[]{"Dispositivo que filtra tráfico de red", "Router de alta velocidad", "Servidor DNS", "Sistema de backup"}, 0));
        preguntas.add(new Pregunta("¿Qué significa MITM?",
                new String[]{"Man In The Middle", "Machine In The Mainframe", "Malware In The Memory", "Mobile Internet Transmission Mode"}, 0));
        preguntas.add(new Pregunta("¿Qué protocolo asegura la confidencialidad en redes inalámbricas?",
                new String[]{"WPA2", "HTTP", "FTP", "SMTP"}, 0));
        preguntas.add(new Pregunta("¿Qué puerto utiliza el protocolo SSH?",
                new String[]{"22", "23", "80", "110"}, 0));
        preguntas.add(new Pregunta("¿Qué es un ataque DoS/DDoS?",
                new String[]{"Saturación de un servicio para dejarlo inoperativo", "Un virus que borra datos", "Una interceptación de tráfico", "Un robo de contraseñas"}, 0));
        preguntas.add(new Pregunta("¿Qué significa la 'C' en la tríada de seguridad CIA?",
                new String[]{"Confidencialidad", "Control", "Confiabilidad", "Certificación"}, 0));
        preguntas.add(new Pregunta("¿Qué herramienta se usa para analizar tráfico de red?",
                new String[]{"Wireshark", "Apache", "SQL", "Nmap"}, 0));
        preguntas.add(new Pregunta("¿Qué es un certificado digital?",
                new String[]{"Prueba de identidad electrónica", "Un tipo de firewall", "Un protocolo de encriptación", "Un exploit"}, 0));
    }

    private void generarPreguntasMicroondas() {
        preguntas.add(new Pregunta("¿Qué banda de frecuencia utilizan los hornos microondas?",
                new String[]{"2.45 GHz (ISM)", "5 GHz", "900 MHz", "10 GHz"}, 0));
        preguntas.add(new Pregunta("¿Qué parámetro describe las pérdidas en un radioenlace?",
                new String[]{"Atenuación", "Potencia", "Ancho de banda", "Capacidad"}, 0));
        preguntas.add(new Pregunta("¿Qué tipo de antena se usa comúnmente en enlaces de microondas?",
                new String[]{"Parabólica", "Dipolo", "Yagi-Uda", "Patch"}, 0));
        preguntas.add(new Pregunta("¿Qué fenómeno afecta más a las ondas de microondas?",
                new String[]{"Lluvia (rain fade)", "Difracción", "Reflexión en baja frecuencia", "Efecto Doppler"}, 0));
        preguntas.add(new Pregunta("¿Cuál es el rango típico de frecuencias de los sistemas de microondas terrestres?",
                new String[]{"1 GHz a 60 GHz", "100 MHz a 500 MHz", "60 GHz a 100 GHz", "10 MHz a 50 MHz"}, 0));
        preguntas.add(new Pregunta("¿Qué dispositivo genera las microondas en un horno?",
                new String[]{"Magnetrón", "Transistor", "Oscilador RC", "Cristal de cuarzo"}, 0));
        preguntas.add(new Pregunta("¿Qué técnica permite reutilizar frecuencias en enlaces satelitales?",
                new String[]{"Polarización ortogonal", "Salto de frecuencia", "Spread spectrum", "Multiplexación FDM"}, 0));
        preguntas.add(new Pregunta("¿Qué parámetro mide la directividad de una antena?",
                new String[]{"Ganancia", "VSWR", "Impedancia", "Ruido térmico"}, 0));
    }

    private void mostrarPregunta() {
        Pregunta pregunta = preguntas.get(preguntaActual);

        tvNumeroPregunta.setText("Pregunta " + (preguntaActual + 1) + " de 7");
        tvPregunta.setText(pregunta.getTexto());

        String[] opciones = pregunta.getOpciones();
        btnOpcion1.setText("A) " + opciones[0]);
        btnOpcion2.setText("B) " + opciones[1]);
        btnOpcion3.setText("C) " + opciones[2]);
        btnOpcion4.setText("D) " + opciones[3]);

        resetearColoresBotones();

        if (preguntasRespondidas[preguntaActual]) {
            mostrarResultadoPregunta();
        }

        btnAnterior.setEnabled(preguntaActual > 0);
        btnSiguiente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (preguntaActual < 6) {
                    preguntaActual++;
                    mostrarPregunta();
                } else {
                    terminarJuego();
                }
            }
        });

        btnPistas.setEnabled(pistasUsadas < 3 && pistasUsadasPorPregunta[preguntaActual] == 0 && !preguntasRespondidas[preguntaActual]);
        btnPistas.setText("Pistas (" + (3 - pistasUsadas) + ")");

        actualizarPuntaje();
    }

    private void resetearColoresBotones() {
        btnOpcion1.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnOpcion2.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnOpcion3.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnOpcion4.setBackgroundColor(Color.parseColor("#E0E0E0"));
    }

    private void mostrarResultadoPregunta() {
        Pregunta pregunta = preguntas.get(preguntaActual);
        int respuestaCorrecta = pregunta.getRespuestaCorrecta();

        Button[] botones = {btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4};

        botones[respuestaCorrecta].setBackgroundColor(Color.parseColor("#4CAF50"));

        if (!respuestasCorrectas[preguntaActual]) {
        }

        tvPregunta.setText(pregunta.getTexto() + "\n\nPuntaje obtenido: " + puntajesPorPregunta[preguntaActual]);
    }

    private void responderPregunta(Button botonPresionado) {
        Pregunta pregunta = preguntas.get(preguntaActual);
        int respuestaSeleccionada = -1;

        if (botonPresionado == btnOpcion1) respuestaSeleccionada = 0;
        else if (botonPresionado == btnOpcion2) respuestaSeleccionada = 1;
        else if (botonPresionado == btnOpcion3) respuestaSeleccionada = 2;
        else if (botonPresionado == btnOpcion4) respuestaSeleccionada = 3;

        boolean esCorrecta = respuestaSeleccionada == pregunta.getRespuestaCorrecta();

        int puntajePregunta = calcularPuntajePregunta(esCorrecta);

        preguntasRespondidas[preguntaActual] = true;
        respuestasCorrectas[preguntaActual] = esCorrecta;
        puntajesPorPregunta[preguntaActual] = puntajePregunta;
        puntajeTotal += puntajePregunta;

        Button[] botones = {btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4};
        botones[pregunta.getRespuestaCorrecta()].setBackgroundColor(Color.parseColor("#4CAF50"));

        if (!esCorrecta) {
            botonPresionado.setBackgroundColor(Color.parseColor("#F44336"));
        }

        if (todasPreguntasRespondidas()) {
            terminarJuego();
        } else {
            if (preguntaActual < 6) {
                new android.os.Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        preguntaActual++;
                        mostrarPregunta();
                    }
                }, 1500);
            }
        }

        actualizarPuntaje();
    }

    private int calcularPuntajePregunta(boolean esCorrecta) {
        int puntajeBase = esCorrecta ? 2 : -3;
        int multiplicador = 1;

        if (esCorrecta && ultimaRespuestaCorrecta) {
            rachaConsecutiva++;
            multiplicador = (int) Math.pow(2, rachaConsecutiva);
        } else if (!esCorrecta && !ultimaRespuestaCorrecta && preguntaActual > 0) {
            rachaConsecutiva++;
            multiplicador = (int) Math.pow(2, rachaConsecutiva);
        } else {
            rachaConsecutiva = 0;
        }

        ultimaRespuestaCorrecta = esCorrecta;

        return puntajeBase * multiplicador;
    }

    private void usarPista() {
        if (pistasUsadas >= 3 || pistasUsadasPorPregunta[preguntaActual] > 0 || preguntasRespondidas[preguntaActual]) {
            return;
        }

        Pregunta pregunta = preguntas.get(preguntaActual);
        Button[] botones = {btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4};

        List<Integer> opcionesIncorrectas = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != pregunta.getRespuestaCorrecta()) {
                opcionesIncorrectas.add(i);
            }
        }

        Collections.shuffle(opcionesIncorrectas);
        int opcionADescartar = opcionesIncorrectas.get(0);

        botones[opcionADescartar].setBackgroundColor(Color.parseColor("#BDBDBD"));
        botones[opcionADescartar].setEnabled(false);

        pistasUsadas++;
        pistasUsadasPorPregunta[preguntaActual] = 1;

        btnPistas.setText("Pistas (" + (3 - pistasUsadas) + ")");
        btnPistas.setEnabled(false);

        Toast.makeText(this, "Pista usada: Se ha descartado una opción incorrecta", Toast.LENGTH_SHORT).show();
    }

    private boolean todasPreguntasRespondidas() {
        for (boolean respondida : preguntasRespondidas) {
            if (!respondida) return false;
        }
        return true;
    }

    private void terminarJuego() {
        long tiempoFin = System.currentTimeMillis();
        long duracionMs = tiempoFin - tiempoInicio;
        int duracionSegundos = (int) (duracionMs / 1000);

        guardarResultadoPartida(duracionSegundos, false);

        Intent intent = new Intent(JuegoActivity.this, ResultadosActivity.class);
        intent.putExtra("puntajeTotal", puntajeTotal);
        intent.putExtra("duracion", duracionSegundos);
        intent.putExtra("tematica", tematica);
        startActivity(intent);
        finish();
    }

    private void guardarPartidaCancelada() {
        long tiempoFin = System.currentTimeMillis();
        long duracionMs = tiempoFin - tiempoInicio;
        int duracionSegundos = (int) (duracionMs / 1000);

        guardarResultadoPartida(duracionSegundos, true);
    }

    private void guardarResultadoPartida(int duracion, boolean cancelada) {
        SharedPreferences prefs = getSharedPreferences("TeleQuizPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        int partidasJugadas = prefs.getInt("partidasJugadas", 0) + 1;
        editor.putInt("partidasJugadas", partidasJugadas);

        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String resultado = cancelada ? "Canceló" : String.valueOf(puntajeTotal);
        String entrada = fecha + "|" + tematica + "|" + resultado + "|" + duracion;

        Set<String> historial = prefs.getStringSet("historialPartidas", new HashSet<String>());
        historial = new HashSet<>(historial); // Crear copia mutable
        historial.add(entrada);
        editor.putStringSet("historialPartidas", historial);

        editor.apply();
    }

    private void actualizarPuntaje() {
        tvPuntaje.setText("Puntaje: " + puntajeTotal);

        if (puntajeTotal >= 0) {
            tvPuntaje.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            tvPuntaje.setTextColor(Color.parseColor("#F44336"));
        }
    }
}