package com.danilodev.ecommerce.backend;

import com.danilodev.ecommerce.backend.infraestructure.adapter.ICategoryCrudRepository;
import com.danilodev.ecommerce.backend.infraestructure.service.PaypalService;
import com.danilodev.ecommerce.backend.domain.model.UserType;
import com.danilodev.ecommerce.backend.infraestructure.adapter.IUserCrudRepository;
import com.danilodev.ecommerce.backend.infraestructure.entity.UserEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ApiSecurityTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired IUserCrudRepository users;
    @Autowired ICategoryCrudRepository categories;
    @MockBean PaypalService paypal;

    record Session(int id, String token) {
    }

    private Session register(boolean admin) throws Exception {
        String email = UUID.randomUUID() + "@test.com";
        mvc.perform(post("/api/v1/security/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"secreto1","userType":"ADMIN","id":1}""".formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userType").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        if (admin) {
            UserEntity user = users.findByEmail(email).orElseThrow();
            user.setUserType(UserType.ADMIN);
            users.save(user);
        }
        String body = mvc.perform(post("/api/v1/security/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"secreto1"}""".formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(body);
        return new Session(node.get("id").asInt(), node.get("token").asText());
    }

    private int createProduct(Session admin) throws Exception {
        String category = mvc.perform(post("/api/v1/admin/categories").header("Authorization", admin.token())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Cat\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String product = mvc.perform(multipart("/api/v1/admin/products")
                        .file(new MockMultipartFile("image", "../../x.html", "image/png", new byte[]{1, 2}))
                        .param("name", "P").param("code", "C").param("description", "D")
                        .param("price", "10.50")
                        .param("categoryId", json.readTree(category).get("id").asText())
                        .header("Authorization", admin.token()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String url = json.readTree(product).get("urlImage").asText();
        assertTrue(url.matches("http://localhost:8085/image/[0-9a-f-]{36}\\.png"), url);
        mvc.perform(get(url.substring("http://localhost:8085".length()))).andExpect(status().isOk());
        return json.readTree(product).get("id").asInt();
    }

    private int createOrder(Session user, int productId) throws Exception {
        String body = mvc.perform(post("/api/v1/orders").header("Authorization", user.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":999999,"orderState":"CONFIRMED",
                                 "orderProducts":[{"productId":%d,"quantity":2,"price":0.01}]}""".formatted(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(user.id()))
                .andExpect(jsonPath("$.orderState").value("PENDING"))
                .andExpect(jsonPath("$.totalOrderPrice").value(21.0))
                .andExpect(jsonPath("$.paypalPaymentId").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asInt();
    }

    @Test
    void usuariosNoAccedenADatosAjenos() throws Exception {
        Session admin = register(true);
        Session owner = register(false);
        Session other = register(false);
        int order = createOrder(owner, createProduct(admin));

        mvc.perform(get("/api/v1/orders/" + order).header("Authorization", other.token()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/orders/by-user/" + owner.id()).header("Authorization", other.token()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users/" + owner.id()).header("Authorization", other.token()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/orders").header("Authorization", other.token()))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/v1/users/" + owner.id()).header("Authorization", owner.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/api/v1/users").header("Authorization", owner.token())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/products").header("Authorization", owner.token()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeCancelarUnPedido() throws Exception {
        Session admin = register(true);
        Session user = register(false);
        int order = createOrder(user, createProduct(admin));

        mvc.perform(multipart("/api/v1/orders/update/state/order")
                        .param("id", "" + order).param("state", "CANCELLED")
                        .header("Authorization", user.token()))
                .andExpect(status().isForbidden());
        mvc.perform(multipart("/api/v1/orders/update/state/order")
                        .param("id", "" + order).param("state", "CANCELLED")
                        .header("Authorization", admin.token()))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/orders/" + order).header("Authorization", user.token()))
                .andExpect(jsonPath("$.orderState").value("CANCELLED"));
    }

    @Test
    void elPagoConfirmaElPedido() throws Exception {
        Session admin = register(true);
        Session user = register(false);
        int order = createOrder(user, createProduct(admin));

        Payment created = new Payment();
        created.setId("PAY-" + order);
        created.setLinks(List.of(new Links("https://paypal.test/aprobar", "approval_url")));
        when(paypal.createPayment(any(), any(), any(), any(), any())).thenReturn(created);
        Payment executed = new Payment();
        executed.setState("approved");
        when(paypal.executePayment("PAY-" + order, "PAYER")).thenReturn(executed);

        mvc.perform(post("/api/v1/payment").header("Authorization", user.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":%d,\"amount\":\"0.01\"}".formatted(order)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://paypal.test/aprobar"));
        verify(paypal).createPayment(argThat(t -> t.compareTo(new BigDecimal("21")) == 0),
                eq("USD"), any(), any(), any());

        mvc.perform(get("/api/v1/payment/success").param("paymentId", "PAY-" + order).param("PayerID", "PAYER"))
                .andExpect(redirectedUrl("http://localhost:4200/payment/success?orderId=" + order));
        mvc.perform(get("/api/v1/orders/" + order).header("Authorization", user.token()))
                .andExpect(jsonPath("$.orderState").value("CONFIRMED"));
        mvc.perform(get("/api/v1/payment/cancel"))
                .andExpect(redirectedUrl("http://localhost:4200/payment/cancel"));
    }

    @Test
    void contabilidadSumaVentasConfirmadasYGastos() throws Exception {
        Session admin = register(true);
        Session user = register(false);
        int product = createProduct(admin);
        int sold = createOrder(user, product);
        createOrder(user, product); // queda pendiente: no es venta
        String url = "/api/v1/admin/accounting/report?from=2000-01-01&to=2100-01-01";
        JsonNode before = report(admin, url);

        mvc.perform(multipart("/api/v1/orders/update/state/order")
                        .param("id", "" + sold).param("state", "CONFIRMED").header("Authorization", admin.token()))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/admin/accounting/entries").header("Authorization", admin.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"2026-01-15\",\"type\":\"EXPENSE\",\"concept\":\"Envio\",\"amount\":5}"))
                .andExpect(status().isCreated());

        JsonNode after = report(admin, url);
        assertAmount("21", after, before, "salesTotal");
        assertAmount("5", after, before, "expenses");
        assertAmount("16", after, before, "balance");
        mvc.perform(get(url).header("Authorization", user.token())).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/admin/accounting/entries").header("Authorization", admin.token())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":-1}"))
                .andExpect(status().isBadRequest());
    }

    private JsonNode report(Session admin, String url) throws Exception {
        return json.readTree(mvc.perform(get(url).header("Authorization", admin.token()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private void assertAmount(String expected, JsonNode after, JsonNode before, String field) {
        BigDecimal difference = after.get(field).decimalValue().subtract(before.get(field).decimalValue());
        assertEquals(0, new BigDecimal(expected).compareTo(difference), field + ": " + difference);
    }

    @Test
    void lasExistenciasSeDescuentanYSeDevuelven() throws Exception {
        Session admin = register(true);
        Session user = register(false);
        int product = createProduct(admin);
        int category = json.readTree(mvc.perform(get("/api/v1/home/" + product))
                .andReturn().getResponse().getContentAsString()).get("categoryId").asInt();
        mvc.perform(multipart("/api/v1/admin/products")
                        .param("id", "" + product).param("name", "P").param("code", "C").param("description", "D")
                        .param("price", "10.50").param("cost", "4").param("stock", "3")
                        .param("categoryId", "" + category).header("Authorization", admin.token()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cost").value(4));
        mvc.perform(get("/api/v1/home/" + product))
                .andExpect(jsonPath("$.stock").value(3))
                .andExpect(jsonPath("$.cost").doesNotExist());

        int first = createOrder(user, product);
        int second = createOrder(user, product);
        mvc.perform(get("/api/v1/orders/" + first).header("Authorization", user.token()))
                .andExpect(jsonPath("$.orderProducts[0].unitCost").doesNotExist());
        String url = "/api/v1/admin/accounting/report?from=2000-01-01&to=2100-01-01";
        JsonNode before = report(admin, url);

        Payment created = new Payment();
        created.setId("PAY-" + second);
        created.setLinks(List.of(new Links("https://paypal.test/aprobar", "approval_url")));
        when(paypal.createPayment(any(), any(), any(), any(), any())).thenReturn(created);
        mvc.perform(post("/api/v1/payment").header("Authorization", user.token())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"orderId\":%d}".formatted(second)))
                .andExpect(status().isOk());

        changeState(admin, first, "CONFIRMED").andExpect(status().isOk());
        changeState(admin, first, "CONFIRMED").andExpect(status().isOk()); // repetir no descuenta dos veces
        assertStock(product, 1);
        assertAmount("8", report(admin, url), before, "costOfGoods");

        // Sin existencias no se confirma, no se cobra y no se admiten pedidos
        changeState(admin, second, "CONFIRMED").andExpect(status().isConflict());
        mvc.perform(get("/api/v1/payment/success").param("paymentId", "PAY-" + second).param("PayerID", "X"))
                .andExpect(redirectedUrl("http://localhost:4200/payment/error"));
        verify(paypal, never()).executePayment(eq("PAY-" + second), any());
        mvc.perform(post("/api/v1/orders").header("Authorization", user.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderProducts\":[{\"productId\":%d,\"quantity\":2}]}".formatted(product)))
                .andExpect(status().isConflict());

        changeState(admin, first, "CANCELLED").andExpect(status().isOk());
        assertStock(product, 3);

        // Un cobro rechazado devuelve las unidades y el pedido sigue pendiente
        Payment failed = new Payment();
        failed.setState("failed");
        when(paypal.executePayment("PAY-" + second, "X")).thenReturn(failed);
        mvc.perform(get("/api/v1/payment/success").param("paymentId", "PAY-" + second).param("PayerID", "X"))
                .andExpect(redirectedUrl("http://localhost:4200/payment/error"));
        assertStock(product, 3);
        mvc.perform(get("/api/v1/orders/" + second).header("Authorization", user.token()))
                .andExpect(jsonPath("$.orderState").value("PENDING"));
    }

    private ResultActions changeState(Session admin, int order, String state) throws Exception {
        return mvc.perform(multipart("/api/v1/orders/update/state/order")
                .param("id", "" + order).param("state", state).header("Authorization", admin.token()));
    }

    private void assertStock(int product, int stock) throws Exception {
        mvc.perform(get("/api/v1/home/" + product)).andExpect(jsonPath("$.stock").value(stock));
    }

    @Test
    void erroresConCodigoCorrecto() throws Exception {
        mvc.perform(get("/api/v1/home/categories")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/home/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/home").header("Authorization", "Bearer basura")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/security/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nadie@test.com\",\"password\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        assertEquals(0, categories.findById(999999).stream().count());
    }
}
