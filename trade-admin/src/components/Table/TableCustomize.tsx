import React, {cloneElement, HTMLAttributes, useMemo} from 'react';
import {useSelector} from "react-redux";
import {baseSlice} from "@/services/reducers/base/baseReducer";
import {generatePagination} from "@/utils/help";
import {useAppDispatch} from "@/store";
import {
    getCoreRowModel,
    getExpandedRowModel,
    getSortedRowModel,
    SortingState,
    useReactTable
} from "@tanstack/react-table";
import get from "lodash.get";
import {easyDocuments} from "@/UI/EasyTable/core/easyConfig";
import {ReactFCWithChildren} from "@/utils/types";

const TableCustomize: ReactFCWithChildren<{
    columns: any,
    height?: number,
    children: any,
    api: any,
    body?: any,
    options?: any,
    isFooter?: boolean,
} & HTMLAttributes<HTMLDivElement>> = ({
                                           children,
                                           api,
                                           body = {},
                                           columns = {},
                                           options = {},
                                           isFooter = true,
                                           height = 500,
                                           ...props
                                       }) => {
    const state = useSelector((state: any) => state[baseSlice.name] || baseSlice.getInitialState());
    const {
        size,
        total,
        page
    } = useMemo(() => state[`${api.name}_pagination`] ? state[`${api.name}_pagination`] : state[`pagination`], [state]);
    const pages = useMemo(() => generatePagination(total, size), [total, size]);
    const [sorting, setSorting] = React.useState<SortingState>([]);
    const {data = [], isFetching} = api.useQuery({
        page, size, ...body
    }, options);
    const myData = useMemo(() => get(data, 'list') || get(data, 'children') || (data?.length > 0 ? data : []), [data]);
    const table = useReactTable({
        data: myData,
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
    const dispatch = useAppDispatch();
    const handleChangePage = (item: any) => {
        dispatch(baseSlice.actions.changePage({name: api.name, value: item.index}));
    };

    return (
        <div style={{height}} className={`table-customer`} {...props}  >
            <div>
                {
                    children.length > 1 && <div className={"h-[50px] p-1"}>
                        {children[0] ? children[0] : <div></div>}
                    </div>
                }
                <div className={""}>
                    {((children.length > 1 || children) && !isFetching) ? cloneElement(children[1] ? children[1] : children, {table}) : null}
                    {
                        ((!isFetching && myData.length === 0) && (
                            <div className={`img--empty`}>
                                <img
                                    width={500}
                                    src={easyDocuments.url.empty}
                                    alt="empty"/>
                            </div>
                        ))
                    }
                    {
                        isFetching && (
                            <div className={"img--loading"}>
                                <img
                                    src={easyDocuments.url.loading}
                                    alt="loading"/>
                            </div>
                        )
                    }
                </div>
            </div>
            {isFooter && (
                <div className={"table-footer"}>
                    <ul className={"flex space-x-2"}>
                        {pages.length > 1 && pages.map((item, index) => {
                            return (
                                <li role={"button"} key={index}>
                                    <button onClick={() => handleChangePage(item)} disabled={isFetching}
                                            className={page === index ? "text-primary" : ""}>
                                        {`${item.text}`}
                                    </button>
                                </li>
                            )
                        })}
                    </ul>
                </div>
            )}
        </div>
    );
};

export default TableCustomize;
