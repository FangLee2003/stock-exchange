import {IGenericResponse} from "@/types";
import {baseApi} from "@/services/api/base/baseApi";

export const contactUsApi = baseApi.setup({
}).injectEndpoints({
    endpoints: (builder) => ({
        contactUs: builder.mutation<IGenericResponse<any>, any>({
            query(data) {
                return {
                    url: 'user/send-contact',
                    method: 'POST',
                    body: data,
                };
            },
        }),
    }),
});
