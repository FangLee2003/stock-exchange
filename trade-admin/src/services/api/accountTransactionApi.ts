import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const accountTransactionApi = createApi({
    reducerPath: 'accountTransactionApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: "get-list-account-transaction",
                method: "GET",
            },
            tagType: "AccountTransaction",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-account-transaction-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "AccountTransaction",
        })),
        getLeverage: builder.query(makeEndpoint({
            args: {
                url: "get-leverage-code",
                method: "GET",
            },
            tagType: "AccountTransaction",
        })),
        add: builder.mutation(makeEndpoint({
            args: {
                url: `add-account-transaction-by-id`,
                method: "POST"
            },
            isInvalidatesTags: true,
            tagType: "AccountTransaction",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `update-account-transaction`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "AccountTransaction",
        })),
        remove: builder.mutation(makeEndpoint({
            args: {
                url: `delete-account-transaction`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "AccountTransaction",
        })),
        addBonus: builder.mutation(makeEndpoint({
            args: {
                url: `create-transaction-bonus`,
                method: "POST",
            },
            isInvalidatesTags: true,
            tagType: "AccountTransaction",
        })),
    })
})