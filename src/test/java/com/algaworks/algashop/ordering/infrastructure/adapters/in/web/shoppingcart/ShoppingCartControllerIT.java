package com.algaworks.algashop.ordering.infrastructure.adapters.in.web.shoppingcart;

import com.algaworks.algashop.ordering.infrastructure.adapters.in.web.AbstractPresentationIT;
import com.algaworks.algashop.ordering.infrastructure.adapters.out.persistence.customer.CustomerPersistenceEntityRepository;
import com.algaworks.algashop.ordering.infrastructure.adapters.out.persistence.shoppingcart.ShoppingCartPersistenceEntityRepository;
import com.algaworks.algashop.ordering.utils.AlgaShopResourceUtils;
import org.assertj.core.api.Assertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.UUID;

import static com.algaworks.algashop.ordering.utils.MockJwtFactory.JANE_CUSTOMER_TOKEN_VALUE;

public class ShoppingCartControllerIT extends AbstractPresentationIT {

    @LocalServerPort
    private int port;

    @Autowired
    private ShoppingCartPersistenceEntityRepository shoppingCartPersistenceEntityRepository;

    @Autowired
    private CustomerPersistenceEntityRepository customerRepository;

    private static final UUID validCustomerId = UUID.fromString("6e148bd5-47f6-4022-b9da-07cfaa294f7a");
    private static final UUID janeCustomerId = UUID.fromString("3a4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d");
    private static final UUID validShoppingCartId = UUID.fromString("4f31582a-66e6-4601-a9d3-ff608c2d4461");

    @BeforeEach
    public void setup() {
        super.beforeEach();
    }
    @BeforeAll
    public static void setupAll() {
        AbstractPresentationIT.initWireMock();
    }

    @AfterAll
    public static void afterAll() {
        AbstractPresentationIT.stopMock();
    }


    @Test
    public void shouldCreateShoppingCart() {
        UUID createdShoppingCartId = givenAuthenticated(JANE_CUSTOMER_TOKEN_VALUE)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .post("/api/v1/customers/me/shopping-cart")
                .then()
                .assertThat()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .statusCode(HttpStatus.CREATED.value())
                .header("Location", Matchers.equalTo("/api/v1/customers/me/shopping-cart"))
                .body("customerId", Matchers.equalTo(janeCustomerId.toString()))
                .body("id", Matchers.not(Matchers.emptyString()))
                .extract()
                .jsonPath()
                .getUUID("id");

        boolean shoppingCartExists =
                shoppingCartPersistenceEntityRepository.existsById(createdShoppingCartId);

        Assertions.assertThat(shoppingCartExists).isTrue();
        Assertions.assertThat(shoppingCartPersistenceEntityRepository.findById(createdShoppingCartId).orElseThrow().getCustomerId())
                .isEqualTo(janeCustomerId);

    }

    @Test
    public void shouldAddProductToShoppingCart() {
        String json = AlgaShopResourceUtils.readContent("json/add-product-shopping-cart.json");

        givenAuthenticated()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(json)
                .when()
                .post("/api/v1/customers/me/shopping-cart/items")
                .then()
                .assertThat()
                .statusCode(HttpStatus.NO_CONTENT.value());

        var shoppingCartPersistenceEntity = shoppingCartPersistenceEntityRepository.findById(validShoppingCartId).orElseThrow();
        Assertions.assertThat(shoppingCartPersistenceEntity.getTotalItems()).isEqualTo(4);
    }
}