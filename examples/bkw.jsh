// bkw: computes and prints BKW colinearity variance-decomposition proportions matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x = grand(200,5,'nor',0,1);
x(:,1) = ones(200,1);
x(:,3) = x(:,2) + grand(200,1,'nor',0,1)*0.05;
""");
// create multioncolinearity between columns 2 and 3
EricDub.bkw("x");
// This example is taken from bkw_d. Here the exogenous variables take the form of a matrix x;
// it is entered between quotes, so the exogenous variables will be called x_1, x_2,...
