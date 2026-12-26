// trimr: return a matrix (or vector) x stripped of the specified rows
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.trimr(EricDub.eval("[1:10]'"), 2, 3).show();
// returns:
// !   3. !
// !   4. !
// !   5. !
// !   6. !
// !   7. !
