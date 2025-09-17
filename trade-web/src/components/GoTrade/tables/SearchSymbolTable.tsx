import React, {useMemo} from 'react'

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
import MarketTable from "@/components/GoTrade/tables/MarketTable";
import withHeader from "@/UI/EasyTable/core/withHeader";
import withRow from "@/UI/EasyTable/core/withRow";
import {IGroupSymbol} from "@/types/goTrade";
import useGoTradeApi from "@/hooks/useGoTradeApi";
import {ReactFCWithChildren} from "@/types";
import useGetStore from "@/hooks/useGetStore";
import {selectAccount} from "@/services/reducers/tradeReducer";
import useService from "@/hooks/useService";
import * as yup from "yup";
import BoxForm from "@/components/BoxForm";
import {useSelector} from "react-redux";
import {useTabContext} from "@/UI/Tab/ReactTab";
import isEmpty from "lodash.isempty";
import {defaultOrderValue} from "@/config/constant";

const Body = withRow(({row}) => {
    return (
        <React.Fragment>
            {(!isEmpty(row.original.listSymbol)) && (
                <tr>
                    <td colSpan={row.getVisibleCells().length} style={{padding: 0}}>
                        <MarketTable item={row.original.listSymbol} isShowLike={false}/>
                    </td>
                </tr>
            )}
        </React.Fragment>
    )
});

const Header = withHeader(({header}) => {
    return (
        <th
            key={header.id}
            style={{width: '25%'}}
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

const SearchSymbolTable: ReactFCWithChildren<any> = () => {
    const {translate} = useService();
    const transId = useGetStore(selectAccount);
    // @ts-ignore
    const {data: {id, search}} = useTabContext();
    const isFavourite = useMemo(() => parseFloat(id) === 1, [id]);
    const {getListSymbolFavourites, getAllSymbol} = useGoTradeApi();
    const selectCache:any = useMemo(
        () => isFavourite ? getListSymbolFavourites.select({accountTransactionId: transId}) : getAllSymbol.select({accountTransactionId: transId}),
        [id]
    );

    // @ts-ignore
    const {data } = useSelector(selectCache);

    const [sorting, setSorting] = React.useState<SortingState>([]);
    const columns = React.useMemo<ColumnDef<IGroupSymbol>[]>(
        () => [
            {
                accessorKey: 'symbol',
                cell: info => {
                    return (
                        <div className={"flex items-center mx-2 space-x-2"}>
                            <div>
                                {/*// @ts-ignore*/}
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
                cell: info => info.getValue(),
                header: () => <span>{translate.form("price")}</span>,
            },
            {
                accessorKey: 'spread',
                cell: info => info.getValue(),
                header: () => <span>{translate.form("spread")}</span>,
            },
            {
                accessorKey: 'chp',
                cell: info => info.getValue(),
                header: () => <span>{translate.form("change")}</span>,
            },
        ],
        []
    );

    const searchData = useMemo(() => {
        if(isFavourite){
            return data.filter((item: any) => item?.symbol.includes(search));
        }
        return data?.list.filter((item: any) => item?.symbol.includes(search));

    }, [search, isFavourite]);

    const table = useReactTable<any>({
        // @ts-ignore
        data: [{listSymbol: searchData}],
        columns,
        state: {
            sorting,
        },
        enableRowSelection: (row) => false,
        onSortingChange: setSorting,
        getCoreRowModel: getCoreRowModel(),
        getSortedRowModel: getSortedRowModel(),
        getExpandedRowModel: getExpandedRowModel(),
    });

    const schema = yup.object().shape({
        item: yup.object(),
        value: yup.number(),

    });

    return (
        <BoxForm schema={schema} defaultValue={defaultOrderValue}>
            <EasyTable className={"asset-table"} table={table} length={searchData?.length}>
                <Header/>
                <Body/>
            </EasyTable>
        </BoxForm>
    );
}
export default React.memo(SearchSymbolTable);
