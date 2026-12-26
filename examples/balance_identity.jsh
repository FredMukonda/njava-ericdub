// balance_identity: Balances an identity that does not numerically adjust; the residual is shared on each term according to its absolute weight
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
z=grand(20,4,'nor',0,1);x1=z(:,1);x2=z(:,2);x3=z(:,3);y=x1+x2+x3+0.1*z(:,4);[newx1,newx2,newx3]=balance_identity(y,x1,x2,x3)
z=grand(20,4,'nor',0,1);x1=z(:,1);x2=z(:,2);x3=z(:,3);y=x1+x2+x3+0.1*z(:,4);balance_identity(y,x1,x2,x3,'prefix=new')
z=grand(20,4,'nor',0,1);x1=z(:,1);x2=z(:,2);x3=z(:,3);y=x1+x2+x3+0.1*z(:,4);balance_identity(y,'x1','x2','x3','prefix=new')
""");
// In all examples, the relation to balance is y=x1+x2+x3.
// In example 1, the new variables are called newx1, newx2 and newx3 and the identity y=newx1+newx2+newx3 holds exactly.
// In example 2, the new variables are called new_exogenous1,new_exogenous2,new_exogenous3 and the identity
// y=new_exogenous1+new_exogenous2+new_exogenous3holds exactly.
// In example 3, the new variables are called new_x1, new_x2 and new_x3 and the identity y=new_x1+new_x2+new_x3 holds exactly.

// Note the difference between examples 2 and 3: in order to keep the names of the original exogenous variables, these names
// are, classically, entered between quotes.
