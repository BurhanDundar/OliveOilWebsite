package com.zeytinova.payment;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * `app.payment.*`. provider: {@code none} (varsayılan, ödeme kapalı), {@code fake} (yalnızca yerel geliştirme/test)
 * ya da {@code iyzico}.
 */
@ConfigurationProperties("app.payment")
public record PaymentProperties(
        @DefaultValue("none") String provider,
        /** Sağlayıcının müşterinin tarayıcısını POST ile geri gönderdiği adres (backend /api/v1/payments/callback). */
        String callbackUrl,
        /** Ödeme sonrası müşterinin döneceği frontend taban adresi. */
        String frontendUrl,
        Iyzico iyzico) {

    public record Iyzico(
            String apiKey,
            String secretKey,
            @DefaultValue("https://sandbox-api.iyzipay.com") String baseUrl,
            /** iyzico alıcı için TC kimlik no ister; toplanmıyorsa kendi belirlediğiniz sabit değer gönderilir. */
            @DefaultValue("11111111111") String identityNumber) {
    }
}
