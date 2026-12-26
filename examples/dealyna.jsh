// dealyna: Split a vector y into a series of vectors, each containing only non NA successive values;save them into a list and save into another list the vectors of corresponding observations
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("m=[1 %nan %nan %nan 3 4 3 %nan 6];[listx,listy]=dealyna(m)");
// Example gives:
// listy  =
// listy(1)
// 1.
// listy(2)
// !   3.    4.    3. !
// 6.
// listx  =
// listx(1)
// 1.
// listx(2)
// !   5.    6.    7. !
// listx(3)
// 9.
