package com.example.contrato;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ContractRequest {

    @NotBlank(message = "El nombre del inquilino es obligatorio")
    private String tenantName;

    private String tenantDni;

    @NotBlank(message = "El nombre del arrendador es obligatorio")
    private String landlordName;

    private String landlordDni;

    @NotBlank(message = "La dirección de la propiedad es obligatoria")
    private String propertyAddress;

    @NotBlank(message = "El monto de alquiler es obligatorio")
    @Positive(message = "El monto de alquiler debe ser positivo")
    private String rentAmount;

    private String depositAmount;

    private String paymentFrequency = "Mensual";

    @NotBlank(message = "La fecha de inicio es obligatoria")
    private String startDate;

    @NotBlank(message = "La fecha de fin es obligatoria")
    private String endDate;

    private String specialClauses;

    // Getters and setters
    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public String getTenantDni() { return tenantDni; }
    public void setTenantDni(String tenantDni) { this.tenantDni = tenantDni; }

    public String getLandlordName() { return landlordName; }
    public void setLandlordName(String landlordName) { this.landlordName = landlordName; }

    public String getLandlordDni() { return landlordDni; }
    public void setLandlordDni(String landlordDni) { this.landlordDni = landlordDni; }

    public String getPropertyAddress() { return propertyAddress; }
    public void setPropertyAddress(String propertyAddress) { this.propertyAddress = propertyAddress; }

    public String getRentAmount() { return rentAmount; }
    public void setRentAmount(String rentAmount) { this.rentAmount = rentAmount; }

    public String getDepositAmount() { return depositAmount; }
    public void setDepositAmount(String depositAmount) { this.depositAmount = depositAmount; }

    public String getPaymentFrequency() { return paymentFrequency; }
    public void setPaymentFrequency(String paymentFrequency) { this.paymentFrequency = paymentFrequency; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getSpecialClauses() { return specialClauses; }
    public void setSpecialClauses(String specialClauses) { this.specialClauses = specialClauses; }
}
