import {createSlice, isAnyOf,} from '@reduxjs/toolkit'
import {ITableInitialState} from "@/types/ITable";
import {accountApi} from "@/services/api/accountApi";
import set from "lodash.set";
import get from "lodash.get";
import {defaultPagination} from "@/config/constant";
import {copyTradingApi} from "@/services/api/copyTradingApi";

export const tableInitialState: ITableInitialState = {
    entities: [],
    status: {
        isLoading: false,
        isSuccess: false,
        isError: false,
        isFetching: false,
    },
    pagination: defaultPagination
};

//add many endpoints at here
const isGetSuccess = isAnyOf(
    accountApi.endpoints.getListPaymentHistory.matchFulfilled,
    accountApi.endpoints.getListOpenPosition.matchFulfilled,
    accountApi.endpoints.getListClosePosition.matchFulfilled,
    accountApi.endpoints.getListActivePosition.matchFulfilled,
    accountApi.endpoints.getListLedgers.matchFulfilled,
    copyTradingApi.endpoints.getListMaster.matchFulfilled,
);

export const baseSlice = createSlice({
    name: 'table',
    initialState: tableInitialState,
    reducers: {
        addMany: (state, action) => {
            state.entities = [...state.entities, action.payload.list];
        },
        removeMany: (state, action) => {
            state.entities = state.entities.filter((item: any) => !action.payload.includes(item.id))
        },
        updateMany: (state, action) => {
            action.payload.forEach((item: any) => {
                const index = state.entities.findLastIndex((el: any) => el.id === item.id);
                if (index > -1) {
                    state.entities[index] = item;
                }
            })
        },
        changePage: (state, action) => {
            if (action.payload.name) {
                set(state, `${action.payload.name}_pagination`, {
                    // @ts-ignore
                    ...get(state, `${action.payload}_pagination`),
                    page: action.payload.value
                })
            }
        },
        nextPage: (state, action) => {
            if (action.payload) {
                set(state, `${action.payload.name}_pagination`, {
                    // @ts-ignore
                    ...state[`${action.payload.name}_pagination`],
                    // @ts-ignore
                    page: state[`${action.payload.name}_pagination`].page + 1
                })
            }
        },
    },
    extraReducers: builder => {
        builder.addMatcher(isGetSuccess, (state: ITableInitialState, action: any) => {
            set(state, `${action.meta.arg.endpointName}_pagination`, {
                page: 0,
                // @ts-ignore
                ...get(state, `${action.meta.arg.endpointName}_pagination`),
                size: action.payload.size,
                total: action.payload.total,
            })
        })
    }
});


export const selectPagination = (name: string) => `table.${name}_pagination`
