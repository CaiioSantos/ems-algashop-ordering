package com.algaworks.algashop.ordering.infrastructure.adapters.in.web.shoppingcarts;

import com.algaworks.algashop.ordering.core.application.security.SecurityChecks;
import com.algaworks.algashop.ordering.core.domain.model.product.ProductNotFoundException;
import com.algaworks.algashop.ordering.core.ports.in.shoppingcart.ForManagingShoppingCarts;
import com.algaworks.algashop.ordering.core.ports.in.shoppingcart.ForQueryingShoppingCarts;
import com.algaworks.algashop.ordering.core.ports.in.shoppingcart.ShoppingCartItemInput;
import com.algaworks.algashop.ordering.core.ports.in.shoppingcart.ShoppingCartOutput;
import com.algaworks.algashop.ordering.infrastructure.config.exceptionhandler.UnprocessableEntityException;
import com.algaworks.algashop.ordering.infrastructure.config.security.SecurityAnnotations;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers/me/shopping-cart")
@RequiredArgsConstructor
public class MyShoppingCartController {

    private final ForManagingShoppingCarts forManagingShoppingCarts;
    private final ForQueryingShoppingCarts shoppingCartQueryService;
    private final SecurityChecks securityChecks;

    @SecurityAnnotations.CanWriteMyShoppingCart
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ShoppingCartOutput> create() {
        forManagingShoppingCarts.create(securityChecks.getAuthenticatedUserId());
        return ResponseEntity.created(URI.create("/api/v1/customers/me/shopping-cart"))
                .body(findAuthenticatedCustomerShoppingCart());
    }
    @GetMapping
    @SecurityAnnotations.CanReadMyShoppingCart
    public  ShoppingCartOutput findById(){
        return shoppingCartQueryService.findByCustomerId(securityChecks.getAuthenticatedUserId());
    }

    @GetMapping("/items")
    @SecurityAnnotations.CanReadMyShoppingCart
    public ShoppingCartItemListModel getItems() {
        var items = shoppingCartQueryService.findByCustomerId(securityChecks.getAuthenticatedUserId()).getItems();
        return new ShoppingCartItemListModel(items);
    }

    @DeleteMapping("/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityAnnotations.CanWriteMyShoppingCart
    public void empty() {
        ShoppingCartOutput shoppingCartOutput = shoppingCartQueryService.findByCustomerId(securityChecks.getAuthenticatedUserId());
        forManagingShoppingCarts.empty(shoppingCartOutput.getId());
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityAnnotations.CanWriteMyShoppingCart
    public void addItem(@RequestBody @Valid ShoppingCartItemInput input) {
        input.setShoppingCartId(findAuthenticatedCustomerShoppingCart().getId());
        try {
            forManagingShoppingCarts.addItem(input);
        }catch (ProductNotFoundException e) {
            throw new UnprocessableEntityException(e.getMessage(), e);
        }
    }

    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityAnnotations.CanWriteMyShoppingCart
    public void removeItem(@PathVariable UUID itemId) {
        UUID shoppingCartId = findAuthenticatedCustomerShoppingCart().getId();
        forManagingShoppingCarts.removeItem(shoppingCartId, itemId);
    }

    private ShoppingCartOutput findAuthenticatedCustomerShoppingCart() {
        return shoppingCartQueryService.findByCustomerId(securityChecks.getAuthenticatedUserId());
    }
}
