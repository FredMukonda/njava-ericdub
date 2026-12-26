// msvar_draw: produce an artificial Markov switching VAR process
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("T", 1000);
EricDub.let("nb_endo", 2);
EricDub.let("nb_states", 2);
EricDub.let("p", 2);
EricDub.run("C=matrix([0.5 0.3 0.4 0.2 ; 0.7 -0.5 0.2 -0.1  ; 0.1 0.6 0.8 -0.6 ; 0.1 0.2 0.5 -0.6 ],2,4,2);");
EricDub.let("cte", new double[][]{{0, 1}, {0.4, -0.4}});
EricDub.run("y0=grand(p,nb_endo,'nor',0,1);");
var y = EricDub.msvar_draw(EricDub.get("T"), EricDub.get("nb_endo"), EricDub.get("p"), EricDub.get("nb_states"), 1,
    "all", EricDub.get("y0"), new double[][]{{0.8, 0.15}, {0.2, 0.85}}, EricDub.get("cte"), EricDub.get("C"),
    new double[][]{{0.2, 0.1}, {0.1, 0.3}});
// an artifical msvar with 2 endogenous, 2 states, 2 lags, all coefficients switching,
// transition probabilities matrix = [0.8 0.15 ; 0.2 0.85], variances not switching and
// =[0.8 0.15 ; 0.2 0.85]
