package io.github.abshpak.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvoiceLineDto {

    @JsonProperty("product_id")
    private String productId;
    @JsonProperty("unit_price")
    private BigDecimal unitPrice;
    private Integer quantity;
    @JsonProperty("discount_percentage")
    private BigDecimal discountPercentage;
    @JsonProperty("discounted_price")
    private BigDecimal discountedPrice;
}
