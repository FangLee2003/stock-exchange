import {createSlice} from '@reduxjs/toolkit';
import {authApi} from "@/services/api/authApi";


interface IUserState {
    token: string | null;
    basic: null | any;
    pathname?:string;
}

const initialState: IUserState = {
    token: null,
    basic: null,
    pathname:""
};

export const userSlice = createSlice({
    initialState,
    name: 'user',
    reducers: {
        changeRouter:(state: any, action)=>{
            state.pathname = action.payload
        },
        logout: () => initialState,
        setUserState: (state: any, action) => {
            return action.payload;
        },
        setCredentials: (state, action) => {
            const {access_token} = action.payload;
            state.token = access_token;
        },
        setUserBasic: (state, action) => {
            state.basic = {
                ...state.basic,
                ...action.payload,
            }
        },
    },
    extraReducers: (builder) => {
        builder.addMatcher(authApi.endpoints.login.matchFulfilled, (state: any, action: any) => {
            const {data} = action.payload;
            if (data !== null && data?.jwtToken) {
                state.token = data.jwtToken;
            }
        });
    }
});

export default userSlice.reducer;

export const {setCredentials, setUserBasic, setUserState,changeRouter} = userSlice.actions;

export const selectUserProfile = 'user.profile';
export const selectCurrentToken = 'user.token'
export const selectUserBasic = 'user.basic';
export const selectRouter = 'user.pathname';
