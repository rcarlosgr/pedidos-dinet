package com.dinet.pedidos.domain.model;

public class ValidationError {

    private int lineNumber;
    private ErrorType errorType;
    private String message;

    public ValidationError() {
    }

    public ValidationError(int lineNumber, ErrorType errorType, String message) {
        this.lineNumber = lineNumber;
        this.errorType = errorType;
        this.message = message;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    public void setErrorType(ErrorType errorType) {
        this.errorType = errorType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

