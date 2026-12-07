// Archivo: ReplayBuffer.java
package com.example.telekofinalbattle.logic;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.Random;
import java.util.List; 
import java.util.ArrayList; 

/**
 * ReplayBuffer.java
 * Almacena las transiciones para que el Agente RL pueda muestrear experiencias.
 */
public class ReplayBuffer implements Serializable { 
    private static final long serialVersionUID = 1L; 

    private final int MAX_SIZE = 50000; 
    private final LinkedList<Transicion> buffer = new LinkedList<>();
    
    // CORRECCIÓN: 'random' no debe ser 'final' si se reasigna después de la deserialización.
    private transient Random random = new Random(); 

    public void add(Transicion t) {
        if (buffer.size() == MAX_SIZE) {
            buffer.removeFirst(); 
        }
        buffer.addLast(t);
    }

    /**
     * Simula el muestreo de un lote (batch) de experiencias.
     */
    public List<Transicion> sample(int batchSize) {
        if (this.random == null) {
            this.random = new Random();
        }

        if (buffer.size() < batchSize) {
            return new ArrayList<>(); 
        }

        List<Transicion> batch = new ArrayList<>(batchSize);
        for (int i = 0; i < batchSize; i++) {
            int randomIndex = random.nextInt(buffer.size());
            batch.add(buffer.get(randomIndex));
        }
        return batch;
    }

    public int size() {
        return buffer.size();
    }
}