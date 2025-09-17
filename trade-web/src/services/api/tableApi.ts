import {baseApi} from "@/services/api/base/baseApi";

export const tableApi = baseApi.setup({
    reducerPath:"tableApi"
}).injectEndpoints({
    endpoints: (builder: any) => ({
        get: builder.query({
            query({endpoint, body}: any) {
                const params = new URLSearchParams(body).toString()
                return {
                    url: `${endpoint}?${params}`,
                    method: "GET",
                };
            },
            keepUnusedDataFor: 60,
            async transformResponse(result: any, meta: any, arg: any) {
                return await new Promise((resolve, reject) => {
                    setTimeout(() => {
                        resolve(result.data.data);
                    }, 1000)
                })
            },
        }),
        update: builder.mutation({
            query({endpoint, body}: any) {
                return {
                    url: `${endpoint}`,
                    body,
                    method: "PUT",
                };
            },
            invalidatesTags: (result: any, error: any, id: any) => [
                {type: 'Table', id},
                {type: 'Table', id: 'PARTIAL-LIST'},
            ],
        }),
        remove: builder.mutation({
            query({endpoint, body}: any) {
                return {
                    url: `${endpoint}`,
                    method: "DELETE",
                };
            },
        }),
        create: builder.mutation({
            query({endpoint, body}: any) {
                return {
                    url: `${endpoint}`,
                    body,
                    method: "POST",
                };
            },
        }),
    }),
});
