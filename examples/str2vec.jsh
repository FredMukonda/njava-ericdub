// str2vec: given a string 'xxx=yy1 sep ... sep yyn', define the vector ['yy1';...;'yyn']
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.str2vec("a=b,c,d", ",").show();
// returns
// !b  !
// !c  !
// !d  !

EricDub.let("grocer_coef", "coef=[b1;b2;b3]");
var grocer_coef = EricDub.str2vec(EricDub.get("grocer_coef"));
grocer_coef.show();
EricDub.let("grocer_coef", grocer_coef);
// Example taken from nls: str2vec is used to transform into a vector the list of coefficient names given by the user.
