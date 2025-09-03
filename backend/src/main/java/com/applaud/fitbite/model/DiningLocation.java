package com.applaud.fitbite.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.List;

/**
 * Entity representing dining locations.
 *
 * @entity Maps to the {@code dining_locations} table in the database.
 */
@Entity
@Table(name = "dining_location")
public class DiningLocation {

    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer locationId;

    @Column(nullable = false, length = 255)
    private String locationName;

    @Column(length = 500)
    private String locationUrl;

    @Column(length = 500)
    private String locationImageUrl;

    @Column(length = 255)
    private String streetAddress;

    @Column(length = 255)
    private String fullAddress;

    @Column(length = 255)
    private String operationHours;

    @OneToMany(mappedBy = "diningLocation", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<MenuItem> menuItems;

    // Getters and Setters
    public Integer getLocationId() { return locationId; }
    public void setLocationId(Integer locationId) { this.locationId = locationId; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getLocationUrl() { return locationUrl; }
    public void setLocationUrl(String locationUrl) { this.locationUrl = locationUrl; }

    public String getLocationImageUrl() { return locationImageUrl; }
    public void setLocationImageUrl(String locationImageUrl) { this.locationImageUrl = locationImageUrl; }

    public String getStreetAddress() { return streetAddress; }
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }

    public String getFullAddress() { return fullAddress; }
    public void setFullAddress(String fullAddress) { this.fullAddress = fullAddress; }

    public String getOperationHours() { return operationHours; }
    public void setOperationHours(String operationHours) { this.operationHours = operationHours; }

    public List<MenuItem> getMenuItems() { return menuItems; }
    public void setMenuItems(List<MenuItem> menuItems) { this.menuItems = menuItems; }
}
