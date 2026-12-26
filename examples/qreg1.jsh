// qreg1: provides quantile regression on matrices
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
X = grand(100,3,'nor',0,1);
X1 = X(:,1)
X2 = X(:,2)
Y = 12 + 3*X1 + 5*X2 + .2*X(:,3);
""");
EricDub.let("tau", new double[]{0.05, 0.5, 0.75, 0.95});
var r = EricDub.qreg1(EricDub.get("Y"), EricDub.eval("[ones(100,1),X1,X2]"), EricDub.get("tau"), 0, "linpro",
    Double.POSITIVE_INFINITY, EricDub.eval("sqrt(%eps)"), 1.0E20, 0.99995);
// Performs quantile regression on simulated data, with algorithm 'linpro' (needs to have previously installed the toolbox 'quapro') and default qreg values.
