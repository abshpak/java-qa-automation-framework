package io.github.abshpak.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvoiceDto {

    private String id;
    @JsonProperty("invoice_number")
    private String invoiceNumber;
    private BigDecimal subtotal;
    private BigDecimal total;
    private String status;
    @JsonProperty("invoicelines")
    private List<InvoiceLineDto> invoiceLines;
}
