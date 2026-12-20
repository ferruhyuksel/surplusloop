package com.surplusloop.dashboard;

import static org.assertj.core.api.Assertions.assertThat;

import com.surplusloop.dashboard.domain.report.CsvTransactionExporter;
import com.surplusloop.dashboard.domain.report.TransactionRow;
import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** TC-DSH-13..16 — CSV üretimi (birim). */
class CsvTransactionExporterTest {

    private static TransactionRow row(String seller, String title, String total, String commission) {
        return new TransactionRow(1L, OffsetDateTime.parse("2026-12-01T10:30:00+03:00"), seller, "Alıcı",
                title, new BigDecimal("2.5"), new BigDecimal("21000"), new BigDecimal(total),
                commission == null ? null : new BigDecimal(commission), "FINAL", "COMPLETED");
    }

    private static String export(List<TransactionRow> rows) throws IOException {
        StringWriter w = new StringWriter();
        new CsvTransactionExporter(rows).export(w);
        return w.toString();
    }

    @Test
    void startsWithBomAndHeader() throws IOException {
        String csv = export(List.of());
        assertThat(csv.charAt(0)).isEqualTo('\uFEFF');
        assertThat(csv).contains("Komisyon Durumu");
        assertThat(csv).contains("TOPLAM;;;;;;;0,00;0,00");   // boş rapor da geçerli
    }

    @Test
    void writesTurkishCharsAndLocaleNumbers() throws IOException {
        String csv = export(List.of(row("Şahin Çelik Ğ", "Ø16 B500C", "52500.00", "1575.00")));
        assertThat(csv).contains("Şahin Çelik Ğ").contains("2,500").contains("52500,00").contains("1575,00");
        assertThat(csv).contains("2026-12-01 10:30");
    }

    @Test
    void quotesCellsWithSeparatorsAndQuotes() throws IOException {
        String csv = export(List.of(row("A;B", "6\" \"özel\"", "1.00", null)));
        assertThat(csv).contains("\"A;B\"").contains("\"6\"\" \"\"özel\"\"\"");
    }

    @Test
    void neutralizesFormulaInjection() throws IOException {
        String csv = export(List.of(row("=HYPERLINK(\"http://x\")", "+cmd", "1.00", "1.00")));
        assertThat(csv).doesNotContain(";=HYPERLINK").contains("'=HYPERLINK").contains(";'+cmd;");
    }

    @Test
    void footerSumsTotalsIgnoringNullCommission() throws IOException {
        String csv = export(List.of(row("S", "T", "100.50", "3.00"), row("S", "T", "200.25", null)));
        assertThat(csv).contains("TOPLAM;;;;;;;300,75;3,00");
    }
}
