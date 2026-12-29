package io.github.abshpak.grpc.clients;

import io.github.abshpak.grpc.contract.Empty;
import io.github.abshpak.grpc.contract.GetProductRequest;
import io.github.abshpak.grpc.contract.Product;
import io.github.abshpak.grpc.contract.ProductCatalogServiceGrpc;
import io.github.abshpak.grpc.contract.ProductCatalogServiceGrpc.ProductCatalogServiceBlockingStub;
import io.grpc.Channel;
import io.qameta.allure.Step;

import java.time.Duration;
import java.util.List;

/**
 * Client of the product catalog service.
 */
public class ProductCatalogClient {

    private static final Duration CALL_TIMEOUT = Duration.ofSeconds(10);

    private final ProductCatalogServiceBlockingStub stub;

    public ProductCatalogClient(Channel channel) {
        this.stub = ProductCatalogServiceGrpc.newBlockingStub(channel);
    }

    @Step("[grpc] Получить товар {productId}")
    public Product getProduct(String productId) {
        var request = GetProductRequest.newBuilder()
                .setId(productId)
                .build();
        return stubWithDeadline().getProduct(request);
    }

    @Step("[grpc] Получить список товаров")
    public List<Product> listProducts() {
        return stubWithDeadline()
                .listProducts(Empty.getDefaultInstance())
                .getProductsList();
    }

    // A deadline is a moment in time, not a duration, so every call needs a new one
    private ProductCatalogServiceBlockingStub stubWithDeadline() {
        return stub.withDeadlineAfter(CALL_TIMEOUT);
    }
}
