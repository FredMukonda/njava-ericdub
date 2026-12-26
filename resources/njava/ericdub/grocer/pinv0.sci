function X=pinv0(A)
    
[U,S,V] = svd(A,"e");
S = diag(S)
r=size(find(S > max(size(A)) * S(1) * %eps),"*") //Rank
if r == 0 then
   X = zeros(A');
else
   X = V(:,1:r)* diag(ones(r,1)./S(1:r)) *U(:,1:r)';
end

endfunction
