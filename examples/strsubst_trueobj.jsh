// strsubst_trueobj: susbititue obj2 to obj1 in string txt provided it is alone or preceded by one of the characters in vector before and followed by one of the characters in vector after
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("[newstr,truevar]=strsubst_trueobj('x+ax1-y','x','z',['+' ;'-';'*';'/';' ';'^';'('],['+' ;'-';'*';'/';' ';'^';')'])");
// leads to truevar = %t and newstr = 'z+ax1-y'
