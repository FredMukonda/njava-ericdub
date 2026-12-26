// fac_ml1: Static factor model. Estimation: Maximum Likelihood (ML)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("esp_yields");
EricDub.run("Z=esp_yields('series')");
// standardized data
EricDub.run("Z=(Z-ones(size(Z,1),1)*mean(Z,'r'))./(ones(size(Z,1),1)*stdev(Z,'r'))");
// factor estimation by maximum likelihood on these data with 3 factors, at most 100 iterations, a convergence criterion equal to 1e-4 and starting loadings from the principal components
EricDub.run("""
[u,s,v]=svd(Z'*Z/size(Z,1));
Lr=u(:,1:3)*sqrt(s(1:3,1:3))
""");
var res = EricDub.fac_ml1(EricDub.get("Z"), 3, 100, 1.0E-4, EricDub.get("Lr"));
res.show();
