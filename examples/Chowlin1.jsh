// Chowlin1: Temporal disaggregation using the Chow-Lin method (low-level function with matrices)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("[y,res] = chowlin1(Y,x,-1,4,1e-5,'wls','optim',tlist(['optim options';'optim';'optim ineq';'nelmead';'convg'],',''ar'',1e4,1e4',',''b'',-0.99,0.99',',2*%eps,1000',1e-5))");
// Provides quarterly disaggregation of series Y through weighted least squares maximisation
// and with the annual data equal to the sum of corresponding quarterly data.
// The parameter used for the numerical derivative is equal to 1E-5.
