package com.municipal.redressal.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "wards")
public class Ward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ward_code", nullable = false, unique = true)
    private String wardCode;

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