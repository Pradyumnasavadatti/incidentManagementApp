package com.incident.management.enums;

public enum Status {
    OPEN, CLOSED, RESOLVED;

    public boolean canMoveTo(Status status){
        return switch (this){
            case OPEN -> status == CLOSED || status == RESOLVED;
            case CLOSED, RESOLVED -> status == OPEN;
        };
    }
}
