// rev: function that mimics gauss function rev: reverses the order of the rows of a matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("A", new double[][]{{1, 2}, {3, 4}, {5, 6}});
var B = EricDub.rev(EricDub.get("A"));
B.show();
// returns
// B  =
// !   5.    6. !
// !   3.    4. !
// !   1.    2. !
