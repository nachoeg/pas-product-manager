package com.archpatterns.productmanager.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Builder
@Entity
@Table(name = "PRODUCT")
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @Column(name = "DATE")
    @CreationTimestamp
    @JsonIgnore
    private LocalDateTime date;

    @JsonProperty("nombre")
    @Column(name = "NAME")
    private String name;

    @JsonProperty("descripcion")
    @Column(name = "DESCRIPTION")
    private String description;

    @JsonProperty("categoria")
    @Column(name = "CATEGORY")
    private String category;

    @JsonProperty("cantidad")
    @Column(name = "STOCK")
    private Integer stock;

    @JsonProperty("precio")
    @Column(name = "UNITARYPRICE")
    private Double unitaryPrice;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", referencedColumnName = "ID", nullable = false)
    @JsonBackReference
    private User user;
}
