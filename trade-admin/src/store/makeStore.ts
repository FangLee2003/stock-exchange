import {combineReducers, configureStore} from "@reduxjs/toolkit";
import {userSlice} from "@/services/reducers/userReducer";
import {createTableEnhancer} from "@/services/api/enhancer";
import {baseSlice} from "@/services/reducers/base/baseReducer";
import {accountTransactionApi} from "@/services/api/accountTransactionApi";
import {authApi} from "@/services/api/authApi";
import {customerApi} from "@/services/api/customerApi";
import {financeApi} from "@/services/api/financeApi";
import {groupSymbolApi} from "@/services/api/groupSymbolApi";
import {ibApi} from "@/services/api/ibApi";
import {masterApi} from "@/services/api/masterApi";
import {settingBankApi} from "@/services/api/settingBankApi";
import {settingCurrencyApi} from "@/services/api/settingCurrencyApi";
import {verifyKycApi} from "@/services/api/verifyKycApi";
import {groupTransactionApi} from "@/services/api/groupTransactionApi";
import {paramApi} from "@/services/api/paramApi";
import {symbolApi} from "@/services/api/symbolApi";
import {orderApi} from "@/services/api/orderApi";
import {treeIbApi} from "@/services/api/treeIbApi";
import {tradeSlice} from "@/services/reducers/tradeReducer";

const initReducer = {
    [userSlice.name]: userSlice.reducer,
    [baseSlice.name]: baseSlice.reducer,
    [tradeSlice.name]: tradeSlice.reducer,
    [accountTransactionApi.reducerPath]: accountTransactionApi.reducer,
    [groupTransactionApi.reducerPath]: groupTransactionApi.reducer,
    [authApi.reducerPath]: authApi.reducer,
    [customerApi.reducerPath]: customerApi.reducer,
    [financeApi.reducerPath]: financeApi.reducer,
    [groupSymbolApi.reducerPath]: groupSymbolApi.reducer,
    [symbolApi.reducerPath]: symbolApi.reducer,
    [ibApi.reducerPath]: ibApi.reducer,
    [masterApi.reducerPath]: masterApi.reducer,
    [settingBankApi.reducerPath]: settingBankApi.reducer,
    [settingCurrencyApi.reducerPath]: settingCurrencyApi.reducer,
    [verifyKycApi.reducerPath]: verifyKycApi.reducer,
    [paramApi.reducerPath]: paramApi.reducer,
    [orderApi.reducerPath]: orderApi.reducer,
    [treeIbApi.reducerPath]: treeIbApi.reducer,
}

export const reducers = (reducer: any) => {
    return combineReducers({
        ...initReducer,
        ...reducer,
    })
}
export const makeStore = () => configureStore({
    reducer: initReducer,
    devTools: true,
    enhancers: [createTableEnhancer],
    middleware: (gDM) => gDM({
        serializableCheck: false
    }).concat(
        accountTransactionApi.middleware,
        groupTransactionApi.middleware,
        authApi.middleware,
        customerApi.middleware,
        financeApi.middleware,
        groupSymbolApi.middleware,
        symbolApi.middleware,
        ibApi.middleware,
        masterApi.middleware,
        settingBankApi.middleware,
        settingCurrencyApi.middleware,
        verifyKycApi.middleware,
        paramApi.middleware,
        orderApi.middleware,
        treeIbApi.middleware
    ),
});

export const store = makeStore();
