import {configureStore} from "@reduxjs/toolkit";
import {userSlice} from "@/services/reducers/userReducer";
import {accountSlice} from "@/services/reducers/accountReducer";
import {baseSlice} from "@/services/reducers/base/baseReducer";
import {authApi} from "@/services/api/authApi";
import {accountApi} from "@/services/api/accountApi";
import {userApi} from "@/services/api/userApi";
import {contactUsApi} from "@/services/api/contactUsApi";
import {goTradeApi} from "@/services/api/goTradeApi";
import {tableApi} from "@/services/api/tableApi";
import {treeIbApi} from "@/services/api/treeIbApi";
import {tradeSlice} from "@/services/reducers/tradeReducer";
import {copyTradingApi} from "@/services/api/copyTradingApi";

export const makeStore = () => configureStore({
    // @ts-ignore
    reducer: {
        [tradeSlice.name]: tradeSlice.reducer,
        [userSlice.name]: userSlice.reducer,
        [accountSlice.name]: accountSlice.reducer,
        [authApi.reducerPath]: authApi.reducer,
        [accountApi.reducerPath]: accountApi.reducer,
        [userApi.reducerPath]: userApi.reducer,
        [contactUsApi.reducerPath]: contactUsApi.reducer,
        [goTradeApi.reducerPath]: goTradeApi.reducer,
        [tableApi.reducerPath]: tableApi.reducer,
        [treeIbApi.reducerPath]: treeIbApi.reducer,
        [copyTradingApi.reducerPath]: copyTradingApi.reducer,
        [baseSlice.name]: baseSlice.reducer,
    },
    devTools: true,
    // enhancers: [createEnhancer],
    // @ts-ignore
    middleware: (gDM) => gDM({
        serializableCheck: false
    }).concat(
        authApi.middleware,
        accountApi.middleware,
        userApi.middleware,
        contactUsApi.middleware,
        tableApi.middleware,
        goTradeApi.middleware,
        treeIbApi.middleware,
        copyTradingApi.middleware,
    ),
});
export const store = makeStore();
