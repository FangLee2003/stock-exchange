import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const settingBankApi = createApi({
    reducerPath: 'settingBankApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => {
        return ({
            get: builder.query(makeEndpoint({
                args: {
                    url: "get-list-bank-account-admin",
                    method: "GET",
                },
                tagType: "SettingBank",
            })),
            getById: builder.query(makeEndpoint({
                args: {
                    url: `get-bank-account-admin-by-id`,
                    method: "GET",
                },
                options: (params) => {
                    return {
                        url: `${params.args.url}?id=${params.body}`
                    }
                },
                tagType: "SettingBank",
            })),
            addBank: builder.mutation(makeEndpoint({
                args: {
                    url: `add-bank-account-admin`,
                    method: "POST"
                },
                isInvalidatesTags: true,
                tagType: "SettingBank",
            })),
            addUsdt: builder.mutation(makeEndpoint({
                args: {
                    url: `add-usdt-account-admin`,
                    method: "POST"
                },
                isInvalidatesTags: true,
                tagType: "SettingUsdt",
            })),
            update: builder.mutation(makeEndpoint({
                args: {
                    url: `update-bank-or-usdt-account-admin`,
                    method: "PUT",
                },
                isInvalidatesTags: true,
                tagType: "SettingBank",
            })),
            remove: builder.mutation(makeEndpoint({
                args: {
                    url: `delete-bank-account-admin`,
                    method: "PUT",
                },
                isInvalidatesTags: true,
                tagType: "SettingBank",
            })),
        })
    }

})

