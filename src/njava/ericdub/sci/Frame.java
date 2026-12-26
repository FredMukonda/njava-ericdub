package njava.ericdub.sci;

import java.util.HashMap;
import java.util.HashSet;

/** The variables of one running function; functions also see the variables of their callers. */
final class Frame {
    /** Every name that was ever a variable: a name outside it can only be a function. */
    final HashSet<String> ever;
    final HashMap<String, Val> vars = new HashMap<>() {
        @Override public Val put(String k, Val v) { Val o = super.put(k, v); if (o == null) ever.add(k); return o; }
    };
    final Frame up;
    final Ast.Def def;
    int nin, nout, line;
    HashSet<String> globals;
    Frame(Frame up, Ast.Def def) { this.up = up; this.def = def; ever = up == null ? new HashSet<>() : up.ever; }
}
