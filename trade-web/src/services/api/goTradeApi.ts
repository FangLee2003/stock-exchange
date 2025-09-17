import {checkAccepts} from "@/utils/help";
import {IGroupSymbol, ISymbol} from "@/types/goTrade";
import {baseApi} from "@/services/api/base/baseApi";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";
import {TagType, TypeMethod} from "@/types/enums";
import {URLS} from "@/config/endpoints";
import {makeEndpointTable} from "@/services/api/base/makeEndpointTable";

export const BASE_TRADING_VIEW_SOCKET = process.env.BASE_TRADING_VIEW_SOCKET as string;
export const BASE_GO_TRADE_SOCKET = process.env.BASE_GO_TRADE_SOCKET as string;

export const goTradeApi = baseApi.setup({
    reducerPath: "goTradeApi"
}).injectEndpoints({
    endpoints: (builder) => ({
        getAllSymbol: builder.query<{list:Array<IGroupSymbol>}, any>({
            ...makeEndpoint({
                args: {
                    url: URLS.GetAllSymbol,
                    method: TypeMethod.GET,
                },
                tagType: TagType.GoTrade,
            }),
            serializeQueryArgs: ({endpointName, queryArgs}) => {
                return `${endpointName}-${queryArgs?.accountTransactionId}`;
            },
            transformResponse(result: any, meta: any, arg: any) {
                if (checkAccepts(result)) {
                    return {
                        list:result.data,
                        market:{},
                    };
                }else{
                    return {
                        list:[],
                        market:{},
                    };
                }
            }
        }),
        getGroupMapSymbol: builder.query<Array<IGroupSymbol>, any>({
            ...makeEndpoint({
                args: {
                    url: URLS.GetGroupMapSymbol,
                    method: TypeMethod.GET,
                },

                tagType: TagType.GoTrade,
            }),
            serializeQueryArgs: ({endpointName, queryArgs}) => {
                return `${endpointName}-${queryArgs?.accountTransactionId}`;
            },
        }),
        searchNameSymbol: builder.mutation<Array<IGroupSymbol>, { symbol: string }>({
            ...makeEndpoint({
                args: {
                    url: URLS.SearchNameSymbol,
                    method: TypeMethod.GET,
                },

                tagType: TagType.GoTrade
            })
        }),
        getListSymbolFavourites: builder.query<Array<IGroupSymbol>, any>({
            ...makeEndpoint({
                args: {
                    url: URLS.GetListSymbolFavourites,
                    method: TypeMethod.GET,
                },
                tagType: TagType.GoTrade,
            }),
            serializeQueryArgs: ({endpointName, queryArgs}) => {
                return endpointName + queryArgs?.accountTransactionId
            },
        }),
        addSymbolFavourites: builder.mutation<Array<IGroupSymbol>, { transId: string, symbolId: string }>({
            ...makeEndpoint({
                args: {
                    url: URLS.AddSymbolFavourites,
                    method: TypeMethod.POST,
                },
                isInvalidatesTags: true,
                tagType: TagType.GoTrade
            })
        }),
        removeSymbolFavourites: builder.mutation<Array<IGroupSymbol>, { transId: string, symbolId: string }>({
            ...makeEndpoint({
                args: {
                    url: URLS.RemoveSymbolFavourites,
                    method: TypeMethod.DELETE,
                },
                isInvalidatesTags: true,
                tagType: TagType.GoTrade
            })
        }),
    }),
});
