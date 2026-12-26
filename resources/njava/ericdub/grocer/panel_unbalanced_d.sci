function panel_unbalanced_d()

load(GROCERDIR+'/data/Munnell_testauto.dat')

// pooled data(i.e ols)
rmun_ppooled=ppooled('gsp',Munnell_testauto,'x=lpcap;private;emp;unemp','const')

// fixed effects
rmun_pfixed=pfixed('gsp',Munnell_testauto,'x=lpcap;private;emp;unemp')

// fixed effects with heteroskedasticty and autocorrelation correction
rmun_pfixhac=pfixed('gsp',Munnell_testauto,'x=lpcap;private;emp;unemp','hac=ccm')

// random effects
rmun_prand=prandom('gsp',Munnell_testauto,'x=lpcap;private;emp;unemp')

// Haussman test
phaussman(rmun_pfixed,rmun_prand)

endfunction
// Modified for EricDub, NJava project, December 2026: the file of the author is not in Grocer: its other unbalanced panel is used; same reason
