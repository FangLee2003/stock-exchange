import {createSlice, current} from '@reduxjs/toolkit';
import io from "socket.io-client";
import {accountApi} from "@/services/api/accountApi";

type IProps = {
} & any;
let initialState: IProps = {
    stomp:null, // sk
    trading:null, // sk
    isSubscribed:false,
    selectAccount: null,
    selectOrder: null,
    market: {},
    selectSymbol: {
        timeframe: "1H",
    },
}


export const tradeSlice = createSlice({
    initialState,
    name: 'trade',
    reducers: {
        createChartGoTrade: (state, action) => {
            state.chart = action.payload;
        },
        changeAccountTransaction: (state, action) => {
            state.selectAccount = {
                ...state.selectAccount,
                ...action.payload
            };
        },
        changeSymbol: (state, action) => {
            state.selectSymbol = {
                ...state.selectSymbol,
                ...action.payload
            };
        },
        changeOrder: (state, action) => {
            state.selectOrder = {
                ...state.selectOrder,
                ...action.payload
            };
        },
        changeMarket: (state, action) => {
            state.market = action.payload;
        },
        changeStomp: (state, action) => {
            state.stomp = action.payload?.stomp;
            state.trading = action.payload?.trading;
        },
        changeSubscribed:(state, action) => {
            state.isSubscribed = true;
        },
    },
    extraReducers: (builder) => {
        builder.addMatcher(accountApi.endpoints.getAccountTransactionById.matchFulfilled,(state, action)=>{
            state.selectAccount =action.payload;
        })
    }
});

export const {createChartGoTrade, changeAccountTransaction,changeOrder,changeMarket,changeSubscribed, changeStomp,changeSymbol} = tradeSlice.actions;

export const selectMarketData = 'trade.market_data'
export const selectChart = 'trade.chart'
export const selectAccount = 'trade.selectAccount.id';
export const selectStomp = 'trade.stomp';
export const selectInformationAccount = 'trade.selectAccount';
export const selectSymbol = 'trade.selectSymbol';
export const selectOrder = 'trade.selectOrder';
export const selectMarket = 'trade.market';
export const selectLeverageCode = 'trade.selectAccount.leverageCode'

