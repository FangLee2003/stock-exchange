import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const settingCurrencyApi = createApi({
    reducerPath: 'settingCurrencyApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-currency-admin`,
                method: "GET",
            },
            tagType: "SettingCurrency",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-currency-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "SettingCurrency",
        })),
        getExchangeRate: builder.query(makeEndpoint({
            args: {
                url: `get-currency`,
                method: "GET",
            },
            tagType: "SettingCurrency",
        })),
        add: builder.mutation(makeEndpoint({
            args: {
                url: `add-currency-admin`,
                method: "POST"
            },
            isInvalidatesTags: true,
            tagType: "SettingCurrency",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `update-currency-admin`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "SettingCurrency",
        })),
        remove: builder.mutation(makeEndpoint({
            args: {
                url: `delete-currency-admin`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "SettingCurrency",
        })),
    })
});