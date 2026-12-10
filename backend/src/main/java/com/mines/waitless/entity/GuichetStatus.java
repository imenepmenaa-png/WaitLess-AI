package com.mines.waitless.entity;

import com.fasterxml.jackson.annotation.JsonAlias;

public enum GuichetStatus {
    @JsonAlias("OUVERT") OPEN,
    @JsonAlias("FERME") CLOSED,
    @JsonAlias("PAUSE") PAUSED
}
