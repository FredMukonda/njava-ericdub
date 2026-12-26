// explots: from a list of ts find the greatest time span over which the series are simultaneously defined and non NA and store in a vector the corresponding values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("[x,boundsvarb]=explots(list(lm1,ly,lp,rnet))");
// Determines the admissible bounds for a regression involving the variables m1,ly,lp, rnet of the database bdhenderic.dat: 1963q1 to 1989q2 and stores
// the values in the series on this period in matix x.
