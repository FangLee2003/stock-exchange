import {FetchArgs} from "@reduxjs/toolkit/dist/query/react";
import {tagTypes} from "@/services/api/base/baseApi";
import {isEmpty} from "@firebase/util";
import isEqual from 'lodash.isequal';
import {current} from "@reduxjs/toolkit";

type IMakeEndpoint = {
    args: FetchArgs,
    tagType?: (typeof tagTypes)[number],
    isInvalidatesTags?: boolean,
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
            if (args.method?.toLowerCase() === 'get') {
                return {
                    url: `${option.url}?${params}`,
                    method: "GET",
                    ...(options ? option : {})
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
                    resolve(isInvalidatesTags ? result : (result.data || []));
                }, 100);
            })
        },
        ...(args.method?.toLowerCase() === 'get' ? {
            serializeQueryArgs: ({queryArgs}: any) => {
                return args.url + `_${typeof queryArgs !== 'symbol' ? new URLSearchParams(queryArgs).toString() : ""}`;
            },
            forceRefetch: ({currentArg, previousArg}: any) => {
                return !isEqual(currentArg, previousArg);
            },
        } : {}),
        [isInvalidatesTags ? 'invalidatesTags' : 'providesTags']: (result: any, error: any, page: any) => {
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
        async onCacheEntryAdded(args, {updateCachedData, cacheDataLoaded, cacheEntryRemoved, dispatch, getState}
        ) {
            try {
                if (args?.update === "symbol") {
                    getState().trade?.trading?.subscribe("/topic/messages", (message: any) => {
                        // console.log("Connect Symbol Topic Success");
                        var content = JSON.parse(message.body).content;
                        console.log(content)

                        updateCachedData((draft: any) => {
                            // console.log(current(draft))
                            try {
                                var newData = JSON.parse(content.replace("PriceMarket", "").replace(/&quot;/g, '"').replace(/(\w+)=/g, '"$1":')
                                    .replace(/(\w+),\s?}/g, '"$1"}'));
                                // console.log(newData)
                            } catch (e) {
                                newData = [];
                            }
                            if (draft?.length) {
                                draft.forEach((newItem: any, index: number) => {
                                    const existingIndex = newData.findIndex((item: any) => item.symbol === newItem.symbol);
                                    if (existingIndex !== -1) {
                                        draft[index] = {
                                            ...newItem, ...newData[existingIndex],
                                            ask: newData[existingIndex].bid + (newItem?.spread / (10 ** newItem?.spread.toString().length)),
                                            bid: newData[existingIndex].bid,
                                        };
                                    }
                                });
                            }
                        })
                    })
                    // @ts-ignore
                }
                if (args?.update === "order") {
                    getState().trade?.trading?.subscribe("/user/topic/private-messages", (message: any) => {
                        // console.log("Connect Order Topic Success");

                        var content = JSON.parse(message.body).content;
                        console.log(content)
                        updateCachedData((draft: any) => {
                            try {
                                if (content.includes("Order")) {
                                    // console.log(content)
                                    var newData = [JSON.parse(content.replace("Order", "").replace(/&quot;/g, '"')
                                        .replace(/&#39;/g, '"') // Thay thế dấu nháy đơn mã hóa thành dấu nháy đơn thông thường
                                        .replace(/(\w+)=/g, '"$1":') // Thêm dấu hai chấm sau mỗi tên thuộc tính
                                        .replace(/(\w+),\s?}/g, '"$1"}') // Thêm dấu ngoặc kép sau mỗi giá trị thuộc tính cuối cùng
                                    )]
                                }
                            } catch (e) {
                                var newData = [];
                            }
                            // console.log(current(draft.list))

                            if (draft?.list?.length) {
                                draft.list?.forEach((newItem: any, index: number) => {
                                    const existingIndex = newData.findIndex((item: any) => item.id === newItem.id);
                                    if (existingIndex !== -1) {
                                        // if (newData[existingIndex]?.id === "TC5177171041409789206940") {
                                            console.log(newData[existingIndex])
                                        // }
                                        draft.list[index] = {
                                            ...newItem, ...newData[existingIndex],
                                            volume: newData[existingIndex].volume,
                                            openPrice: newData[existingIndex].openPrice,
                                            stopLoss: newData[existingIndex].stopLoss,
                                            takeProfit: newData[existingIndex].takeProfit,
                                            swap: newData[existingIndex].swap,
                                            commission: newData[existingIndex].commission,
                                            profit: newData[existingIndex].profit,
                                        };
                                    }
                                });
                            }
                        })
                    })
                    // @ts-ignore
                }
            } catch {

            }
            await cacheEntryRemoved
        }
    }
}
