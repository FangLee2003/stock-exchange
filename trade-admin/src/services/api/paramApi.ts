import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const paramApi = createApi({
    reducerPath: 'paramApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-tcmarket-param`,
                method: "GET",
            },
            tagType: "Param",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-detail-by-id-tcmarket-param`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "Param",
        })),
        getKeyValue: builder.query(makeEndpoint({
            args: {
                url: `get-value-tcmarket-param`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}`
                }
            },
            tagType: "Param",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `update-tcmarket-param`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Param",
        })),
        add: builder.mutation(makeEndpoint({
            args: {
                url: "add-tcmarket-param",
                method: "POST",
            },
            isInvalidatesTags: true,
            tagType: "Param",
        })),
    })
});
