// com_size: make a,b scalars equal to constant matrices of size(x) or leaves them unchanged if they are already common_size
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("[r,x,ao,bo]=com_size(ones(4,3),5,2)");
// returns:
// bo  =
// !   2.    2.    2. !
// !   2.    2.    2. !
// !   2.    2.    2. !
// !   2.    2.    2. !
// ao  =
// !   5.    5.    5. !
// !   5.    5.    5. !
// !   5.    5.    5. !
// !   5.    5.    5. !

// x  =
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   2.    2.    2. !
// !   2.    2.    2. !
// !   2.    2.    2. !

// x  =
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !

// r  =
// 0.

EricDub.run("[r,x,ao,bo]=com_size(ones(2,2),[3,2;1,0],[2,4;5,3])");
// returns:
// bo  =
// !   2.    2.    2. !
// !   2.    2.    2. !
// !   2.    2.    2. !
// !   2.    2.    2. !
// ao  =
// !   5.    5.    5. !
// !   5.    5.    5. !
// !   5.    5.    5. !
// !   5.    5.    5. !

// x  =
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !

// ao  =
// !   5.    5.    5. !
// !   5.    5.    5. !
// !   5.    5.    5. !
// !   5.    5.    5. !

// x  =
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !
// !   1.    1.    1. !

// r  =
// 0.

EricDub.run("[r,x,ao,bo]=com_size(ones(2,2),[3,2],[2,4;5,3])");
// returns:
// bo  =
// !   2.    4. !
// !   5.    3. !

// ao  =
// !   3.    2. !

// x  =
// !   1.    1. !
// !   1.    1. !

// r  =
// 1.
