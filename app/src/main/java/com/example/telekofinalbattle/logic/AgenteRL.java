// Archivo: AgenteRL.java
package com.example.telekofinalbattle.logic;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.List;
import java.util.Vector;
import java.util.Random;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.HashMap; 
import java.util.Collections; 
import java.util.Locale;
import android.content.Context;
import java.io.InputStream;
import java.io.ObjectInputStream;

public class AgenteRL implements Serializable { 
    
    private static final long serialVersionUID = 3L; 
    
    private static final int DIMENSION_ESTADO = 43; 
    private static final int MAX_ACCIONES = 7;        
    private static final int MAX_PERSONAJES = 10; 
    
    private transient Random random = new Random(); 
    
    // --- COMPONENTES Q-LEARNING ---
    private HashMap<String, Vector<Double>> tablaQ = new HashMap<>(); 
    private final double ALFA = 0.1;   // Tasa de aprendizaje (Learning Rate)
    private final double GAMMA = 0.99; // Factor de descuento (Discount Factor)
    // -----------------------------
    
    ReplayBuffer replayBuffer; 

    private final int BATCH_SIZE = 32; 

    private static final double MAX_HP = 400.0;     
    private static final double MAX_KI = 100.0;     
    private static final double MAX_ATK = 55.0;     
    private static final double MAX_DEF = 40.0;     
    private static final double MAX_VEL = 95.0;     

    public double epsilon = 1.0; 

    public AgenteRL() {
        this.replayBuffer = new ReplayBuffer(); 
        if (this.random == null) {
            this.random = new Random();
        }
        System.out.println("[RL] Agente inicializado. Epsilon inicial: 1.0"); 
    }
    
    /**
     * Convierte el vector de estado continuo en una clave de String (discretizado).
     */
    private String obtenerClaveEstado(Vector<Double> estado) {
        StringBuilder sb = new StringBuilder();
        // Usamos solo 2 decimales para la precisión de la clave.
        for (Double val : estado) {
            sb.append(String.format(Locale.US, "%.2f", val)).append("|");
        }
        return sb.toString();
    }

    private void inicializarEstado(String claveEstado, int numAcciones) {
        Vector<Double> qValores = new Vector<>(numAcciones);
        for (int i = 0; i < numAcciones; i++) {
            qValores.add(0.0); // Inicializar Q-valores a cero
        }
        tablaQ.put(claveEstado, qValores);
    }
    
    // --- MÉTODOS DE ACCESO PÚBLICO (GETTERS/SETTERS/SERIALIZACIÓN) ---
    
    public ReplayBuffer getReplayBuffer() {
        if (this.replayBuffer == null) {
            this.replayBuffer = new ReplayBuffer(); 
        }
        return replayBuffer;
    }

    public void setReplayBuffer(ReplayBuffer buffer) {
        this.replayBuffer = buffer;
    }
    
    public void guardarEstado(String archivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(this);
            System.out.println("[RL] Estado del agente guardado exitosamente en " + archivo);
        } catch (Exception e) {
            System.err.println("[RL ERROR] No se pudo guardar el estado: " + e.getMessage());
        }
    }

    public static AgenteRL cargarEstado(String archivo) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            AgenteRL agente = (AgenteRL) ois.readObject();
            agente.random = new Random();
            if (agente.replayBuffer == null) {
                agente.replayBuffer = new ReplayBuffer(); 
            }
            if (agente.tablaQ == null) {
                agente.tablaQ = new HashMap<>();
            }
            System.out.println("[RL] Estado del agente cargado. Epsilon: " + agente.epsilon);
            return agente;
        } catch (java.io.FileNotFoundException e) {
            System.out.println("[RL] Archivo de estado no encontrado. Iniciando nuevo entrenamiento.");
            return new AgenteRL(); 
        } catch (Exception e) {
            System.err.println("[RL ERROR] Error al cargar el estado: " + e.getMessage());
            e.printStackTrace();
            return new AgenteRL(); 
        }
    }

    // Método especial para Android (Lee desde Assets)
    public static AgenteRL cargarEstadoDesdeAssets(Context context, String nombreArchivo) {
        try {
            // Abrimos el archivo desde la carpeta assets de la app
            InputStream is = context.getAssets().open(nombreArchivo);
            ObjectInputStream ois = new ObjectInputStream(is);
            AgenteRL agente = (AgenteRL) ois.readObject();
            ois.close();
            is.close();
            System.out.println("Agente RL cargado correctamente desde Assets.");
            return agente;
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error cargando Agente RL desde Assets: " + e.getMessage());
            return new AgenteRL(); // Si falla, devolvemos uno vacío para no romper el juego
        }
    }
    
    // --- LÓGICA DE DRAFT RL ---
    
    // [CÓDIGO SIN CAMBIOS PARA DRAFT]
    public int seleccionarAccionDraft(Vector<Double> estadoDraft, List<String> disponibles) {
        if (disponibles.isEmpty()) return -1; 

        if (random.nextDouble() < epsilon) {
            return random.nextInt(disponibles.size());
        } else {
            // MODO EXPLOTACIÓN para el Draft (aún pendiente de tabla Q Draft, usa aleatorio temporalmente)
            return random.nextInt(disponibles.size());
        }
    }
    
    public Vector<Double> obtenerEstadoDraft(List<String> todosLosNombres, List<String> ocupados) {
        // [CÓDIGO SIN CAMBIOS PARA DRAFT]
        Vector<Double> estado = new Vector<>(MAX_PERSONAJES);
        for (String nombre : todosLosNombres) {
            estado.add(ocupados.contains(nombre) ? 1.0 : 0.0);
        }
        return estado;
    }
    
    // --- LÓGICA DE COMBATE RL ---
    
    /**
     * MODIFICADO: Implementa la política Epsilon-Greedy usando la tabla Q.
     */
    public int seleccionarAccion(Vector<Double> estado) {
        if (random.nextDouble() < epsilon) {
            // Exploración: Elegir una acción aleatoria
            return random.nextInt(MAX_ACCIONES);
        } else {
            // Explotación: Elegir la mejor acción de la Tabla Q
            String claveEstado = obtenerClaveEstado(estado);
            
            if (!tablaQ.containsKey(claveEstado)) {
                inicializarEstado(claveEstado, MAX_ACCIONES);
            }
            
            Vector<Double> qValores = tablaQ.get(claveEstado);
            
            int mejorAccion = 0;
            double maxQ = -Double.MAX_VALUE;
            
            // Busca la acción (índice) con el valor Q más alto
            for (int i = 0; i < qValores.size(); i++) {
                if (qValores.get(i) > maxQ) {
                    maxQ = qValores.get(i);
                    mejorAccion = i;
                }
            }
            return mejorAccion;
        }
    }
    
    public Vector<Double> obtenerEstado(List<Personaje> equipoJugador, List<Personaje> equipoIA) {
        // [CÓDIGO SIN CAMBIOS]
        Vector<Double> estado = new Vector<>(DIMENSION_ESTADO);
        List<Personaje> todos = new java.util.ArrayList<>();
        todos.addAll(equipoJugador);
        todos.addAll(equipoIA);

        for (Personaje p : todos) {
            double[] stats = p.obtenerStatsBaseRL();
            estado.add(stats[0] / MAX_HP);      
            estado.add(stats[1] / MAX_KI);      
            estado.add(stats[2] / MAX_ATK);     
            estado.add(stats[3] / MAX_ATK);     
            estado.add(stats[4] / MAX_DEF);     
            estado.add(stats[5] / MAX_VEL);     
            estado.add(stats[6]);               
        }

        int kosJugador = (int) equipoJugador.stream().filter(p -> !p.estaVivo()).count();
        int kosIA = (int) equipoIA.stream().filter(p -> !p.estaVivo()).count();
        estado.add((double) (kosIA - kosJugador));

        return estado;
    }

    public Ataque mapearAccion(int indice, Personaje iaActivo, List<Personaje> equipoIA, Ataque ATAQUE_CAMBIO) {
        // [CÓDIGO SIN CAMBIOS]
        List<Ataque> movimientos = iaActivo.getMovimientos();

        if (indice < movimientos.size()) {
             return movimientos.get(indice);
        }

        if (indice >= movimientos.size()) {
            List<Personaje> disponibles = equipoIA.stream()
                .filter(p -> p.estaVivo() && p != iaActivo)
                .collect(java.util.stream.Collectors.toList());

            int indiceRelevo = indice - movimientos.size(); 

            if (indiceRelevo < disponibles.size()) {
                Personaje nuevo = disponibles.get(indiceRelevo);
                iaActivo.resetearDefensaTemporal(); 
                return ATAQUE_CAMBIO;
            } else {
                return movimientos.get(0); 
            }
        }
        
        return movimientos.get(0); 
    }
    
    public double calcularRecompensa(int vidaIAAntes, int vidaJAntes, Personaje iaActivo, Personaje jugadorActivo, boolean victoria, boolean derrota) {
        // [CÓDIGO SIN CAMBIOS]
        double recompensa = 0.0;
        double danioRecibido = vidaIAAntes - iaActivo.getVidaActual();
        double danioInfligido = vidaJAntes - jugadorActivo.getVidaActual();
        
        recompensa += (danioInfligido * 0.2);
        recompensa -= (danioRecibido * 0.1);

        if (victoria) recompensa += 50.0;
        if (derrota) recompensa -= 50.0;
        
        if (!jugadorActivo.estaVivo() && danioInfligido > 0) recompensa += 10.0;
        if (!iaActivo.estaVivo() && danioRecibido > 0) recompensa -= 10.0;

        return recompensa;
    }

    /**
     * MODIFICADO: Implementa la regla de actualización del Q-Learning (Online).
     */
    public void entrenar(Vector<Double> estadoAntes, int accion, double recompensa, Vector<Double> estadoDespues) {
        // 1. Almacenar la transición (mantenido para futuro uso de Replay Buffer)
        Transicion t = new Transicion(estadoAntes, accion, recompensa, estadoDespues);
        replayBuffer.add(t);
        
        // 2. Ejecutar el paso de Q-Learning (Aprendizaje Online)
        
        String claveAntes = obtenerClaveEstado(estadoAntes);
        String claveDespues = obtenerClaveEstado(estadoDespues);
        
        // Inicializar estados si no existen
        if (!tablaQ.containsKey(claveAntes)) {
            inicializarEstado(claveAntes, MAX_ACCIONES);
        }
        if (!tablaQ.containsKey(claveDespues)) {
            inicializarEstado(claveDespues, MAX_ACCIONES);
        }
        
        Vector<Double> qValoresAntes = tablaQ.get(claveAntes);
        Vector<Double> qValoresDespues = tablaQ.get(claveDespues);
        
        // Encontrar el Q-valor máximo del estado siguiente (max(Q(S', a')))
        double maxQDespues = Collections.max(qValoresDespues);
        
        // Regla de Actualización Q-Learning:
        // Q(S, A) = Q(S, A) + ALFA * [R + GAMMA * max(Q(S', a')) - Q(S, A)]
        
        double qActual = qValoresAntes.get(accion);
        double nuevoQ = qActual + ALFA * (recompensa + GAMMA * maxQDespues - qActual);
        
        // Actualizar la tabla Q
        qValoresAntes.set(accion, nuevoQ);
    }
}