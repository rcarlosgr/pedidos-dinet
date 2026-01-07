package com.dinet.pedidos.application.dto;

import com.opencsv.bean.CsvBindByName;

public class OrderCsvRow {

    @CsvBindByName(column = "numeroPedido")
    private String orderNumber;

    @CsvBindByName(column = "clienteId")
    private String clientId;

    @CsvBindByName(column = "fechaEntrega")
    private String deliveryDate;

    @CsvBindByName(column = "estado")
    private String status;

    @CsvBindByName(column = "zonaEntrega")
    private String zone;

    @CsvBindByName(column = "requiereRefrigeracion")
    private String requiresRefrigeration;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getRequiresRefrigeration() {
        return requiresRefrigeration;
    }

    public void setRequiresRefrigeration(String requiresRefrigeration) {
        this.requiresRefrigeration = requiresRefrigeration;
    }
}

