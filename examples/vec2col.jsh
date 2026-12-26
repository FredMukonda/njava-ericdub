// vec2col: transform a vector in its column form
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.vec2col(EricDub.eval("[3:7]")).show();
EricDub.vec2col(EricDub.eval("[3:7]'")).show();
// both command return:
// !   3. !
// !   4. !
// !   5. !
// !   6. !
// !   7. !

EricDub.let("grocer_init", new double[][]{{0.5, 0.2, 0.1}});
var grocer_init = EricDub.vec2col(EricDub.get("grocer_init"));
grocer_init.show();
EricDub.let("grocer_init", grocer_init);
// Example taken from nls: transforms into a column vector the vector of starting values for the optimisation algorithm. This allows the user to give either a column or a row vector and therefore facilitates her life.
