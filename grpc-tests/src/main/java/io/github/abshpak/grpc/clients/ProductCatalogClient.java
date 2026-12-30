package io.github.abshpak.grpc.clients;

import io.github.abshpak.grpc.contract.Empty;
import io.github.abshpak.grpc.contract.GetProductRequest;
import io.github.abshpak.grpc.contract.Product;
import io.github.abshpak.grpc.contract.ProductCatalogServiceGrpc;
import io.github.abshpak.grpc.contract.ProductCatalogServiceGrpc.ProductCatalogServiceBlockingStub;
import io.github.abshpak.grpc.contract.SearchProductsRequest;
import io.grpc.Channel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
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
        return requestProduct(productId);
    }

    /**
     * Requests a product without expecting success, for negative checks.
     */
    @Step("[grpc] Запросить товар {productId} и получить статус ответа")
    public Status.Code getProductStatusCode(String productId) {
        try {
            requestProduct(productId);
            return Status.Code.OK;
        } catch (StatusRuntimeException error) {
            return error.getStatus().getCode();
        }
    }

    @Step("[grpc] Получить список товаров")
    public List<Product> listProducts() {
        return stubWithDeadline()
                .listProducts(Empty.getDefaultInstance())
                .getProductsList();
    }

    @Step("[grpc] Найти товары по запросу \"{query}\"")
    public List<Product> searchProducts(String query) {
        var request = SearchProductsRequest.newBuilder()
                .setQuery(query)
                .build();
        return stubWithDeadline()
                .searchProducts(request)
                .getResultsList();
    }

    private Product requestProduct(String productId) {
        var request = GetProductRequest.newBuilder()
                .setId(productId)
                .build();
        return stubWithDeadline().getProduct(request);
    }

    // A deadline is a moment in time, not a duration, so every call needs a new one
    private ProductCatalogServiceBlockingStub stubWithDeadline() {
        return stub.withDeadlineAfter(CALL_TIMEOUT);
    }
}
