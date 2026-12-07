package com.example.telekofinalbattle.logic;

import java.util.List;

public class IAHeuristica {

    // IMPORTANTE: El nombre es 'seleccionarAtaque' para que coincida con el ViewModel
    public static Ataque seleccionarAtaque(Personaje ia, Personaje jugador) {
        List<Ataque> movimientos = ia.getMovimientos();

        // 1. Curación Crítica (< 25% vida)
        if (ia.getVidaActual() < ia.getVidaMaxima() * 0.25) {
            for (Ataque a : movimientos) {
                if (a.getTipo() == TipoAtaque.CURA && ia.getKiActual() >= a.getCostoKi()) {
                    return a;
                }
            }
        }

        // 2. Gestión de Ki (Si tiene poco)
        if (ia.getKiActual() < 20) {
            for (Ataque a : movimientos) {
                if (a.getNombre().toLowerCase().contains("cargar")) return a;
            }
        }

        // 3. Defensa (< 50 Vida)
        if (ia.getVidaActual() < 50) {
            for (Ataque a : movimientos) {
                if (a.getTipo() == TipoAtaque.DEFENSA) return a;
            }
        }

        // 4. Mejor Ataque Posible
        Ataque mejorAtaque = null;
        int maxPoder = -1;

        for (Ataque a : movimientos) {
            if ((a.getTipo() == TipoAtaque.KI || a.getTipo() == TipoAtaque.FISICO)
                    && ia.getKiActual() >= a.getCostoKi()) {
                if (a.getPoderBase() > maxPoder) {
                    maxPoder = a.getPoderBase();
                    mejorAtaque = a;
                }
            }
        }

        // Fallback
        if (mejorAtaque == null) {
            return movimientos.get(0);
        }

        return mejorAtaque;
    }
}
