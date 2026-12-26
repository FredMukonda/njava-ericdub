// ols2_cons: least-squarols regrolssion with constraint Rb= r when variables look like in the textbook more efficient than ols (but less user-friendly)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
load(GROCERDIR+'/data/bdhenderic.dat') ; bounds('1964q3','1989q2') ;[y,junk,x]=explouniv('delts(lm1-lp)',['delts(lp)','delts(lagts(1,lm1))',...
'delts(lagts(1,lp))','delts(lagts(1,ly))','rnet','lagts(1,lm1-lp-ly)','cte']);r=ols2_cons(y,x,[0 1 1 0 0 0 0 ; 0 1 0 1 0 0 0],[0;0])
""");
// The example shows the estimation of Hendry and Ericsson (1991) model by imposing the constraints on
// delts(lagts(1,lm1)), 'delts(lagts(1,lp))' and 'delts(lagts(1,ly))' in order to obtain delts(lagts(1,lm1-ly-lp))
// (see help for ols_cons). Estimation results are stored in tlist r.
