package com.zeytinova.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Siparişle birlikte saklanan teslimat adresi (kullanıcı profili değişse bile sipariş değişmez). */
@Embeddable
public class ShippingAddress {

    @Column(name = "ship_full_name", nullable = false)
    private String fullName;

    @Column(name = "ship_phone", nullable = false)
    private String phone;

    @Column(name = "ship_city", nullable = false)
    private String city;

    @Column(name = "ship_district", nullable = false)
    private String district;

    @Column(name = "ship_address_line", nullable = false)
    private String addressLine;

    @Column(name = "ship_postal_code")
    private String postalCode;

    protected ShippingAddress() {
        // JPA için
    }

    public ShippingAddress(String fullName, String phone, String city, String district, String addressLine,
                           String postalCode) {
        this.fullName = fullName.strip();
        this.phone = phone.strip();
        this.city = city.strip();
        this.district = district.strip();
        this.addressLine = addressLine.strip();
        this.postalCode = postalCode == null || postalCode.isBlank() ? null : postalCode.strip();
    }

    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
    public String getDistrict() { return district; }
    public String getAddressLine() { return addressLine; }
    public String getPostalCode() { return postalCode; }
}
