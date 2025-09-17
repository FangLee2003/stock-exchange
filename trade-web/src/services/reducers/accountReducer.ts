import {createSlice} from '@reduxjs/toolkit';
import {accountApi} from "@/services/api/accountApi";


interface IAccountState {
    groups: any,
}

const initialState: IAccountState = {
    groups: [],
};

export const accountSlice = createSlice({
    initialState,
    name: 'account',
    reducers: {
        setListGroup: (state: any, action: any) => {
            state.groups = [];
        }
    },
    extraReducers: builder => {
        builder.addMatcher(accountApi.endpoints.getListGroup.matchFulfilled, (state: any, action: any) => {
            state.groups = [...state.groups, ...action.payload];
        });
    }
});

export default accountSlice.reducer;

export const {setListGroup} = accountSlice.actions;
export const selectGroup = 'account.groups'
