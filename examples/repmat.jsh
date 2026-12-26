// repmat: mimics Matlab function repmat
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("A", new double[][]{{1, 2, 3}, {4, 5, 6}});
var B = EricDub.repmat(EricDub.get("A"), 2, 3);
B.show();
// returns
// B  =
// !   1.    2.    3.    1.    2.    3.    1.    2.    3. !
// !   4.    5.    6.    4.    5.    6.    4.    5.    6. !
// !   1.    2.    3.    1.    2.    3.    1.    2.    3. !
// !   4.    5.    6.    4.    5.    6.    4.    5.    6. !
