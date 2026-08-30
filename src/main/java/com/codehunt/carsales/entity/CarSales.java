package com.codehunt.carsales.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "car_sales")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarSales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="car_number" , unique = true)
    private String carNumber;

    private String brand;
    private String model;
    private String color;
    private Integer year;

    @Column(name = "date_of_purchase")
    private LocalDate dateOfPurchase;

    @Column(name = "time_of_purchase")
    private LocalTime timeOfPurchase;
    private BigDecimal price;
    private Double mileage;
    private Integer engine;
    private String fuelType;

    @Column(name = "payment_mode")
    private String paymentMode;
    private String state;
    private String city;
    private String customerName;

    @Column(name = "contact_number")
    private String contactNumber;
    private String email;

    @Column(name = "warranty_period")
    private int warrantyPeriod;
}
