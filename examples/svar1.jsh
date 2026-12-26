// svar1: Switch from a VAR estimated in reduced form to a structural VAR, such as: B*u=A*eps with: * u = (correlated) residuals from the reduced form * eps = (uncorrelated) structural residuals
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// data are taken from Breitung J, Bruggemann R, and L utkepohl H (2004),
// Structural vector autoregressive modeling and  impulse responses,
// Applied Time Series Econometrics, Cambridge University Press

EricDub.load("breitung_et_al");
var var_breit = EricDub.VAR(4, "endo=ly;lm;ir");
EricDub.let("Def_A0", new String[]{"A(2,1)=param(1)", "A(2,3)=param(2)", "A(3,1)=param(3)"});

// A has the following form:
// | 1			0		0  		 |
// A = | param(1) 	1		param(2) |
// | param(3) 	0		1		 |

EricDub.let("Def_B0", new String[]{"B(1,1)=param(4)", "B(2,2)=param(5)", "B(3,3)=param(6)"});

// | param(4)	0		0  		 |
// B = | 0		 	param(5)		 |
// | 0 	0		1		param(6) |

EricDub.let("var_breit", var_breit);
EricDub.run("[A,B,param]=svar1(var_breit,Def_A0,Def_B0)");
