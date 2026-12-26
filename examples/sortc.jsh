// sortc: function that mimics gauss function sortc: sorts a matrix according to the value of one of its columns
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("A", new double[][]{{1, 3, 2, 4}, {5, 1, 0, 2}, {4, 2, 1, 2}});
var B = EricDub.sortc(EricDub.get("A"), 3);
B.show();
// returns
// B  =
// !   5.    1.    0.    2. !
// !   4.    2.    1.    2. !
// !   1.    3.    2.    4. !
