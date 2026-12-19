package com.surplusloop.agreement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "deliveries")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agreement_id", nullable = false, unique = true)
    private Long agreementId;

    @Column(name = "scheduled_date")
    private LocalDate scheduledDate;

    @Column(name = "carrier_name", length = 100)
    private String carrierName;

    @Column(name = "vehicle_plate", length = 15)
    private String vehiclePlate;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "delivered_quantity_ton", precision = 12, scale = 3)
    private BigDecimal deliveredQuantityTon;

    @Column(name = "proof_file_id")
    private Long proofFileId;

    @Column(name = "receiver_name", length = 100)
    private String receiverName;

    @Column(name = "notes", length = 500)
    private String notes;

    public static Delivery schedule(Long agreementId, LocalDate scheduledDate, String carrierName, String vehiclePlate) {
        Delivery delivery = new Delivery();
        delivery.agreementId = agreementId;
        delivery.scheduledDate = scheduledDate;
        delivery.carrierName = carrierName;
        delivery.vehiclePlate = vehiclePlate;
        return delivery;
    }

    public void updateSchedule(LocalDate scheduledDate, String carrierName, String vehiclePlate) {
        this.scheduledDate = scheduledDate;
        this.carrierName = carrierName;
        this.vehiclePlate = vehiclePlate;
    }

    public void recordDelivery(BigDecimal deliveredQuantityTon,
                               Long proofFileId,
                               String receiverName,
                               String notes,
                               Instant deliveredAt) {
        this.deliveredQuantityTon = deliveredQuantityTon;
        this.proofFileId = proofFileId;
        this.receiverName = receiverName;
        this.notes = notes;
        this.deliveredAt = deliveredAt;
    }
}
