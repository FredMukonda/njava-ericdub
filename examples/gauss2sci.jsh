// gauss2sci: translate a file containing gauss programs
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// a small Gauss program is written first, then translated
EricDub.run("mputl(['/* sum of squares of the residuals */';'proc (1) = ssr0(y,x,b);';'local e;';'e = y - x*b;';'retp(e''e);';'endp;'],TMPDIR+'/ssr0.src');");
EricDub.gauss2sci(EricDub.eval("TMPDIR+'/ssr0.src'"), EricDub.eval("TMPDIR"));
EricDub.run("disp(mgetl(TMPDIR+'/ssr0.sci'))");
