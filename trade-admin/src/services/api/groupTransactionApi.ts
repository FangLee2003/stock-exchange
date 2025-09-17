import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const groupTransactionApi = createApi({
    reducerPath: 'groupTransactionApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-transaction-group`,
                method: "GET",
            },
            tagType: "GroupTransaction",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-transaction-group-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "GroupTransaction",
        })),
        add: builder.mutation(makeEndpoint({
            args: {
                url: `add-group`,
                method: "POST"
            },
            isInvalidatesTags: true,
            tagType: "GroupTransaction",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `update-group`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "GroupTransaction",
        })),
        remove: builder.mutation(makeEndpoint({
            args: {
                url: `delete-group`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "GroupTransaction",
        })),
        revert: builder.mutation(makeEndpoint({
            args: {
                url: `revert-group`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "GroupTransaction",
        })),
    })
})