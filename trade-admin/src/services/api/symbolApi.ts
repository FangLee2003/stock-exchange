import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";
import {current} from "@reduxjs/toolkit";


export const symbolApi = createApi({
    reducerPath: 'symbolApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query({
            ...makeEndpoint({
                args: {
                    url: `get-all-symbols`,
                    method: "GET",
                },
                tagType: "Symbol",
            }),
        }),
        getWithoutGroup: builder.query({
            ...makeEndpoint({
                args: {
                    url: `get-symbols-without-group`,
                    method: "GET",
                },
                tagType: "Symbol",
            }),
        }),
        getByGroupId: builder.query(makeEndpoint({
            args: {
                url: `get-symbols-by-id-group`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body.id}`
                }
            },
            tagType: "Symbol",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-symbol-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "Symbol",
        })),
        add: builder.mutation(makeEndpoint({
            args: {
                url: `add-symbols-to-group`,
                method: "POST"
            },
            isInvalidatesTags: true,
            tagType: "Symbol",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `update-symbol`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Symbol",
        })),
        remove: builder.mutation(makeEndpoint({
            args: {
                url: `delete-symbol`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Symbol",
        })),
        updateSpread: builder.mutation(makeEndpoint({
            args: {
                url: `update-spread-by-id-symbol`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Symbol",
        })),
    })
});
