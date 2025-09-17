import {createSlice, isAnyOf} from '@reduxjs/toolkit';
import omit from "lodash.omit";
import get from "lodash.get";
import {typeBankAccount} from "@/types/enums";
import {authApi} from "@/services/api/authApi";
import {getProfile, updateProfile} from "@/services/api/userApi";
import {IUserBasic, IUserProfile} from "src/types";
import {HYDRATE} from "next-redux-wrapper";
import pick from "lodash.pick";
import {treeIbApi} from "@/services/api/treeIbApi";


interface IUserState {
    token: string | null;
    basic: IUserBasic | null;
    profile: IUserProfile | null;
}

const initialState: IUserState = {
    token: null,
    basic: null,
    profile: null,
};

export const userSlice = createSlice({
    initialState,
    name: 'user',
    reducers: {
        logout: () => initialState,
        setUserState: (state: any, action: any) => {
            return action.payload;
        },
        setCredentials: (state: any, action: {
            payload: {
                access_token: string
            }
        }) => {
            const {access_token} = action.payload;
            state.token = access_token;
        },
        setUserBasic: (state: any, action: any) => {
            state.basic = {
                ...state.basic,
                ...action.payload,
            }
        },
    },
    extraReducers: (builder) => {
        builder.addCase(HYDRATE, (state, action) => {
            return {
                ...state,
                // @ts-ignore
                ...action.payload.user,
            };
        });
        builder.addMatcher(isAnyOf(authApi.endpoints.login.matchFulfilled, authApi.endpoints.verifyOTP.matchFulfilled), (state: any, action: any) => {
            const {data} = action.payload;
            if (data !== null) {
                state.token = data.jwtToken;
            }
        });
        builder.addMatcher(isAnyOf(authApi.endpoints.register.matchFulfilled,treeIbApi.endpoints.registerByIb.matchFulfilled), (state: any, action: any) => {
            state.basic = {
                ...omit(action.payload.data, ['bankAccounts', 'userProfile'])
            };
        });
        builder.addMatcher(authApi.endpoints.forgotPW.matchFulfilled, (state: any, action: any) => {
            state.basic = {
                ...action.meta.arg.originalArgs
            };
        });
        builder.addMatcher(isAnyOf(getProfile.matchFulfilled, updateProfile.matchFulfilled), (state: any, action: any) => {
            const {data} = action.payload;
            return {
                ...state,
                ...pick(data, 'token'),
                basic: {
                    ...omit(data, ['bankAccounts', 'userProfiles', 'token'])
                },
                profile: {
                    name: data.name,
                    phone: data.phoneNumber,
                    ...(get(data, 'userProfile.0') || get(data, 'userProfile')),
                    bankAccountLists: get(data, 'bankAccounts') !== null ? get(data, 'bankAccounts').filter((item: any) => item.typeBankAccount === typeBankAccount.bank) : [],
                    usdtAccountLists: get(data, 'bankAccounts') !== null ? get(data, 'bankAccounts').filter((item: any) => item.typeBankAccount === typeBankAccount.usdt) : []
                },
            }
        });
    }
});

export default userSlice.reducer;

export const {setCredentials, setUserBasic, setUserState} = userSlice.actions;

export const selectCurrentToken = 'user.token'
export const selectUserBasic = 'user.basic';
export const selectUserProfile = 'user.profile';
export const selectAccountTransactions = 'user.basic.transactionAccounts';
