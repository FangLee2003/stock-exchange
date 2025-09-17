import {createSlice,} from '@reduxjs/toolkit'
import {ITableInitialState} from "@/types/ITable";
import {isEmpty} from "@firebase/util";

export const tableInitialState: ITableInitialState = {
    entities: [],
    status: {
        isLoading: false,
        isSuccess: false,
        isError: false,
        isFetching: false,
    },
    pagination: {
        page: 0,
        size: 10,
        total: 0
    }
};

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
            state.pagination = {
                ...state.pagination,
                page: action.payload
            }
        }
    },
    extraReducers: builder => {
        builder.addMatcher((value) => value, (state: ITableInitialState, action: any) => {
            console.log()
            if (!isEmpty(action.payload) && action.payload.hasOwnProperty('list')) {
                state.pagination = {
                    ...state.pagination,
                    size: action.payload.size,
                    total: action.payload.total,
                }
            }else{
                if(action.meta?.requestStatus ==="fulfilled"&& !action.payload.hasOwnProperty('size')){
                    state.pagination = {
                        page: 0,
                        size: 10,
                        total: 0
                    }
                }
            }
        })
    }
});

