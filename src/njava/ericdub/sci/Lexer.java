package njava.ericdub.sci;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Splits a program text into tokens. */
final class Lexer {
    enum T { NUM, STR, ID, KEY, OP, NL, EOF }
    record Tok(T t, String s, double v, boolean sp, int line, int pos) {
        boolean is(String x) { return (t == T.OP || t == T.KEY) && s.equals(x); }
    }
    static final java.util.Set<String> KEYS = java.util.Set.of("if", "then", "else", "elseif", "end", "for", "do", "while", "select", "case", "switch", "otherwise",
            "function", "endfunction", "try", "catch", "break", "continue", "return", "resume");
    private static final String[] OPS = {".*.", "./.", ".\\.", "...", "==", "~=", "<>", "<=", ">=", "&&", "||", ".*", "./", ".\\", ".^", ".'", "**", "++", "--", "+=", "-=",
            "+", "-", "*", "/", "\\", "^", "'", "=", "<", ">", "&", "|", "~", "@", "(", ")", "[", "]", "{", "}", ",", ";", ":", ".", "$", "!"};
    final String src;
    final List<Tok> out = new ArrayList<>();
    private int i = 0, line = 1;

    Lexer(String src) { this.src = src.replace("\r\n", "\n").replace('\r', '\n').replace('\u00a0', ' '); run(); }

    private char at(int k) { return k < src.length() ? src.charAt(k) : '\0'; }
    private static boolean idStart(char c) { return Character.isLetter(c) || c == '_' || c == '%' || c == '#' || c == '?' || c == '!'; }
    private static boolean idPart(char c) { return Character.isLetterOrDigit(c) || c == '_' || c == '#' || c == '?' || c == '!' || c == '$'; }

    private void run() {
        ArrayDeque<Character> br = new ArrayDeque<>();
        int n = src.length();
        while (true) {
            boolean sp = false;
            // blanks, comments and continuation lines
            while (i < n) {
                char c = src.charAt(i);
                if (c == ' ' || c == '\t' || c == '\f' || c == '\ufeff') { i++; sp = true; }
                else if (c == '/' && at(i + 1) == '/') { while (i < n && src.charAt(i) != '\n') i++; }
                else if (c == '/' && at(i + 1) == '*') {
                    int e = src.indexOf("*/", i + 2); if (e < 0) e = n - 2;
                    for (int k = i; k < e; k++) if (src.charAt(k) == '\n') line++;
                    i = e + 2; sp = true;
                } else if (c == '.' && at(i + 1) == '.') {
                    int k = i; while (at(k) == '.') k++;
                    int q = k; while (at(q) == ' ' || at(q) == '\t') q++;
                    if (at(q) == '\n' || q >= n || (at(q) == '/' && at(q + 1) == '/')) {
                        while (q < n && src.charAt(q) != '\n') q++;
                        i = Math.min(n, q + 1); line++; sp = true;
                    } else break;
                } else break;
            }
            if (i >= n) { out.add(new Tok(T.NL, "\n", 0, sp, line, i)); out.add(new Tok(T.EOF, "", 0, sp, line, i)); return; }
            char c = src.charAt(i);
            int p0 = i;
            boolean inMat = !br.isEmpty() && br.peek() != '(';
            if (c == '\n') {
                i++;
                if (br.isEmpty() || inMat) out.add(new Tok(T.NL, "\n", 0, sp, line, p0));
                line++; continue;
            }
            Tok prev = out.isEmpty() ? null : out.get(out.size() - 1);
            boolean operand = prev != null && (prev.t == T.NUM || prev.t == T.ID || prev.t == T.STR || prev.is(")") || prev.is("]") || prev.is("}") || prev.is("'") || prev.is(".'") || prev.is("$")
                    || (prev.is("end") && !br.isEmpty()));
            if (Character.isDigit(c) || (c == '.' && Character.isDigit(at(i + 1)))) {
                int k = i;
                while (Character.isDigit(at(k))) k++;
                if (at(k) == '.' && !(at(k + 1) == '*' || at(k + 1) == '/' || at(k + 1) == '\\' || at(k + 1) == '^' || at(k + 1) == '\'' && operandAhead(k)) && !(at(k + 1) == '.' && at(k + 2) != ' ')) {
                    k++; while (Character.isDigit(at(k))) k++;
                }
                char e = at(k);
                if ("eEdD".indexOf(e) >= 0 && e != 0) {
                    int q = k + 1; if (at(q) == '+' || at(q) == '-') q++;
                    if (Character.isDigit(at(q))) { while (Character.isDigit(at(q))) q++; k = q; }
                }
                String t = src.substring(i, k); i = k;
                out.add(new Tok(T.NUM, t, Double.parseDouble(t.replace('d', 'e').replace('D', 'e')), sp, line, p0));
                continue;
            }
            if (idStart(c) && !(c == '!' && !idPart(at(i + 1)))) {
                int k = i + 1; while (k < n && idPart(src.charAt(k))) k++;
                String t = src.substring(i, k); i = k;
                boolean field = prev != null && prev.is(".") && !sp;
                boolean key = KEYS.contains(t) && !field && (br.isEmpty());
                out.add(new Tok(key ? T.KEY : T.ID, t, 0, sp, line, p0));
                continue;
            }
            if (c == '"' || (c == '\'' && !(operand && !(sp && inMat)))) { string(c, sp); continue; }
            String op = null;
            for (String o : OPS) if (src.startsWith(o, i)) { op = o; break; }
            if (op == null) throw new SciError("syntax error at line " + line + ": unexpected character '" + c + "'");
            if (op.equals(".'") && !operand) op = ".";
            if (op.equals("...")) throw new SciError("syntax error at line " + line + ": text after a continuation mark");
            if (op.equals("++") || op.equals("--")) op = op.substring(0, 1);
            i += op.length();
            if (op.equals("<") || op.equals(">")) { int k = i; while (k < n && src.charAt(k) == ' ') k++; if (k > i && k + 1 < n && src.charAt(k) == '=' && src.charAt(k + 1) != '=') { op += "="; i = k + 1; } }
            if (op.equals("(") || op.equals("[") || op.equals("{")) br.push(op.charAt(0));
            else if ((op.equals(")") || op.equals("]") || op.equals("}")) && !br.isEmpty()) br.pop();
            out.add(new Tok(T.OP, op, 0, sp, line, p0));
        }
    }
    private boolean operandAhead(int k) { return true; }

    private void string(char q, boolean sp) {
        StringBuilder b = new StringBuilder();
        int p0 = i; i++;
        while (true) {
            if (i >= src.length() || src.charAt(i) == '\n') throw new SciError("syntax error at line " + line + ": unexpected end of line in a string");
            char c = src.charAt(i);
            if (c == '\'' || c == '"') {
                if (at(i + 1) == '\'' || at(i + 1) == '"') {
                    // a doubled quotation mark stands for one mark
                    b.append(at(i + 1)); i += 2; continue;
                }
                i++; break;
            }
            b.append(c); i++;
        }
        out.add(new Tok(T.STR, b.toString(), 0, sp, line, p0));
    }
}
