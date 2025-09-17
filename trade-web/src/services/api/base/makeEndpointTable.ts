import {FetchArgs} from "@reduxjs/toolkit/dist/query/react";
import {tagTypes} from "@/services/api/base/baseApi";
import {isEmpty} from "@firebase/util";
import {TypeMethod} from "@/types/enums";
import {changeAccountTransaction, changeOrder, changeSubscribed} from "@/services/reducers/tradeReducer";
import {defaultPagination} from "@/config/constant";
import {IOrderGoTrade, IOrderPosition} from "@/types/goTrade";
import {accountApi} from "@/services/api/accountApi";
import {sortOrder} from "@/utils/help";

type IMakeEndpoint = {
    args: FetchArgs,
    tagType?: (typeof tagTypes)[number],
    isTable?: boolean,
    isInvalidatesTags?: boolean,
    options?: (params: any) => void
}
export const makeEndpointTable: ({
                                     args,
                                     tagType,
                                     options,
                                     isInvalidatesTags,
                                     isTable
                                 }: IMakeEndpoint) => any = ({
                                                                 args,
                                                                 tagType,
                                                                 options,
                                                                 isInvalidatesTags = false,
                                                                 isTable = false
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
        ...(isTable ? {
            serializeQueryArgs: ({endpointName, queryArgs, ...rest}: any) => {
                return ((endpointName.includes("Position") || endpointName.includes("History")) && queryArgs?.transId) ? `${endpointName}_${queryArgs?.transId}` : endpointName;
            },
            merge: (currentCache: any, newItems: any) => {
                if (!isEmpty(newItems?.list)) {
                    newItems?.list.forEach((item: any) => {
                        let check = currentCache.list.findIndex((el: any) => el.id === item.id);
                        if (check < 0) {
                            currentCache.list.push(item);
                        } else {
                            currentCache.list[check] = item;
                        }
                    })
                }
                ;
            },
            forceRefetch({currentArg, previousArg}: any) {
                return currentArg?.page - previousArg?.page === 1;
            },
        } : {}),
        async transformResponse(result: any, meta: any, arg: any) {
            return await new Promise((resolve, reject) => {
                const isOrder = meta?.url?.includes("acct/get-list-trade-position");
                const defautlData = {
                    ...defaultPagination,
                    list: [],
                    arg: arg
                }
                setTimeout(() => {
                    resolve(isInvalidatesTags ? result : (!isEmpty(result.data) ? {
                        ...result.data,
                        arg: arg
                    } : (isOrder ? defautlData : [])));
                }, 100);
            })
        },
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
                // @ts-ignore
                if (args?.hasOwnProperty("type") && args?.hasOwnProperty("transId")) {
                    if (!getState().trade.isSubscribed) {
                        dispatch(changeSubscribed(""));
                        await cacheDataLoaded;
                        getState().trade?.stomp?.subscribe('/user/topic/private-messages', function (message: any) {
                            try{
                                var content =JSON.parse(message.body).content;
                            }catch (e){
                                content = "";
                            }
                            if (content.includes("TotalBalance")) {
                                const data = JSON.parse(content.replace("TotalBalance", "").replace("Infinity", 0).replace(/&#39;/g, '"').replace(/(\w+)=/g, '"$1":')
                                    .replace(/(\w+),\s?}/g, '"$1"}'));
                                // console.log("Update Thông Tin Tran:",data);
                                dispatch(changeAccountTransaction(data));
                            };
                            if (content.includes("Order")) {
                                // console.log("Order",content);
                                let i = JSON.parse(content.replace("Order", "").replace(/&#39;/g, '"').replace(/(\w+)=/g, '"$1":')
                                    .replace(/(\w+),\s?}/g, '"$1"}'));
                                if (i.side === IOrderGoTrade.BUY || i.side === IOrderGoTrade.SELL || i.side === IOrderGoTrade.CANCEL) {
                                    dispatch(accountApi.util.updateQueryData('getListOpenPosition', {transId: i.transId}, (draft: any) => {
                                            const arg = draft?.arg;
                                            if (isEmpty(draft?.list)) {
                                                draft.list = [];
                                            };
                                            if (i.side === IOrderGoTrade.CANCEL && arg.type === IOrderPosition.OPEN && arg.transId === i.transId) {
                                                const removeIndex = draft.list.findIndex((item: any) => {
                                                    return item.id === i.id;
                                                });
                                                draft.list.splice(removeIndex, 1);
                                            } else {
                                                const updateIndex = draft.list.findIndex((item: any) => {
                                                    return item.id === i.id;
                                                });
                                                if (updateIndex > -1) {
                                                    // draft.list.splice(updateIndex, 1);
                                                    draft.list[updateIndex] = i;
                                                }else{
                                                    draft.list.unshift(i);
                                                }
                                                draft.list = sortOrder(draft.list);
                                            }
                                        })
                                    );
                                };

                                if (i.side.includes("LIMIT") || i.side === IOrderGoTrade.CANCEL) {
                                    dispatch(accountApi.util.updateQueryData('getListActivePosition', {transId: i.transId}, (draft: any) => {
                                            const arg = draft?.arg;
                                            if (isEmpty(draft?.list)) {
                                                draft.list = [];
                                            }
                                            if (i.side === IOrderGoTrade.CANCEL && arg.type === IOrderPosition.ACTIVE && arg.transId === i.transId) {
                                                const removeIndex = draft.list.findIndex((item: any) => {
                                                    return item.id === i.id;
                                                });
                                                draft.list.splice(removeIndex, 1);
                                            } else {
                                                const updateIndex = draft.list.findIndex((item: any) => {
                                                    return item.id === i.id;
                                                });
                                                if (updateIndex > -1) {
                                                    // draft.list.splice(updateIndex, 1);
                                                    draft.list[updateIndex] = i;
                                                }else{
                                                    draft.list.unshift(i);
                                                }
                                                draft.list = sortOrder(draft.list);
                                            }
                                        })
                                    );
                                };
                                if (i.side === IOrderGoTrade.CANCEL) {
                                    console.log(i.side);
                                    dispatch(accountApi.util.updateQueryData('getListClosePosition', {transId: i.transId}, (draft: any) => {
                                            const arg = draft?.arg;
                                            if (isEmpty(draft?.list)) {
                                                draft.list = [];
                                            };
                                            if (arg.type === IOrderPosition.CLOSE) {
                                                const updateIndex = draft.list.findIndex((item: any) => {
                                                    return item.id === i.id;
                                                });
                                                if (updateIndex === -1) {
                                                    draft.list.unshift(i);
                                                }
                                            }
                                        })
                                    );
                                }
                            };
                        });
                    }
                }
            } catch {

            }
            await cacheEntryRemoved
        }
    }
}
