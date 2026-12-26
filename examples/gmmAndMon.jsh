// gmmAndMon: Andrews-Monahan HAC estimators
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// builds the kernel and the bandwidth used for the long run covariance matrix of the moments
EricDub.run("""
X=[ones(200,1) grand(200,1,'nor',0,1)]; Z=X; y=X*[1;0.5]+grand(200,1,'nor',0,1);
e=y-X*[1;0.5]; M=[e.*Z(:,1) e.*Z(:,2)];
gmmopt = tlist(['gmm';'momt';'S';'aminfo'],'gmmLinM','H',tlist(['aminfo';'p';'q';'kernel';'nowhite';'diagdum'],1,0,'H',0,0));
[band,u,D,amerr] = gmmAndMon(gmmopt,e,M,Z)
""");
