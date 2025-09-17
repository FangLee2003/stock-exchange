import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const customerApi = createApi({
    reducerPath: 'customerApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({
        get: builder.query(makeEndpoint({
            args: {
                url: `get-list-customer`,
                method: "GET",
            },
            tagType: "Customer",
        })),
        getByEmail: builder.mutation(makeEndpoint({
            args: {
                url: `search-customer-by-email`,
                method: "GET",
            },
            tagType: "Customer",
            isInvalidatesTags: true,
        })),
        add: builder.mutation(makeEndpoint({
            args: {
                url: `create-customer`,
                method: "POST",
            },
            isInvalidatesTags: true,
            tagType: "Customer",
        })),
        update: builder.mutation(makeEndpoint({
            args: {
                url: `edit-customer`,
                method: "POST",
            },
            isInvalidatesTags: true,
            tagType: "Customer",
        })),
        lock: builder.mutation(makeEndpoint({
            args: {
                url: `lock-account`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Customer",
        })),
        changePassword: builder.mutation(makeEndpoint({
            args: {
                url: `change-password-customer`,
                method: "PUT",
            },
            isInvalidatesTags: true,
            tagType: "Customer",
        })),
    })
});
