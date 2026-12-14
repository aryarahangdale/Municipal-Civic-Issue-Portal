package com.municipal.redressal.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "wards")
public class Ward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ward code is required")
    @Size(min = 2, max = 20, message = "Ward code must be 2 to 20 characters")
    @Column(name = "ward_code", nullable = false, unique = true)
    private String wardCode;

    @NotBlank(message = "Zone name is required")
    @Size(min = 3, max = 80, message = "Zone name must be 3 to 80 characters")
    @Column(name = "zone_name", nullable = false)
    private String zoneName;

    public Ward() {}

    public Ward(String wardCode, String zoneName) {
        this.wardCode = wardCode;
        this.zoneName = zoneName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getWardCode() { return wardCode; }
    public void setWardCode(String wardCode) { this.wardCode = wardCode; }
    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }
}