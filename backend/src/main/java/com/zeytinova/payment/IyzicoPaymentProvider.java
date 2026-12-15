package com.zeytinova.payment;

import com.iyzipay.Options;
import com.iyzipay.model.Address;
import com.iyzipay.model.BasketItem;
import com.iyzipay.model.BasketItemType;
import com.iyzipay.model.CheckoutForm;
import com.iyzipay.model.CheckoutFormInitialize;
import com.iyzipay.model.Currency;
import com.iyzipay.model.Locale;
import com.iyzipay.model.PaymentGroup;
import com.iyzipay.request.CreateCheckoutFormInitializeRequest;
import com.iyzipay.request.RetrieveCheckoutFormRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * iyzico Checkout Form entegrasyonu: iyzico'nun barındırdığı ödeme sayfası kullanılır, kart bilgisi bu uygulamaya hiç uğramaz.
 *
 * <p>DİKKAT: Bu sınıf iyzico sandbox hesabıyla henüz doğrulanmamıştır (hesap bilgileri yoktu). Canlıya almadan önce
 * sandbox anahtarlarıyla başarılı ve başarısız ödeme senaryoları elle denenmelidir.
 */
class IyzicoPaymentProvider implements PaymentProvider {

    private static final Logger log = LoggerFactory.getLogger(IyzicoPaymentProvider.class);
    private static final String SUCCESS = "success";

    private final Options options;
    private final String identityNumber;

    IyzicoPaymentProvider(PaymentProperties.Iyzico properties) {
        this.options = new Options();
        this.options.setApiKey(properties.apiKey());
        this.options.setSecretKey(properties.secretKey());
        this.options.setBaseUrl(properties.baseUrl());
        this.identityNumber = properties.identityNumber();
    }

    @Override
    public String name() {
        return "iyzico";
    }

    @Override
    public PaymentSession start(PaymentRequest request) {
        CreateCheckoutFormInitializeRequest iyzico = new CreateCheckoutFormInitializeRequest();
        iyzico.setLocale(Locale.TR.getValue());
        iyzico.setConversationId(request.orderId().toString());
        iyzico.setPrice(request.amount());
        iyzico.setPaidPrice(request.amount());
        iyzico.setCurrency(Currency.TRY.name());
        iyzico.setBasketId(request.orderId().toString());
        iyzico.setPaymentGroup(PaymentGroup.PRODUCT.name());
        iyzico.setCallbackUrl(request.callbackUrl());
        iyzico.setEnabledInstallments(List.of(1)); // taksit komisyonu olmasın: ödenen tutar sipariş tutarına eşit kalır
        iyzico.setBuyer(toBuyer(request.buyer()));
        Address address = toAddress(request.buyer());
        iyzico.setShippingAddress(address);
        iyzico.setBillingAddress(address);
        iyzico.setBasketItems(request.lines().stream().map(IyzicoPaymentProvider::toBasketItem).toList());

        CheckoutFormInitialize result;
        try {
            result = CheckoutFormInitialize.create(iyzico, options);
        } catch (RuntimeException e) {
            log.error("iyzico ödeme oturumu açılamadı (ağ/SDK hatası)", e);
            throw new PaymentUnavailableException("Ödeme şu an başlatılamıyor. Lütfen tekrar deneyin.");
        }
        if (!SUCCESS.equalsIgnoreCase(result.getStatus()) || result.getToken() == null || result.getPaymentPageUrl() == null) {
            log.error("iyzico ödeme oturumu reddedildi: {} ({})", result.getErrorMessage(), result.getErrorCode());
            throw new PaymentUnavailableException("Ödeme şu an başlatılamıyor. Lütfen tekrar deneyin.");
        }
        return new PaymentSession(result.getToken(), result.getPaymentPageUrl());
    }

    @Override
    public PaymentOutcome verify(String token) {
        RetrieveCheckoutFormRequest request = new RetrieveCheckoutFormRequest();
        request.setLocale(Locale.TR.getValue());
        request.setToken(token);

        CheckoutForm result;
        try {
            result = CheckoutForm.retrieve(request, options);
        } catch (RuntimeException e) {
            log.error("iyzico ödeme sonucu sorgulanamadı (ağ/SDK hatası)", e);
            throw new PaymentVerificationException("Ödeme sonucu şu an doğrulanamıyor.");
        }
        if (!SUCCESS.equalsIgnoreCase(result.getStatus())) {
            log.warn("iyzico sorgusu başarısız: {} ({})", result.getErrorMessage(), result.getErrorCode());
            throw new PaymentVerificationException("Ödeme sonucu şu an doğrulanamıyor.");
        }
        if ("SUCCESS".equalsIgnoreCase(result.getPaymentStatus())) {
            return PaymentOutcome.success(result.getPaidPrice());
        }
        if ("FAILURE".equalsIgnoreCase(result.getPaymentStatus())) {
            return PaymentOutcome.failed(result.getErrorMessage() == null ? "Ödeme reddedildi." : result.getErrorMessage());
        }
        return PaymentOutcome.pending();
    }

    /** İç içe {@code PaymentProvider.Buyer} adı iyzico'nun Buyer'ıyla çakıştığı için iyzico sınıfı tam adla yazılır. */
    private com.iyzipay.model.Buyer toBuyer(PaymentProvider.Buyer source) {
        String[] names = splitName(source.fullName());
        com.iyzipay.model.Buyer buyer = new com.iyzipay.model.Buyer();
        buyer.setId(source.id().toString());
        buyer.setName(names[0]);
        buyer.setSurname(names[1]);
        buyer.setEmail(source.email());
        buyer.setGsmNumber(source.phone());
        buyer.setIdentityNumber(identityNumber);
        buyer.setRegistrationAddress(source.address());
        buyer.setCity(source.city());
        buyer.setCountry("Turkey");
        buyer.setIp(source.ip());
        return buyer;
    }

    private static Address toAddress(PaymentProvider.Buyer source) {
        Address address = new Address();
        address.setContactName(source.fullName());
        address.setCity(source.city());
        address.setCountry("Turkey");
        address.setAddress(source.address());
        return address;
    }

    private static BasketItem toBasketItem(Line line) {
        BasketItem item = new BasketItem();
        item.setId(line.productId().toString());
        item.setName(line.name());
        item.setCategory1("Zeytinyağı");
        item.setItemType(BasketItemType.PHYSICAL.name());
        item.setPrice(line.lineTotal());
        return item;
    }

    /** iyzico ad ve soyad ayrı ister; son sözcük soyadı kabul edilir. */
    static String[] splitName(String fullName) {
        String trimmed = fullName == null ? "" : fullName.strip();
        int split = trimmed.lastIndexOf(' ');
        return split < 0 ? new String[] {trimmed.isEmpty() ? "-" : trimmed, "-"}
                : new String[] {trimmed.substring(0, split), trimmed.substring(split + 1)};
    }
}
