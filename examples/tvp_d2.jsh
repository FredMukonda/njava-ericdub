// tvp_d2: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("b10", 0);
EricDub.let("b20", 0);
EricDub.run("""
u1=0.1*grand(100,1,'nor',0,1)
b1t=b10+cumsum(u1)
b2t=b20+2*cumsum(u1)+cumsum(0.2*grand(100,1,'nor',0,1))
xt=grand(100,1,'nor',0,1)
cte=ones(100,1)
yt=xt.*b1t+cte.*b2t+0.2*rand(100,1,'n')
""");
var r = EricDub.tvp("yt", "xt", "cte", "R=0.04", "Q=0.1*eye(2,2)", "tvpmeth=2");
EricDub.run("write(%io(2),['b1' 'b1hat'])");
EricDub.let("r", r);
EricDub.run("write(%io(2),[b1t r('betas')(:,1)])");
// warning: for some draws, the function may not work ; in that case, try again
r = EricDub.tvp("yt", "xt", "cte", "R=0.04", "Q=[0.01 0.02 ;0.02 0.08]", "tvpmeth=2a");
r.show();
