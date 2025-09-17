import React, {useEffect, useMemo} from 'react'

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
import {IGroupSymbol, ISymbol} from "@/types/goTrade";
import useGoTradeApi from "@/hooks/useGoTradeApi";
import {ReactFCWithChildren} from "@/types";
import get from "lodash.get";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import BoxForm from "@/components/BoxForm";
import * as yup from "yup";
import useGetStore from "@/hooks/useGetStore";
import {changeSymbol, selectAccount, selectSymbol} from "@/services/reducers/tradeReducer";
import isEmpty from 'lodash.isempty'
import SearchSymbolTable from "@/components/GoTrade/tables/SearchSymbolTable";
import {useTabContext} from "@/UI/Tab/ReactTab";
import groupBy from 'lodash.groupby'
import {defaultOrderValue} from "@/config/constant";
import useMarketData from "@/hooks/useMarketData";
const Body = withRow(({row}) => {
    const {setValue, values} = useFormService();
    const isExpanded = useMemo(() => get(values, 'groupId') === row.id, [values]);
    const onChangeRow = () => {
        setValue("groupId", !isExpanded ? row.id : '')
    }
    return (
        <React.Fragment>
            <tr style={{cursor: "pointer"}} onClick={onChangeRow} key={row.id}>
                <td colSpan={row.getVisibleCells().length} key={row.id}>
                    <div className={"pl-1 "}>
                        <i className={`bi ${row.getIsExpanded() ? 'bi-caret-down' : 'bi-caret-right'} mr-2`}></i>
                        {row.original.group}
                    </div>
                </td>
            </tr>
            {(isExpanded && row.original.listSymbol) && (
                <tr>
                    <td colSpan={row.getVisibleCells().length} style={{padding: 0}}>
                        <MarketTable item={row.original.listSymbol}/>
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

const AssetClassTable: ReactFCWithChildren<any> = () => {
    const {translate,dispatch} = useService();
    const {getAllSymbol} = useGoTradeApi();
    const transId = useGetStore(selectAccount);
    const infoSymbol = useGetStore(selectSymbol);
    // @ts-ignore
    const {data: {id, search}} = useTabContext();
    const {data = {list:[]}} = getAllSymbol.useQuery({accountTransactionId: transId}, {skip: !transId});
    const [sorting, setSorting] = React.useState<SortingState>([]);
    const columns = React.useMemo<ColumnDef<IGroupSymbol>[]>(
        () => [
            {
                accessorKey: 'group',
                cell: info => info.getValue(),
                header: () => <span>{translate.form("symbol")}</span>,
            },
            {
                id: 'price',
                header: () => <span>{translate.form("price")}</span>,
                size: 90
            },
            {
                id: 'spread',
                header: () => <span>{translate.form("spread")}</span>,
            },
            {
                id: 'chp',
                header: () => <span>{translate.form("change")}</span>,
            },
        ],
        []
    );
    const dataToMapSymbol = useMemo(()=>{
        const chainData = groupBy(data.list,'group');
        let newData:any = [];
        Object.keys(groupBy(data.list,'group')).map((item:string)=>{
            newData.push({
                listSymbol:chainData[item],
                group: item
            })
        })
        return newData;
    },[data]);

    const table = useReactTable({
        data: dataToMapSymbol || [],
        columns,
        state: {
            sorting,
        },
        enableRowSelection: (row) => false,
        onSortingChange: setSorting,
        getCoreRowModel: getCoreRowModel(),
        getSortedRowModel: getSortedRowModel(),
        getExpandedRowModel: getExpandedRowModel(),
        getRowCanExpand: (row) => {
            return true;
        },
    });

    const schema = yup.object().shape({
        item: yup.object(),
        value: yup.number(),
    });

    useEffect(() => {
        if (!infoSymbol?.id && !isEmpty(data.list)) {
            dispatch(changeSymbol(data.list[0]));
        };
    }, [data.list]);
    return (
        <React.Fragment>
            {isEmpty(search) ? (
                <BoxForm schema={schema} defaultValue={defaultOrderValue}>
                    <EasyTable className={"asset-table"} table={table}>
                        <Header/>
                        <Body/>
                    </EasyTable>
                </BoxForm>
            ) : (
                <SearchSymbolTable/>
            )}
        </React.Fragment>
    );
}
export default AssetClassTable;
