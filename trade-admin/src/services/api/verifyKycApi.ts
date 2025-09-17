import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const verifyKycApi = createApi({
    reducerPath: 'verifyKycApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => {
        return (
            {
                getListUserEykc: builder.query(makeEndpoint({
                    args: {
                        url: "get-list-user-ekyc",
                        method: "GET",
                    },
                    tagType: "VerifyKYC",
                    options: (params) => {
                        const param = new URLSearchParams(params.body).toString();
                        return {
                            url: `${params.args.url}/${param}`
                        }
                    },
                })),
                getUserById: builder.query(makeEndpoint({
                    args: {
                        url: `get-user-detail-by-id`,
                        method: "GET",
                    },
                    options: (params) => {
                        return {
                            url: `${params.args.url}/${params.body}`
                        }
                    },
                })),
                update: builder.mutation(makeEndpoint({
                    args: {
                        url: 'verify-ekyc',
                        method: 'POST'
                    },
                    isInvalidatesTags: true,
                    tagType: "VerifyKYC"
                })),
                reject: builder.mutation(makeEndpoint({
                    args: {
                        url: 'reject-ekyc',
                        method: 'POST'
                    },
                    isInvalidatesTags: true,
                    tagType: "VerifyKYC"
                })),
            }
        )
    }
});
