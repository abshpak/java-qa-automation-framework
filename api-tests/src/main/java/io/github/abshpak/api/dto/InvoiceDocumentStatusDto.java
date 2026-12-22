package io.github.abshpak.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Status of the background job that generates an invoice PDF:
 * NOT_INITIATED, INITIATED, IN_PROGRESS or COMPLETED.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvoiceDocumentStatusDto {

    private String status;
}
