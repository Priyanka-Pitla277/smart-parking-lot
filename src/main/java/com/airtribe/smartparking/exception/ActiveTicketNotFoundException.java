package com.airtribe.smartparking.exception;

public class ActiveTicketNotFoundException extends RuntimeException {

    public ActiveTicketNotFoundException(Long ticketId) {
        super("No active parking ticket found for id: " + ticketId);
    }
}