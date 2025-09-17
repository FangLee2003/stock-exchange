import React, {useCallback, useContext, useEffect, useMemo, useState} from 'react'

import {
    Cell,
    ColumnDef,
    flexRender,
    getCoreRowModel,
    getSortedRowModel, Row,
    SortingState,
    useReactTable,
} from '@tanstack/react-table'
import withHeader from "@/UI/EasyTable/core/withHeader";
import withRow from "@/UI/EasyTable/core/withRow";
import EasyTable from "@/UI/EasyTable/EasyTable";
import useService from "@/hooks/useService";
import {baseSlice, selectPagination} from "@/services/reducers/base/baseReducer";
import useGetStore from "@/hooks/useGetStore";
import {ReactFCWithChildren} from "@/types";
import get from "lodash.get";
import {useInView} from "react-intersection-observer";
import CommandPopup from "@/components/GoTrade/CommandPopup";
import {IMatchCommandGoTrade, IOrderGoTrade, IOrderPosition, IOrderTable, ISymbol} from "@/types/goTrade";
import {changeOrder, selectAccount, selectLeverageCode, selectSymbol} from "@/services/reducers/tradeReducer";
import useScreen from "@/hooks/useScreen";
import {GoTradeContext} from "@/container/GoTrade/context";
import omit from "lodash.omit";
import {convertStringToFixed, convertTimestampToFormattedDate} from "@/utils/help";
import useFormService from "@/hooks/useFormService";

const Body = withRow(({row}) => {
    const {router, dispatch} = useService();
    const {isTable} = useScreen();
    const nextToPageDetail = useCallback(() => {
        if (isTable) {
            dispatch(changeOrder(row.original));
            router.push("/go-trade/order/detail");
        }
    },[isTable]);
    const {side, activationPrice, profit}: IOrderTable = row?.original;
    return (
        <React.Fragment>
            <tr key={row.id} onClick={nextToPageDetail}>
                {row.getVisibleCells().map((cell: Cell<any, any>) => {
                    if (!get(cell?.column.columnDef?.meta, 'isTable')) {
                        return null;
                    }
                    return (
                        <td key={cell.id}>
                            <React.Fragment>
                                {cell.id.includes("profit") ?
                                    <div
                                        className={`${profit < 0 ? "text-accent" : "text-secondary"}`}>{profit.toFixed(4)}</div> : (side.includes("LIMIT") && cell.id.includes("openPrice") ?
                                        (convertStringToFixed(activationPrice))
                                        : flexRender(
                                            cell.column.columnDef.cell,
                                            cell.getContext()
                                        ))}
                            </React.Fragment>
                        </td>
                    )
                })}
            </tr>
        </React.Fragment>
    )
});

const Header = withHeader(({header}) => {
    if (!get(header.column.columnDef?.meta, 'isTable')) {
        return null;
    }
    ;

    return (
        <th
            key={header.id}
            colSpan={header.colSpan}
            style={{width: header.getSize()}}
            className={"uppercase"}
        >
            {header.isPlaceholder ? null : (
                <div
                    {...{
                        className: header.column.getCanSort()
                            ? 'cursor-pointer select-none'
                            : '',
                        onClick: header.column.getToggleSortingHandler(),
                    }}
                >
                    {{
                        asc: '🔼',
                        desc: '🔽',
                    }[header.column.getIsSorted() as string] ?? null}
                    {flexRender(
                        header.column.columnDef.header,
                        header.getContext()
                    )}
                </div>
            )}
        </th>
    )
});
const CloseOrder =( {info }:any)=> {
    const [wait,setWait] = useState(false);
    const leverage = useGetStore(selectLeverageCode);
    const leverageConverted = useMemo(() => {
        let result = 0;
        if (leverage) {
            var parts = leverage.split(':');
            var numerator = parseFloat(parts[0]);
            var denominator = parseFloat(parts[1]);
            result = numerator / denominator;
        }
        ;
        return result;
    }, [leverage]);
    const {onSubmitPosition} = useContext(GoTradeContext);
    const onClosePosition = (info: any) => {
        const i = {
            ...omit(info, ['createdDate', 'updatedDate', 'transAcctId']),
            sideBefore: info.side,
            side: "CANCEL",
            leverage: leverageConverted,
            margin: 0.0,
            transId: info?.transAcctId || info?.transId,
            reason: "User",
            closeTime: Date.now()
        };
        onSubmitPosition(i);
    }
    const isHidden = info.row.original.side === IOrderGoTrade.CANCEL;
    const close = () => {
        setWait(true);
        onClosePosition(info.row.original);
    };
    return (
        <button className={`w-full ${isHidden ? "hidden" : ""}`} onClick={close}>
            <i className="bi bi-x-circle float-right cursor-pointer"></i>
        </button>
    );
}
const OrderTable: ReactFCWithChildren<{ type: any, api: any,params?:any }> = ({type, api,params={}}) => {
    const {translate} = useService();
    const [sorting, setSorting] = React.useState<SortingState>([]);
    const {isTable} = useScreen();
    const transId = useGetStore(selectAccount);
    const infoSymbol = useGetStore(selectSymbol);
    const {values} = useFormService();
    const [ref, inView] = useInView({
        skip: !transId,
    });
    const {dispatch} = useService();
    const base = baseSlice.getInitialState();
    const {page, size, total} = useGetStore(selectPagination(api.name), null, base.pagination);
    const show = useMemo(() => page < Math.ceil(total / size) - 1, [page, total, size]);
    const {data = []} = api.useQuery({
        transId: transId,
        ...(params.hasOwnProperty("time")?params:{}),
        ...(values["filterValue"]?{time:values["filterValue"]}:{}),
        type,
        page,
        size
    }, {skip: !transId || !size});

    const changePage = () => {
        dispatch(baseSlice.actions.nextPage({name: api.name}));
    }

    const columns = useMemo<ColumnDef<IOrderTable>[]>(
        () => [
            {
                accessorKey: 'id',
                header: () => <span>{translate.user('account.id')}</span>,
                meta: {
                    isTable: true
                }
            },
            {
                accessorKey: 'symbol',
                header: () => <span>{translate.user('account.symbol')}</span>,
                meta: {
                    isTable: true
                }
            },
            {
                accessorKey: type === IOrderPosition.CLOSE ? 'closeTime' : 'openTime',
                header: () =>
                    <span>{translate.account(type === IOrderPosition.CLOSE ? 'updatedDate' : 'createdDate')}</span>,
                cell: info => convertTimestampToFormattedDate(info.getValue()),
                meta: {
                    isTable: !isTable
                }
            },
            {
                accessorKey: 'side',
                header: () => <span>{translate.user('account.side')}</span>,
                cell: info => {
                    const {side, sideBefore = side} = info.row.original;
                    const sideOrBefore = type === IOrderPosition.CLOSE ? (sideBefore ? sideBefore : "") : side;
                    return (
                        <div>
                            <label
                                className={`${sideOrBefore.includes("BUY") ? "bg-secondary" : "bg-accent"} badge`}
                                style={{width: "max-content"}}>{sideOrBefore}</label>
                        </div>
                    )
                },
                meta: {
                    isTable: true
                }
            },
            {
                accessorKey: 'volume',
                header: () => <span>{translate.user('account.volume')}</span>,
                meta: {
                    isTable: true
                }
            },
            {
                accessorKey: type.includes(IOrderPosition.ACTIVE) ? 'activationPrice' : 'openPrice',
                cell: info => convertStringToFixed(info.getValue()),
                header: () =>
                    <span>{translate.account(type.includes(IOrderPosition.ACTIVE) ? 'activationPrice' : 'openPrice')}</span>,
                meta: {
                    isTable: !isTable
                }
            },
            {
                accessorKey: 'currentPrice',
                header: () => <span>{translate.user('account.currentPrice')}</span>,
                meta: {
                    isTable: !isTable
                }
            },
            {
                accessorKey: 'stopLoss',
                header: () => <span>{translate.user('account.stopLoss')}</span>,
                cell: info => {
                    return (
                        <div className={"flex space-x-1.5 items-center"}>
                            <CommandPopup row={{...info.row.original, type: IMatchCommandGoTrade.SL}}
                                          text={translate.user('account.stopLoss')}/>
                            <div>{`${info.getValue()}`}</div>
                        </div>
                    )
                },
                meta: {
                    isTable: !isTable
                }
            },
            {
                accessorKey: 'takeProfit',
                header: () => <span>{translate.user('account.takeProfit')}</span>,
                cell: info => {
                    return (
                        <div className={"flex space-x-1.5 items-center"}>
                            <CommandPopup row={{...info.row.original, type: IMatchCommandGoTrade.TP}}
                                          text={translate.user('account.takeProfit')}/>
                            <div>{`${info.getValue()}`}</div>
                        </div>
                    )
                },
                meta: {
                    isTable: !isTable
                }
            },
            {
                accessorKey: 'commission',
                cell: info => info.getValue(),
                header: () => <span>{translate.account('commission')}</span>,
                meta: {
                    isTable: !isTable
                }
            },
            {
                accessorKey: 'profit',
                cell: info => info.getValue(),
                header: () => <span>{translate.account('profit')}</span>,
                meta: {
                    isTable: true
                }
            },
            {
                accessorKey: 'reason',
                cell: info => info.getValue(),
                header: () => <span>{translate.account('reason')}</span>,
                meta: {
                    isTable: !isTable
                }
            },
            {
                accessorKey: 'close',
                cell: info => <CloseOrder info={info}/>,
                header: () => <span></span>,
                meta: {
                    isTable: !isTable
                }
            },
        ],
        [isTable, infoSymbol?.contractSize, type]
    );

    const myData = useMemo(() => get(data, 'list') || [], [data]);

    const table = useReactTable({
        data: myData,
        columns,
        state: {
            sorting,
        },
        onSortingChange: setSorting,
        getCoreRowModel: getCoreRowModel(),
        getSortedRowModel: getSortedRowModel(),
    });

    useEffect(() => {
        if (inView && transId) {
            changePage();
        }
    }, [inView]);

    return (
        <>
            <EasyTable className={"order_table"} table={table} length={myData.length}>
                <Header/>
                <Body/>
            </EasyTable>
            {(myData.length > 0 && show) && (
                <div ref={ref} style={{height: '20px'}}/>
            )}
        </>
    )
}

export default OrderTable;
