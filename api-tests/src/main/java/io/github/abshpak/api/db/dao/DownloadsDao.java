package io.github.abshpak.api.db.dao;

import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;

/**
 * Documents that Toolshop generates in the background, such as invoice PDFs.
 */
@RequiredArgsConstructor
public class DownloadsDao {

    private static final String FIND_INVOICE_STATUS_SQL =
            "SELECT status FROM downloads WHERE type = 'INVOICE' AND name = ?";

    private final JdbcTemplate jdbcTemplate;

    /**
     * Status of the invoice document job: INITIATED, IN_PROGRESS or COMPLETED.
     *
     * @return the status, or an empty {@link Optional} if the job has not been created yet
     */
    @Step("[db] Получить статус документа счета {invoiceNumber}")
    public Optional<String> findInvoiceStatus(String invoiceNumber) {
        var rows = jdbcTemplate.queryForList(FIND_INVOICE_STATUS_SQL, String.class, invoiceNumber);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }
}
