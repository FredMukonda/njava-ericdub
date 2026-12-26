package njava.ericdub.sci;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FormulaError;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Excel files. */
final class Sheets {
    static { if (System.getProperty("log4j2.loggerContextFactory") == null) System.setProperty("log4j2.loggerContextFactory", "org.apache.logging.log4j.simple.SimpleLoggerContextFactory"); } // keeps the workbook library from printing a start-up message
    private Sheets() {}
    private static Workbook openBook(Engine e, String f) {
        Path p = BIo.path(e, f); if (!Files.isRegularFile(p)) throw BIo.err("File not found: '" + f + "'.");
        try (InputStream in = Files.newInputStream(p)) { return WorkbookFactory.create(new java.io.ByteArrayInputStream(in.readAllBytes())); } catch (Exception x) { throw BIo.err("'" + f + "' is not an Excel file: " + x.getMessage()); }
    }
    static Object cell(Row r, int j) {
        Cell c = r == null ? null : r.getCell(j); if (c == null) return null; CellType t = c.getCellType() == CellType.FORMULA ? c.getCachedFormulaResultType() : c.getCellType();
        return switch (t) { case NUMERIC -> c.getNumericCellValue(); case STRING -> c.getStringCellValue(); case BOOLEAN -> c.getBooleanCellValue() ? 1.0 : 0.0; case ERROR -> FormulaError.forInt(c.getErrorCellValue()).getString(); default -> null; };
    }
    /** The sheets of a file, as a list of (name, text, value). */
    static Val book(Engine e, String f) {
        try (Workbook w = openBook(e, f)) {
            ArrayList<Val> all = new ArrayList<>();
            for (Sheet s : w) {
                int n = s.getPhysicalNumberOfRows() == 0 ? 0 : s.getLastRowNum() + 1, m = 0; for (Row r : s) for (Cell c : r) if (cell(r, c.getColumnIndex()) != null) m = Math.max(m, c.getColumnIndex() + 1); while (n > 0) { boolean any = false; for (int j = 0; j < m; j++) if (cell(s.getRow(n - 1), j) != null) any = true; if (any) break; n--; }
                Str t = new Str(n, m); Num v = Num.fill(n, m, Double.NaN); for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) { Object o = cell(s.getRow(i), j); if (o instanceof String q) t.s[i + j * n] = q; else if (o instanceof Double d) v.re[i + j * n] = d; }
                all.add(Lst.typed(17, new String[]{"xlssheet", "name", "text", "value"}, new Str(s.getSheetName()), t, v));
            }
            return Lst.typed(17, new String[]{"xls", "sheets"}, new Lst(15, all));
        } catch (java.io.IOException x) { throw BIo.err(x.getMessage()); }
    }
    static Val names(Engine e, String f) { Lst b = (Lst) ((Lst) book(e, f)).get("sheets"); return Str.col(b.v.stream().map(x -> ((Str) ((Lst) x).get("name")).s[0]).toArray(String[]::new)); }
    private static int[] range(String r) { // "B2:D9" -> first row, last row, first column, last column, from 0; -1 = open
        int[] z = {0, -1, 0, -1}; String[] p = r.toUpperCase().split(":", -1); for (int k = 0; k < p.length && k < 2; k++) { String q = p[k].trim(); int c = 0, i = 0; while (i < q.length() && Character.isLetter(q.charAt(i))) c = c * 26 + q.charAt(i++) - 'A' + 1; if (c > 0) z[2 + k] = c - 1; if (i < q.length()) z[k] = Integer.parseInt(q.substring(i)) - 1; } if (p.length == 1) { z[1] = z[0]; z[3] = z[2]; } return z;
    }
    private static Object[] pick(Val[] a) { // sheet, range
        Val s = a.length > 1 && !a[1].isEmpty() ? a[1] : null; String r = a.length > 2 && !a[2].isEmpty() ? B.s(a[2]) : null; if (r == null && s instanceof Str t && t.s[0].indexOf(':') >= 0) { r = t.s[0]; s = null; } return new Object[]{s, r};
    }
    static Lst sheet(Lst b, Val s) { Lst l = (Lst) b.get("sheets"); if (s == null) return (Lst) l.v.get(0); if (s instanceof Str t) { for (Val x : l.v) if (((Str) ((Lst) x).get("name")).s[0].equalsIgnoreCase(t.s[0])) return (Lst) x; throw BIo.err("there is no sheet '" + t.s[0] + "'"); } int k = (int) Ops.num(s).re[0]; if (k < 1 || k > l.v.size()) throw BIo.err("there is no sheet number " + k); return (Lst) l.v.get(k - 1); }
    /** [numbers, text, all cells as text] of a sheet or of a part of it. */
    static Val[] read(Engine e, Val[] a) {
        Object[] p = pick(a); Lst s = sheet((Lst) book(e, B.s(a[0])), (Val) p[0]); Str t = (Str) s.get("text"); Num v = (Num) s.get("value");
        if (p[1] != null) { int[] g = range((String) p[1]); if (g[1] < 0) g[1] = t.r - 1; if (g[3] < 0) g[3] = t.c - 1; int n = g[1] - g[0] + 1, m = g[3] - g[2] + 1; Str q = new Str(n, m); Num w = Num.fill(n, m, Double.NaN); for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) if (g[0] + i < t.r && g[2] + j < t.c) { q.s[i + j * n] = t.s[g[0] + i + (g[2] + j) * t.r]; w.re[i + j * n] = v.re[g[0] + i + (g[2] + j) * t.r]; } return new Val[]{w, q, raw(q, w)}; }
        return new Val[]{tight(v, i -> !Double.isNaN(v.re[i])), tight(t, i -> !t.s[i].isEmpty()), raw(t, v)};
    }
    private static Str raw(Str t, Num v) { Str z = (Str) t.copy(); for (int i = 0; i < z.s.length; i++) if (z.s[i].isEmpty() && !Double.isNaN(v.re[i])) z.s[i] = Fmt.num(v.re[i]); return z; }
    private static Val tight(Arr x, java.util.function.IntPredicate has) { int a = x.r, b = -1, c = x.c, d = -1; for (int j = 0; j < x.c; j++) for (int i = 0; i < x.r; i++) if (has.test(i + j * x.r)) { a = Math.min(a, i); b = Math.max(b, i); c = Math.min(c, j); d = Math.max(d, j); } if (b < 0) return Num.EMPTY(); int n = b - a + 1, m = d - c + 1; int[] at = new int[n * m]; for (int j = 0; j < m; j++) for (int i = 0; i < n; i++) at[i + j * n] = a + i + (c + j) * x.r; return x.take(at, n, m); }
    static Val[] info(Engine e, Val[] a) { try (Workbook w = openBook(e, B.s(a[0]))) { String[] n = new String[w.getNumberOfSheets()]; for (int i = 0; i < n.length; i++) n[i] = w.getSheetName(i); return new Val[]{new Bool(true), Str.col(n), new Str(w instanceof XSSFWorkbook ? "xlOpenXMLWorkbook" : "xlWorkbookNormal")}; } catch (java.io.IOException x) { throw BIo.err(x.getMessage()); } }
    static Val[] write(Engine e, Val[] a) {
        String f = B.s(a[0]); if (!f.toLowerCase().matches(".*\\.xlsx?$")) f += ".xlsx"; Object[] p = pick(new Val[]{a[0], a.length > 2 ? a[2] : Num.EMPTY(), a.length > 3 ? a[3] : Num.EMPTY()}); Path q = BIo.path(e, f, true); if (a[1].isEmpty()) throw BIo.err("xlwrite: Wrong size for input argument #2: A not empty matrix expected.");
        try {
            Workbook w = Files.isRegularFile(q) ? openBook(e, f) : f.toLowerCase().endsWith(".xls") ? new HSSFWorkbook() : new XSSFWorkbook(); Sheet s; Val h = (Val) p[0];
            if (h instanceof Str t) { s = w.getSheet(t.s[0]); if (s == null) s = w.createSheet(t.s[0]); } else { int k = h == null ? 1 : (int) Ops.num(h).re[0]; while (w.getNumberOfSheets() < k) w.createSheet("Sheet" + (w.getNumberOfSheets() + 1)); s = w.getSheetAt(k - 1); }
            int[] g = p[1] == null ? new int[]{0, -1, 0, -1} : range((String) p[1]); boolean one = p[1] != null && ((String) p[1]).indexOf(':') < 0; Val x = a[1]; int n, m; Lst cells = null; if (x instanceof Lst l) { cells = l; Num d = Ops.num(l.v.get(0)); n = (int) d.re[0]; m = (int) d.re[1]; } else { n = x.rows(); m = x.cols(); }
            int R = g[1] < 0 || one ? n : g[1] - g[0] + 1, C = g[3] < 0 || one ? m : g[3] - g[2] + 1;
            for (int i = 0; i < R; i++) { Row r = s.getRow(g[0] + i); if (r == null) r = s.createRow(g[0] + i); for (int j = 0; j < C; j++) { Cell c = r.getCell(g[2] + j); if (c == null) c = r.createCell(g[2] + j); if (i >= n || j >= m) { c.setCellErrorValue(FormulaError.NA.getCode()); continue; } Val v = cells != null ? cells.v.get(1 + i + j * n) : ((Arr) x).take(new int[]{i + j * n}, 1, 1); if (v == null || v.isEmpty()) continue; if (v instanceof Str t) c.setCellValue(t.s[0]); else if (v instanceof Bool b) c.setCellValue(b.b[0]); else { double d = Ops.num(v).re[0]; if (Double.isNaN(d)) c.setBlank(); else c.setCellValue(d); } } }
            if (q.getParent() != null) Files.createDirectories(q.getParent()); try (OutputStream o = Files.newOutputStream(q)) { w.write(o); } w.close(); return new Val[]{new Bool(true)};
        } catch (java.io.IOException x) { throw BIo.err("xlwrite: " + x.getMessage()); }
    }
}
