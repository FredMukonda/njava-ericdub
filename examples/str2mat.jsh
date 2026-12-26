// str2mat: function that mimics matlab function str2mat: forms the string matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.str2mat(new String[][]{{"a1", "a2"}}, "b1", new String[]{"c1", "c2", "c3"}).show();

// returns:
// ans  =
// !a1  !
// !      !
// !a2  !
// !      !
// !b1  !
// !      !
// !c1  !
// !      !
// !c2  !
// !      !
// !c3  !
