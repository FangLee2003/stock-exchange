import {IGenericResponse, IRegisterPayload} from "src/types";
import {baseApi, tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {TagType, TypeMethod} from "@/types/enums";
import {URLS} from "@/config/endpoints";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const treeIbApi =createApi({
    reducerPath: 'treeIbApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    endpoints: (builder) => ({
        getLinkIb: builder.mutation<IGenericResponse<any>, any>({
            query() {
                return {
                    url: URLS.GetLinkIb,
                    method: TypeMethod.GET,
                };
            },
        }),
        getLinkClient: builder.mutation<IGenericResponse<any>, any>({
            query() {
                return {
                    url: URLS.GetLinkClient,
                    method: TypeMethod.GET,
                };
            },
        }),
        searchLinkIb: builder.query<IGenericResponse<any>, { requestEmail: string }>({
            ...makeEndpoint({
                args: {
                    url: `${URLS.SearchLinkIb}`,
                    method: TypeMethod.GET
                },
                tagType: TagType.TreeIb
            }),
            serializeQueryArgs: ({endpointName,queryArgs}: any) => {
                return queryArgs?.requestEmail ||endpointName;
            },
            forceRefetch({currentArg, previousArg}: any) {
                return currentArg?.requestEmail !== previousArg?.requestEmail;
            },
        }),
        verifyIb: builder.mutation<IGenericResponse<any>, { userId: string,userGenId:string }>({
            ...makeEndpoint({
                args: {
                    url: `${URLS.VerifyIb}`,
                    method: TypeMethod.GET
                },
                tagType: TagType.TreeIb,
                isInvalidatesTags: true,
            })
        }),
        requestIb: builder.mutation<IGenericResponse<any>, { userId: string,userGenId:string }>({
            ...makeEndpoint({
                args: {
                    url: `${URLS.RequestIb}`,
                    method: TypeMethod.PUT
                },
                tagType: TagType.RequestIb,
                isInvalidatesTags: true,
            })
        }),
        registerByIb: builder.mutation<IGenericResponse<any>, IRegisterPayload & {
            price: number,
            userIb: string,
            type: string
        }>({
            ...makeEndpoint({
                args: {
                    url: URLS.RegisterByIb,
                    method: TypeMethod.POST
                },
                isInvalidatesTags: true,
                tagType: TagType.TreeIb
            })
        }),
    })
});

