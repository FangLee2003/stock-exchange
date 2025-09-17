import {createSlice} from '@reduxjs/toolkit';

type IProps = {} & any;
let initialState: IProps = {
    trading: null, // sk
}


export const tradeSlice = createSlice({
    initialState,
    name: 'trade',
    reducers: {
        changeStomp: (state, action) => {
            state.trading = action.payload?.trading;
        },
    },
    extraReducers: (builder) => {

    }
});

export const {
    changeStomp,
} = tradeSlice.actions;

export const selectTrading = 'trade.trading';

