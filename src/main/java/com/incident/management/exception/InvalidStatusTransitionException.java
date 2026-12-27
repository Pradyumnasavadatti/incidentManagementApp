package com.incident.management.exception;

import com.incident.management.enums.Status;

public class InvalidStatusTransitionException extends RuntimeException{
    final Status currentStatus;
    final Status newStatus;
    public InvalidStatusTransitionException(Status currentStatus, Status newStatus){
        super("Illegal move, you can't transit from "+currentStatus+" to "+newStatus);
        this.currentStatus = currentStatus;
        this.newStatus = newStatus;
    }

}
