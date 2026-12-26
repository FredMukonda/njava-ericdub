    function [sheet,x1Range,processFcn] = parseXlsReadInput(varargin)
    // Parse the input of the xlread function to obtain all relevant outputs for
    // the input of an xls/xlsx file (independent on matlab implementations).

    sheet = 1;
    x1Range = '';
    processFcn = [];

    if size(varargin) == 0
        return;
    end

    sheetDone = %f;
    rangeDone = %f;

    varargpos = 1;

    while varargpos <= size(varargin)
        carg = varargin(varargpos);
        if rangeDone //Now, we have to be in the last element, which is the process function
            processFcn = carg;
            return;
        end

        if ~sheetDone
            if type(carg) == 1 || type(carg) == 10 && size(strsplit(carg,':'),'*') < 2
                sheet = carg;
                sheetDone = %t;
            else //its not numeric, and looks like a x1Range
                x1Range = carg;
                //We did not yet parse the sheet, but got a range -> only range provided.
                break;
            end
        else //if sheet is done, we got a second argument, which has to be range.
            if ~rangeDone
                x1Range = carg;
                rangeDone = %t;
            end
        end

        varargpos = varargpos + 1;
    end
endfunction
