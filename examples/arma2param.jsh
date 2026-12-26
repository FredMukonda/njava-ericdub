// arma2param: explodes a Varmax model for estimation uses The input arguments corresponding to the model: (I + AR1AB + ... +ARpAB^p)(I + ARS1AB^s + ... + ARSpsAB^psAs) y(t) = (G0 + G1AB + ... + GtAB^l) u(t) 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// an ARMA(2,1) with a variance of 1, not seasonal
EricDub.run("[theta,theta2mat,thetalab,e4param,ineq,n1,mat2thet]=arma2param(1,[0.2 0.1],[],0.3,[],1,%t,1)");
