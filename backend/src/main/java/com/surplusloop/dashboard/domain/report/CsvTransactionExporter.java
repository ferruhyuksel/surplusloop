package com.surplusloop.dashboard.domain.report;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * İşlem raporu CSV. Türkçe Excel uyumu: UTF-8 BOM, ';' ayracı, ondalık ayracı ','.
 * Hücreler ayraç/tırnak/satır sonu içeriyorsa tırnaklanır; '=', '+', '-', '@' ile başlayan
 * metinler formül enjeksiyonuna karşı başına ' konarak etkisizleştirilir.
 */
public class CsvTransactionExporter extends ReportExporter<TransactionRow> {

    static final char BOM = '\uFEFF';
    static final String SEP = ";";
    private static final String EOL = "\r\n";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final List<TransactionRow> rows;
    private final DecimalFormat tonFmt = fmt("0.000");
    private final DecimalFormat moneyFmt = fmt("0.00");

    public CsvTransactionExporter(List<TransactionRow> rows) {
        this.rows = rows;
    }

    @Override
    protected List<TransactionRow> rows() {
        return rows;
    }

    @Override
    protected void writeHeader(Writer out) throws IOException {
        out.write(BOM);
        out.write(String.join(SEP, "Anlaşma No", "Tarih", "Satıcı", "Alıcı", "İlan", "Miktar (ton)",
                "Birim Fiyat (TL/ton)", "Tutar (TL)", "Komisyon (TL)", "Komisyon Durumu", "Durum") + EOL);
    }

    @Override
    protected void writeRow(Writer out, TransactionRow r) throws IOException {
        out.write(String.join(SEP,
                String.valueOf(r.agreementId()),
                r.createdAt() == null ? "" : DATE.format(r.createdAt()),
                text(r.sellerName()), text(r.buyerName()), text(r.listingTitle()),
                number(tonFmt, r.quantityTon()), number(moneyFmt, r.unitPriceTry()),
                number(moneyFmt, r.totalAmountTry()), number(moneyFmt, r.commissionAmountTry()),
                text(r.commissionStatus()), text(r.status())) + EOL);
    }

    @Override
    protected void writeFooter(Writer out) throws IOException {
        BigDecimal total = rows.stream().map(TransactionRow::totalAmountTry)
                .filter(v -> v != null).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal commission = rows.stream().map(TransactionRow::commissionAmountTry)
                .filter(v -> v != null).reduce(BigDecimal.ZERO, BigDecimal::add);
        out.write(String.join(SEP, "TOPLAM", "", "", "", "", "", "",
                number(moneyFmt, total), number(moneyFmt, commission), "", "") + EOL);
    }

    private String number(DecimalFormat f, BigDecimal v) {
        return v == null ? "" : f.format(v);
    }

    static String text(String s) {
        if (s == null) return "";
        String v = s;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        if (v.contains(SEP) || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static DecimalFormat fmt(String pattern) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.ROOT);
        sym.setDecimalSeparator(',');
        return new DecimalFormat(pattern, sym);
    }
}
