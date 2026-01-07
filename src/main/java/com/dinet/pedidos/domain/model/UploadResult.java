package com.dinet.pedidos.domain.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UploadResult {

    private int totalProcessed;
    private int saved;
    private int withErrors;
    private List<ValidationError> errors;
    private Map<ErrorType, Long> errorsByType;
    private boolean alreadyProcessed;

    public UploadResult() {
        this.errors = new ArrayList<>();
        this.errorsByType = new HashMap<>();
    }

    public void addError(ValidationError error) {
        this.errors.add(error);
        this.errorsByType.merge(error.getErrorType(), 1L, Long::sum);
        this.withErrors++;
    }

    public void incrementSaved() {
        this.saved++;
    }

    public void incrementTotalProcessed() {
        this.totalProcessed++;
    }

    public int getTotalProcessed() {
        return totalProcessed;
    }

    public void setTotalProcessed(int totalProcessed) {
        this.totalProcessed = totalProcessed;
    }

    public int getSaved() {
        return saved;
    }

    public void setSaved(int saved) {
        this.saved = saved;
    }

    public int getWithErrors() {
        return withErrors;
    }

    public void setWithErrors(int withErrors) {
        this.withErrors = withErrors;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

    public void setErrors(List<ValidationError> errors) {
        this.errors = errors;
    }

    public Map<ErrorType, Long> getErrorsByType() {
        return errorsByType;
    }

    public void setErrorsByType(Map<ErrorType, Long> errorsByType) {
        this.errorsByType = errorsByType;
    }

    public boolean isAlreadyProcessed() {
        return alreadyProcessed;
    }

    public void setAlreadyProcessed(boolean alreadyProcessed) {
        this.alreadyProcessed = alreadyProcessed;
    }
}

