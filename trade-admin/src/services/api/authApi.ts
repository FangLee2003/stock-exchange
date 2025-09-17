import {IForgotPasswordPayload, IGenericResponse, ILoginPayload} from "src/utils/types";
import {tagTypes} from "@/services/api/base/baseApi";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const authApi = createApi({
    reducerPath: 'authApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        login: builder.mutation<IGenericResponse<any>,
            ILoginPayload>({
            query(data) {
                var raw = JSON.stringify(data);
                return {
                    url: 'authenticate',
                    method: 'POST',
                    headers: {
                        "content-type": "application/json",
                        "accept": "*/*"
                    },
                    body: raw,
                };
            },
        }),

        forgotPW: builder.mutation<IGenericResponse<any>, IForgotPasswordPayload>({
            query(data) {
                return {
                    url: `forgot-password?email=${data.email}`,
                    method: 'POST',
                    body: data,
                };
            },
        }),

    })
});

export const {
    useLoginMutation,
    useForgotPWMutation,
} = authApi;