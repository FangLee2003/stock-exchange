// import {IGenericResponse, IRegisterPayload} from "src/utils/types";
import {tagTypes} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
// import {TagType, TypeMethod} from "@/utils/types/enums";
// import {URLS} from "@/config/endpoints";
import {createApi} from "@reduxjs/toolkit/dist/query/react";
import {baseQuery} from "@/services/api/base/baseQuery";

export const treeIbApi = createApi({
    reducerPath: 'treeIbApi',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    endpoints: (builder) => ({
        getListIbForClient: builder.query(makeEndpoint({
            args: {
                url: `get-list-ib-for-client`,
                method: "GET",
            },
            tagType: "TreeIb",
        })),
        getListIbForParent: builder.query(makeEndpoint({
            args: {
                url: "get-list-ib-parent",
                method: "GET",
            },
            tagType: "TreeIb",
        })),
        moveCaseIb: builder.mutation(makeEndpoint({
            args: {
                url: "move-case-ib",
                method: "PUT",
            },
            options: (params) => {
                return {
                    url: `${params.args.url}?clientId=${params.body.clientId}&parentId=${params.body.parentId}`
                }
            },
            isInvalidatesTags: true,
            tagType: "TreeIb",
        })),
        // searchLinkIb: builder.query<IGenericResponse<any>, { requestEmail: string }>({
        //     ...makeEndpoint({
        //         args: {
        //             url: `${URLS.SearchLinkIb}`,
        //             method: "GET"
        //         },
        //         tagType: TagType.TreeIb
        //     }),
        //     serializeQueryArgs: ({endpointName,queryArgs}: any) => {
        //         return queryArgs?.requestEmail ||endpointName;
        //     },
        //     forceRefetch({currentArg, previousArg}: any) {
        //         return currentArg?.requestEmail !== previousArg?.requestEmail;
        //     },
        // }),
        // verifyIb: builder.mutation<IGenericResponse<any>, { userId: string,userGenId:string }>({
        //     ...makeEndpoint({
        //         args: {
        //             url: `${URLS.VerifyIb}`,
        //             method: TypeMethod.GET
        //         },
        //         tagType: TagType.TreeIb,
        //         isInvalidatesTags: true,
        //     })
        // }),
        // registerByIb: builder.mutation<IGenericResponse<any>, IRegisterPayload & {
        //     price: number,
        //     userIb: string,
        //     type: string
        // }>({
        //     ...makeEndpoint({
        //         args: {
        //             url: URLS.RegisterByIb,
        //             method: TypeMethod.POST
        //         },
        //         isInvalidatesTags: true,
        //         tagType: TagType.TreeIb
        //     })
        // }),
    })
});

