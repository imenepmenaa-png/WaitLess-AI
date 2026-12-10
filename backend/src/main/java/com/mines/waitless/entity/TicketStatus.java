package com.mines.waitless.entity;

// ON_HOLD : mise en pause par l'agent (endpoints hold/resume)
public enum TicketStatus {
    WAITING, CALLED, IN_PROGRESS, ON_HOLD, TRANSFERRED, COMPLETED, CANCELLED, MISSED
}
