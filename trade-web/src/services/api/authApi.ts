import {IForgotPasswordPayload, IGenericResponse, ILoginPayload, IRegisterPayload, IVerifyOTPPayload} from "src/types";
import {baseApi} from "@/services/api/base/baseApi";

export const authApi = baseApi.setup({
    reducerPath:"authApi",
}).injectEndpoints({
    endpoints: (builder) => ({
        register: builder.mutation<IGenericResponse<any>, IRegisterPayload>({
            query(data) {
                return {
                    url: 'user/register',
                    method: 'POST',
                    body: data,
                };
            },
        }),
        verifyOTP: builder.mutation<IGenericResponse<any>, IVerifyOTPPayload>({
            query(data) {
                return {
                    url: 'user/verify-otp',
                    method: 'POST',
                    body: data,
                };
            },
        }),
        // Update after api complete
        login: builder.mutation<IGenericResponse<any>,
            ILoginPayload>({
            query(data) {
                return {
                    url: 'user/authenticate',
                    method: 'POST',
                    body: data,
                };
            },
        }),

        resendOTP: builder.mutation<IGenericResponse<any>, {
            email: string
        }>({
            query(data) {
                return {
                    url: `user/resend-otp?email=${data.email}`,
                    method: 'POST',
                };
            },
        }),

        forgotPW: builder.mutation<IGenericResponse<any>, IForgotPasswordPayload>({
            query(data) {
                return {
                    url: `user/forgot-password?email=${data.email}`,
                    method: 'POST',
                    body: data,
                };
            },

        }),
    }),
});

export const {

} = authApi;
