// is_empty: check if a variable is empty
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("a", 1);
EricDub.is_empty(EricDub.eval("a(2:$)")).show();
// simple transposition of Scilab help for function isempty

EricDub.is_empty(EricDub.eval("find(rand(1:10)==5)")).show();
// simple transposition of Scilab help for function isempty

EricDub.load("bdhenderic");
EricDub.is_empty(EricDub.get("lm1")).show();
// shows the extension to ts.
