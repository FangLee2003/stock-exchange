import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const groupSymbolApi = createApi({
    reducerPath: 'groupSymbolApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-group-symbol`,
                method: "GET",
            },
            tagType: "GroupSymbol",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-group-symbol-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "GroupSymbol",
        })),
        add: builder.mutation(makeEndpoint({
            args: {
                url: `add-group-symbol`,
                method: "POST"
            },
            isInvalidatesTags: true,
            tagType: "GroupSymbol",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `update-group-symbol`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "GroupSymbol",
        })),
        remove: builder.mutation(makeEndpoint({
            args: {
                url: `delete-group-symbol`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "GroupSymbol",
        })),
    })
});
