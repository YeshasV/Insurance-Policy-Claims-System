
package com.insurance.management.exception;

public class ClaimNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClaimNotFoundException(String message) {
        super(message);
    }
}
