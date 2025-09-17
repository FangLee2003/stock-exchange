import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const ibApi = createApi({
    reducerPath: 'ibApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-request-ib`,
                method: "GET",
            },
            tagType: "IB",
        })),
        getById: builder.query(makeEndpoint({
            args: {
                url: `get-request-ib-by-id`,
                method: "GET",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?id=${params.body}`
                }
            },
            tagType: "IB",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `approve-request-ib`,
                method: "PUT",
            },
            // options: (params) => {
            //     return {
            //         url: `${params.args.url}?id=${params.body.id}&choice=${params.body.choice}`
            //     }
            // },
            isInvalidatesTags: true,
            tagType: "IB",
        })),
    })
});
