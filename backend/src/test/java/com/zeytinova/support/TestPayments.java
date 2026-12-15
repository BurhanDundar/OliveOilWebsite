package com.zeytinova.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Testlerde siparişi, uygulamanın gerçek ödeme akışından (sahte sağlayıcı) geçirerek "ödendi" yapar. */
@TestComponent
public class TestPayments {

    private final MockMvc mockMvc;

    @Autowired
    TestPayments(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    /** Ödemeyi başlatır ve test sayfasındaki gibi "başarılı" seçer. */
    public void pay(Cookie customer, String orderId) throws Exception {
        complete(customer, start(customer, orderId), true);
    }

    /** Ödeme başlatır; sağlayıcı oturum token'ını döner. */
    public String start(Cookie customer, String orderId) throws Exception {
        String body = mockMvc.perform(post("/api/v1/orders/{id}/payments", orderId).with(csrf()).cookie(customer))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String redirectUrl = JsonPath.read(body, "$.redirectUrl");
        return redirectUrl.substring(redirectUrl.indexOf("token=") + "token=".length());
    }

    public void complete(Cookie customer, String token, boolean success) throws Exception {
        mockMvc.perform(post("/api/v1/payments/fake/{token}/complete", token).with(csrf()).cookie(customer)
                .contentType(MediaType.APPLICATION_JSON).content("{\"success\":" + success + "}"))
                .andExpect(status().isOk());
    }
}
