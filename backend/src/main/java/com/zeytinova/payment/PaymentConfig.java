package com.zeytinova.payment;

import com.zeytinova.security.SecurityProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(PaymentProperties.class)
class PaymentConfig {

    @Bean
    PaymentProvider paymentProvider(PaymentProperties properties, SecurityProperties security) {
        return switch (properties.provider().toLowerCase(java.util.Locale.ROOT)) {
            case "none" -> new DisabledPaymentProvider();
            case "fake" -> {
                // Sahte sağlayıcı herkesin ödemeyi "başarılı" yapmasına izin verir: üretimde asla açılmamalı.
                if (security.cookieSecure()) {
                    throw new IllegalStateException(
                            "PAYMENT_PROVIDER=fake yalnızca yerel geliştirmede kullanılabilir (COOKIE_SECURE=true iken reddedilir).");
                }
                require(properties.frontendUrl(), "app.payment.frontend-url");
                yield new FakePaymentProvider(properties.frontendUrl().replaceAll("/+$", ""));
            }
            case "iyzico" -> {
                PaymentProperties.Iyzico iyzico = properties.iyzico();
                if (iyzico == null || !StringUtils.hasText(iyzico.apiKey()) || !StringUtils.hasText(iyzico.secretKey())) {
                    throw new IllegalStateException("PAYMENT_PROVIDER=iyzico için IYZICO_API_KEY ve IYZICO_SECRET_KEY zorunludur.");
                }
                require(properties.callbackUrl(), "app.payment.callback-url");
                require(properties.frontendUrl(), "app.payment.frontend-url");
                yield new IyzicoPaymentProvider(iyzico);
            }
            default -> throw new IllegalStateException("Bilinmeyen PAYMENT_PROVIDER: " + properties.provider());
        };
    }

    private static void require(String value, String name) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException(name + " tanımlı olmalıdır.");
        }
    }
}
