package com.surplusloop.dashboard.domain.report;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

/**
 * Template Method (Bölüm 10): rapor iskeleti sabit — başlık → satırlar → alt bilgi.
 * Yeni format (ör. JSON, XLSX) eklemek için yalnızca alt sınıf yazılır; {@link #export} değişmez (OCP).
 */
public abstract class ReportExporter<T> {

    public final void export(Writer out) throws IOException {
        writeHeader(out);
        for (T row : rows()) {
            writeRow(out, row);
        }
        writeFooter(out);
        out.flush();
    }

    protected abstract List<T> rows();

    protected abstract void writeHeader(Writer out) throws IOException;

    protected abstract void writeRow(Writer out, T row) throws IOException;

    /** İsteğe bağlı; varsayılan boş. */
    protected void writeFooter(Writer out) throws IOException {}
}
