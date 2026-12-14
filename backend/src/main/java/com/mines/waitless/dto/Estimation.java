package com.mines.waitless.dto;

// Temps d'attente en minutes. source : "IA" (service Python) ou "SIMPLE" (formule de repli)
public record Estimation(long minutes, String source) {
}
