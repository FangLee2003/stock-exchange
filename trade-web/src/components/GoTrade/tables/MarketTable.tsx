import React, {useEffect, useMemo, useState} from 'react'
import {
    ColumnDef,
    flexRender,
    getCoreRowModel,
    getExpandedRowModel,
    getSortedRowModel,
    SortingState,
    useReactTable,
} from '@tanstack/react-table'
import EasyTable from "@/UI/EasyTable/EasyTable";
import withHeader from "@/UI/EasyTable/core/withHeader";
import withRow from "@/UI/EasyTable/core/withRow";
import {ReactFCWithChildren} from "@/types";
import {IMarketData} from "@/types/goTrade";
import useGetStore from "@/hooks/useGetStore";
import {changeSymbol, selectSymbol} from "@/services/reducers/tradeReducer";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import get from "lodash.get";
import isEmpty from 'lodash.isempty'
import SelectIsFavourite from "@/components/GoTrade/SelectIsFavourite";
import DetailSymbolPopup from "@/components/GoTrade/DetailSymbolPopup";
import useScreen from "@/hooks/useScreen";
import {useRouter} from "next/router";
import BuySellComponent from "@/components/GoTrade/BuySellComponent";
import {convertPriceToFixed, convertStringToFixed} from "@/utils/help";

const Header = withHeader(({header}) => {
    return (
        <th
            key={header.id}
            colSpan={header.colSpan}
        >
            {header.isPlaceholder ? null : (
                <div
                >
                    {flexRender(
                        header.column.columnDef.header,
                        header.getContext()
                    )}
                </div>
            )}
        </th>
    )
});

const Body = withRow(({row}) => {
    const router = useRouter();
    const {isTable} = useScreen();
    const {setValue, values, handleSubmit, formState: {isSubmitting, errors}} = useFormService();
    const {dispatch} = useService();
    const [show, setShow] = useState(false);
    const infoSymbol = useGetStore(selectSymbol);
    const isExpanded = useMemo(() => show && !isTable, [isTable, show]);
    var patternBid = /(bid|\/)/g;
    var patternSpread = /(spread|\/)/g;

    const getHistory = () => {
        setShow((prevState: any) => !prevState);
        if (!isExpanded) {
            dispatch(changeSymbol(row.original));
            setValue("value", 0);
            if (isTable) {
                router.push("/go-trade/order");
            }
        };
    };

    useEffect(() => {
        if (get(infoSymbol, 'id') !== row.original?.id) {
            setShow(false);
        };
    }, [get(infoSymbol, 'id')]);

    useEffect(() => {
        if (get(infoSymbol, 'id') === row.original?.id) {
            dispatch(changeSymbol(row.original));
        }
        ;
    }, [row.original?.bid])

    return (
        <React.Fragment>
            <tr style={{cursor: "pointer", ...(isExpanded ? {borderBottom: 0} : {})}} onClick={getHistory}
                key={row.id}>
                {row.getVisibleCells().map(cell => {
                    const checkBid = isExpanded && patternBid.test(cell.id);
                    const checkSpread = isExpanded && patternSpread.test(cell.id);
                    if (checkSpread) return null;
                    return (
                        <td key={cell.id} {...(isExpanded ? {colSpan: checkBid ? 2 : (checkSpread ? 0 : 1)} : {})}>
                            {(!checkBid && !checkBid) ? flexRender(
                                cell.column.columnDef.cell,
                                cell.getContext()
                            ) : <div className={"w-full flex justify-center space-x-6"}>
                                <DetailSymbolPopup type={"info"}/>
                                <DetailSymbolPopup type={"newOrder"}/>
                            </div>}
                        </td>
                    )
                })}
            </tr>
            {(isExpanded) && (
                <tr>
                    <td colSpan={row.getVisibleCells().length} style={{padding: 0}}>
                        <BuySellComponent/>
                    </td>
                </tr>
            )}
        </React.Fragment>
    )
});

const MarketTable: ReactFCWithChildren<{ item?: IMarketData, isShowLike?: boolean }> = ({
                                                                                            item = [],
                                                                                            isShowLike = true
                                                                                        }) => {
    const {translate, dispatch, callApi} = useService();
    const [sorting, setSorting] = React.useState<SortingState>([])
    const {setValue} = useFormService();
    const infoSymbol = useGetStore(selectSymbol);

    const columns = React.useMemo<ColumnDef<any>[]>(
        () => [
            {
                accessorKey: 'symbol',
                cell: info => {
                    return (
                        <div className={"flex items-center mx-2 space-x-2"}>
                            <div>
                                <div dangerouslySetInnerHTML={{__html: info.row.original?.currencyLogoId}}/>
                            </div>
                            <div>{`${info.getValue()}`}</div>
                        </div>
                    )
                },
                header: () => <span>{translate.form("symbol")}</span>,
            },
            {
                accessorKey: 'bid',
                cell: info => convertPriceToFixed(info.row.original?.bid),
                header: () => <span>{translate.form("price")}</span>,
            },
            {
                accessorKey: 'spread',
                cell: info => info.getValue(),
                header: () => <span>{translate.form("spread")}</span>,
            },
            {
                accessorKey: 'chp',
                cell: info => {
                    return (
                        <div className={"flex items-center justify-center space-x-1"}>
                            <div>{convertStringToFixed(info.getValue())}</div>
                            <SelectIsFavourite isShowLike={isShowLike} row={info.row.original}/>
                        </div>
                    )
                },
                header: () => <span>{translate.form("change")}</span>,
            },
        ],
        []
    )

    const data = item;

    const table = useReactTable({
        data,
        columns,
        state: {
            sorting,
        },
        onSortingChange: setSorting,
        getCoreRowModel: getCoreRowModel(),
        getSortedRowModel: getSortedRowModel(),
        getExpandedRowModel: getExpandedRowModel(),
    });

    useEffect(() => {
        if (!infoSymbol?.id && !isEmpty(data)) {
            dispatch(changeSymbol(data[0]));
            setValue("value", 0);
        };
    }, [data]);

    return (
        <React.Fragment>
            {!isEmpty(data) && (
                <EasyTable className={"market_table"} table={table}>
                    <Header/>
                    <Body/>
                </EasyTable>
            )}
        </React.Fragment>
    )
}

export default MarketTable;
