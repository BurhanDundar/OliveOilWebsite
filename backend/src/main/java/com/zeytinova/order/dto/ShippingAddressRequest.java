package com.zeytinova.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ShippingAddressRequest(
        @NotBlank(message = "Ad soyad zorunludur.")
        @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir.") String fullName,

        @NotBlank(message = "Telefon zorunludur.")
        @Pattern(regexp = "^\\+?[0-9 ]{10,17}$", message = "Geçerli bir telefon numarası girin.") String phone,

        @NotBlank(message = "Şehir zorunludur.")
        @Size(max = 60, message = "Şehir en fazla 60 karakter olabilir.") String city,

        @NotBlank(message = "İlçe zorunludur.")
        @Size(max = 60, message = "İlçe en fazla 60 karakter olabilir.") String district,

        @NotBlank(message = "Adres zorunludur.")
        @Size(min = 10, max = 300, message = "Adres 10-300 karakter arasında olmalıdır.") String addressLine,

        @Pattern(regexp = "^$|^[0-9]{5}$", message = "Posta kodu 5 haneli olmalıdır.") String postalCode) {
}
