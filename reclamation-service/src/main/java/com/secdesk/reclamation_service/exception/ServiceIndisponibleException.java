package com.secdesk.reclamation_service.exception;

public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String service) {
        super("Service temporairement indisponible : " + service);
    }
}