import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const orderApi = createApi({
    reducerPath: 'orderApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-trade-position`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?type=${params.body.type}&page=0&size=10`
                }
            },
            tagType: "Order",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-order-trade-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "Order",
        })),
        updateTransaction: builder.mutation(makeEndpoint({
            args: {
                url: `update-transaction-order`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Order",
        })),
        close: builder.mutation(makeEndpoint({
            args: {
                url: `update-close-order`,
                method: "PUT",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body.id}`
                }
            },
            isInvalidatesTags: true,
            tagType: "Order",
        })),
    })
})
