import React, {useMemo} from 'react';
import {useSelector} from "react-redux";
import get from "lodash.get";
import useGetStore from "@/hooks/useGetStore";
import {selectAccount} from "@/services/reducers/tradeReducer";
import useGoTradeApi from "@/hooks/useGoTradeApi";

const UseMarketData = () => {
    const transId = useGetStore(selectAccount);
    const {getAllSymbol} = useGoTradeApi();

    const selectCache = useMemo(
        // @ts-ignore
        () => getAllSymbol.select({accountTransactionId: transId}),
        [transId]
    );
    const marketRealtime = useSelector(selectCache);
    const passData = useMemo(() => get(marketRealtime, 'data.market') || {}, [get(marketRealtime, 'data.market')]);
    return passData;
};

export default UseMarketData;
