// fac_kalman: perform the estimation of a dynamic factor model with the Kalman filter The model is: yi_t = lambda(i)*F_t+ui_t ARF(L)*F_t = MAF(L)*e_t ARi(L)*ui_t=ei_t
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 13 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");
EricDub.bounds("1976m3", "1997m3");
var r = EricDub.fac_kalman(new String[]{"pp", "fp", "gob", "fob", "in", "gpp"}, EricDub.eval("string([0.9;0])"), "0",
    List.of("0.1", "0.1", "0.1", "0.1", "0.1", "0.1"));
// Example taken from fac_kalman_d(): it provides the estimation of the original Doz and Lenglart estimation.

r = EricDub.fac_kalman(new String[]{"pp", "fp", "gob", "fob", "in", "gpp"}, EricDub.eval("string([-1.83;0.85])"),
    "-0.48", List.of("0.33", "0.81", "0.88", "0.87", "0.82", "0.89"), "init=own",
    "Q=diag([0.5;2.55;3.23;2.55;3.94;2.83;5.95].^2)", "loadings=[2.76;1.96;3.17;3.25;-1.61;3.69]", "noprint",
    "nap=100", "niter=100");
// Performs the same estimation, except that the user gives her own starting values,
// taken here from Doz and Lenglart paper ([-1.83;0.85] for the AR part of the factor process,
// -0.48 for its MA part, 0.33,0.81,0.88,0.87,0.82,0.89 for the AR coefficients of the residuals of the endogenous variables,
// the square of 2.55;3.23;2.55;3.94;2.83;5.95 for their variance
// (note that Doz and Lenglart' present the standard errors whereas GROCER needs variances);
// the maximum # of calls to the optimization function as well as the maximum # of iterations is set to 100.
// The results are not printed (option 'noprint') but saved in the tlist r, so that they can be printed later.
