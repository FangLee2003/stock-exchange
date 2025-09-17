import React, {memo, useCallback} from 'react';
import {ReactFCWithChildren} from "@/types";
import useGoTradeApi from "@/hooks/useGoTradeApi";
import useGetStore from "@/hooks/useGetStore";
import {selectAccount, selectSymbol} from "@/services/reducers/tradeReducer";
import useService from "@/hooks/useService";

const SelectIsFavourite:ReactFCWithChildren<{isShowLike?:boolean,row:any,disabled?:boolean}> = ({isShowLike=true,row={}, ...props}) => {
    const {addSymbolFavourites,removeSymbolFavourites} = useGoTradeApi();
    const infoSymbol = useGetStore(selectSymbol,row);
    const {callApi} = useService();
    const transId = useGetStore(selectAccount);
    const {id, isSymbolFavourite} = row;
    const addToFavourite = useCallback(async (e: any) => {
        e.stopPropagation();
        const body = {
            transId: transId,
            symbolId: id
        };
        const {notify, status} = await callApi(() =>!isShowLike ?removeSymbolFavourites.initiate(body):(!isSymbolFavourite? addSymbolFavourites.initiate(body):removeSymbolFavourites.initiate(body)));
        notify();
    }, [isSymbolFavourite]);
    return (
        <button onClick={addToFavourite}
                className={`hover:text-primary ${(isSymbolFavourite || !isShowLike) ? 'text-primary' : ''}`} {...props}>
            <i className={`bi ${(isSymbolFavourite || !isShowLike) ? 'bi-star-fill' : 'bi-star'}`}></i></button>
    );
};

export default memo(SelectIsFavourite);
