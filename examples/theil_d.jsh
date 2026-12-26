// theil_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using theil(),
// Theil-Golberger mixed estimation
// USAGE: theil_d

// generate a data set

EricDub.run("""
bet = ones(5,1);

xmat = rand(100,4,'n');
exo = [ones(100,1),xmat];
evec = rand(100,1,'n');

endo = exo*bet+evec;
""");
var res = EricDub.ols("endo", "exo");

// nvar = res('nvar');

// set up prior
// prior means for the coefficients
EricDub.let("rvec", new double[]{1, 1, 1, 1, 1});

EricDub.run("rmat = eye(5,5);");
EricDub.let("bv", 10000);

// umat1 = loose prior
// umat2 = medium prior
// umat3 = tight prior

EricDub.run("umat1 = eye(5,5)*bv;");
// initialize prior variance as diffuse

EricDub.run("""
for i = 1:5
  umat1(i,i) = 1;
  // overwrite diffuse priors with informative prior
end

umat2 = eye(5,5)*bv;
""");
// initialize prior variance as diffuse

EricDub.run("""
for i = 1:5
  umat2(i,i) = .1;
  // overwrite diffuse priors with informative prior
end

umat3 = eye(5,5)*bv;
""");
// initialize prior variance as diffuse

EricDub.run("""
for i = 1:5
  umat3(i,i) = .01;
  // overwrite diffuse priors with informative prior
end
""");
var lres = EricDub.theil(EricDub.get("rvec"), EricDub.get("rmat"), EricDub.get("umat1"), "endo", "exo");

var mres = EricDub.theil(EricDub.get("rvec"), EricDub.get("rmat"), EricDub.get("umat2"), "endo", "exo");

var tres = EricDub.theil(EricDub.get("rvec"), EricDub.get("rmat"), EricDub.get("umat3"), "endo", "exo");
lres.show();
