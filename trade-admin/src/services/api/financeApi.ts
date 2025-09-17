import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const financeApi = createApi({
    reducerPath: 'financeApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-transaction-request`,
                method: "GET",
            },
            tagType: "Finance",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-detail-transaction-request-by-id`,
                method: "GET",
            },
            tagType: "Finance",
            options: (params) => {
                return {
                    url: `${params.args.url}?transactionCode=${params.body}`
                }
            },
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `handler-transaction-request`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Finance",
        })),
        addDeposit: builder.mutation(makeEndpoint({
            args: {
                url: `create-deposit-by-admin`,
                method: "POST",
            },
            isInvalidatesTags: true,
            tagType: "Finance",
        })),
        addWithdraw: builder.mutation(makeEndpoint({
            args: {
                url: `create-withdrawal-by-admin`,
                method: "POST",
            },
            isInvalidatesTags: true,
            tagType: "Finance",
        })),
    }),
});
