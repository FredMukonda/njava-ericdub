// fan_chart_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// x0=[0.2 0.0 0.3]
// x0 is median of the distribution
EricDub.let("x0", new double[][]{{0.1, 0.1, 0.3}});
EricDub.let("x", EricDub.EMPTY);
EricDub.run("""
for i=1:19
   n=cdfnor('X',0,1,0.05*i,1-0.05*i)
   x=[x ; x0+[0.28 0.33 0.37] * n]
end
""");
// the bands have been taken from the normal distribution
EricDub.run("x=[0.64*ones(19,1) x]");
// add the starting point and draw the fan chart
EricDub.fan_chart(EricDub.get("x"), EricDub.eval("'2007T'+string(1:4)"), 15, "blue");
EricDub.get("x").show();
