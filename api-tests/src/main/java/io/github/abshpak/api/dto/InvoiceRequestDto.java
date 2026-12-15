package io.github.abshpak.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request to turn a cart into an invoice.
 * <p>
 * Null fields are left out of the JSON: Toolshop accepts an optional field either as
 * a string or not at all, and rejects an explicit {@code null}.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InvoiceRequestDto {

    @JsonProperty("cart_id")
    private String cartId;
    @JsonProperty("payment_method")
    private String paymentMethod;
    @JsonProperty("payment_details")
    private Map<String, Object> paymentDetails;
    @JsonProperty("billing_street")
    private String billingStreet;
    @JsonProperty("billing_city")
    private String billingCity;
    @JsonProperty("billing_state")
    private String billingState;
    @JsonProperty("billing_country")
    private String billingCountry;
    @JsonProperty("billing_postal_code")
    private String billingPostalCode;
}
