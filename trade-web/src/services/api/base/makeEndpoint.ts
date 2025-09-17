import {FetchArgs} from "@reduxjs/toolkit/dist/query/react";
import {tagTypes} from "@/services/api/base/baseApi";
import {isEmpty} from "@firebase/util";
import {TypeMethod} from "@/types/enums";
import set from "lodash.set";
import {ISymbol} from "@/types/goTrade";

type IMakeEndpoint = {
    args: FetchArgs,
    tagType?: (typeof tagTypes)[number],
    isInvalidatesTags?: boolean | "only",
    options?: (params: any) => void
}
export const makeEndpoint: ({args, tagType, options, isInvalidatesTags = false}: IMakeEndpoint) => any = ({
                                                                                                              args,
                                                                                                              tagType,
                                                                                                              options,
                                                                                                              isInvalidatesTags = false
                                                                                                          }: IMakeEndpoint) => {
    return {
        query(body: any) {
            const params = new URLSearchParams(body).toString();
            const convert: any = () => {
                const flex = options ? options({args, body}) : {};
                return {
                    ...args,
                    ...flex
                }
            };
            const option = convert();
            // @ts-ignore
            if (args.method?.toLowerCase() === TypeMethod.GET.toLowerCase()) {
                return {
                    ...option,
                    url: `${option.url}?${params}`,
                    method: "GET",
                };
            }
            return {
                ...option,
                body
            }
        },
        async transformResponse(result: any, meta: any, arg: any) {
            return await new Promise((resolve, reject) => {
                setTimeout(() => {
                    resolve((isInvalidatesTags === "only" || isInvalidatesTags === true) ? result : (result.data || []));
                }, 100);
            })
        },
        [isInvalidatesTags === true ? 'invalidatesTags' : 'providesTags']: (result: any, error: any, page: any) => {
            if (!isInvalidatesTags) {
                return (!isEmpty(result) && result?.list) ? [
                        ...
                            result.list.map(({id}: any) => ({type: tagType, id})), {
                            type: tagType,
                            id: 'PARTIAL-LIST'
                        },
                    ] :
                    [{type: tagType, id: 'PARTIAL-LIST'}]
            }
            return [
                {type: tagType, page},
                {type: tagType, id: 'PARTIAL-LIST'},
            ];
        },
        // @ts-ignore
        async onCacheEntryAdded(args, {updateCachedData, cacheDataLoaded, cacheEntryRemoved, dispatch, getState,}
        ) {
            try {
                if (args?.hasOwnProperty("accountTransactionId") && !args?.hasOwnProperty("id")) {
                    getState().trade?.stomp?.subscribe('/topic/messages', function (message: any) {
                        var content = JSON.parse(message.body).content;
                        try {
                            var newData = JSON.parse(content.replace("PriceMarket", "").replace(/&quot;/g, '"').replace(/(\w+)=/g, '"$1":')
                                .replace(/(\w+),\s?}/g, '"$1"}'));
                        } catch (e) {
                            newData = [];
                        }

                        updateCachedData((draft: any) => {
                            if (draft && draft.list?.length) {
                                draft.list.forEach((newItem: any, index: number) => {
                                    const existingIndex = newData.findIndex((item: any) => item.symbol === newItem.symbol);
                                    if (existingIndex !== -1) {
                                        draft.list[index] = {
                                            ...newItem, ...newData[existingIndex],
                                            ask: newData[existingIndex].bid + newItem?.spread
                                        };
                                        set(draft, `market.${newItem["exchange"]}-${newItem["symbol"]}`, {
                                            ...newData[existingIndex],
                                            ask: newData[existingIndex].bid + newItem?.spread
                                        });
                                    }
                                });
                            }
                        });
                    });
                }
                ;
            } catch {

            }
            await cacheEntryRemoved
        }
    }
}
