import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const masterApi = createApi({
    reducerPath: 'masterApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-request-master`,
                method: "GET",
            },
            tagType: "Master",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-request-master-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "Master",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `approve-master`,
                method: "PUT",
            },
            // options: (params) => {
            //     return {
            //         url: `${params.args.url}?id=${params.body.id}&choice=${params.body.choice}`
            //     }
            // },
            isInvalidatesTags: true,
            tagType: "Master",
        })),
    })
});
