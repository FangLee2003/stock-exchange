import {IGenericResponse} from "src/types";
import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {TagType, TypeMethod} from "@/types/enums";
import {URLS} from "@/config/endpoints";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";
import {makeEndpointTable} from "@/services/api/base/makeEndpointTable";

export const copyTradingApi = createApi({
    reducerPath: 'copyTrading',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    endpoints: (builder) => ({
        getListMaster: builder.query<IGenericResponse<any>, { page: number, size: number }>({
            ...makeEndpointTable({
                args: {
                    url: URLS.GetListMaster,
                    method: TypeMethod.GET,
                },
                tagType: TagType.CopyTrading,
                isTable: true
            }),
        }),
        searchMaster: builder.query<IGenericResponse<any>, { input: string, page: number, size: number }>({
            ...makeEndpoint({
                args: {
                    url: URLS.SearchMaster,
                    method: TypeMethod.GET
                },
                tagType: TagType.CopyTrading
            }),
            serializeQueryArgs: ({endpointName, queryArgs}: any) => {
                return queryArgs?.emailOrTransactionAccount || endpointName;
            },
            forceRefetch({currentArg, previousArg}: any) {
                return currentArg?.emailOrTransactionAccount !== previousArg?.emailOrTransactionAccount;
            },
        }),

        getInfoMaster: builder.query<IGenericResponse<any>, { accountTransactionId: string }>({
            ...makeEndpoint({
                args: {
                    // url: `${URLS.GetInfoMaster}?accountTransactionId=${accountTransactionId}`,
                    url: URLS.GetInfoMaster,
                    method: TypeMethod.GET
                },
                tagType: TagType.CopyTrading,
            }),
        }),
        requestMaster: builder.mutation<IGenericResponse<any>, { transTranId: string }>({
            ...makeEndpoint({
                args: {
                    url: URLS.RequestMaster,
                    method: TypeMethod.PUT
                },
                tagType: TagType.CopyTrading,
                isInvalidatesTags: "only",
            })
        }),
    })
});

