import React, {cloneElement, useEffect, useMemo, useState} from 'react';
import {ReactFCWithChildren} from "@/utils/types";
import {useSelector} from "react-redux";
import {baseSlice} from "@/services/reducers/base/baseReducer";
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
import ReactPaginate from "react-paginate";
import ResponsivePagination from "react-responsive-pagination";

function Items({currentItems}: any) {
    return (
        <div className="items">
            {currentItems && currentItems.map((item: any) => (
                <div>
                    <h3>Item #{item}</h3>
                </div>
            ))}
        </div>
    );
};

function PaginatedItems({itemsPerPage, total}: any) {
    const [currentItems, setCurrentItems] = useState(null);
    const [pageCount, setPageCount] = useState(0);
    const [itemOffset, setItemOffset] = useState(0);

    const dispatch = useAppDispatch();
    const handleChangePage = (event: any) => {
        const newOffset = event.selected * itemsPerPage % total;
        setItemOffset(newOffset);
        dispatch(baseSlice.actions.changePage(event.selected));
    };

    // @ts-ignore
    const items = [...Array(total).keys()];

    useEffect(() => {
        const endOffset = itemOffset + itemsPerPage;
        // @ts-ignore
        setCurrentItems(items.slice(itemOffset, endOffset));
        setPageCount(Math.ceil(total / itemsPerPage));
    }, [itemOffset, itemsPerPage, total]);

    return (
        <ReactPaginate
            nextLabel=">"
            onPageChange={handleChangePage}
            pageRangeDisplayed={3}
            marginPagesDisplayed={2}
            pageCount={pageCount}
            previousLabel="<"
            pageClassName="page-item"
            pageLinkClassName="page-link"
            previousClassName="page-item"
            previousLinkClassName="page-link"
            nextClassName="page-item"
            nextLinkClassName="page-link"
            breakLabel="..."
            breakClassName="page-item"
            breakLinkClassName="page-link"
            containerClassName="pagination"
            activeClassName="active"
            renderOnZeroPageCount={null}
        />
    );
}

const ReactTable: ReactFCWithChildren<{
    currentData?: Array<any>,
    api?: any,
    body?: any,
    options?: any,
    columns: any,
    height?: number,
    children: any
}> = ({children, api, body = {}, options = {}, columns = {}, height = 550, currentData}) => {
    const state = useSelector((state: any) => state[baseSlice.name] || baseSlice.getInitialState());
    const {pagination: {size, total, page},} = state;
    const [sorting, setSorting] = React.useState<SortingState>([]);
    const {data = [], isFetching} = currentData ?? api.useQuery({
        page,
        size,
        ...body
    }, options);

    const myData = currentData ? currentData : useMemo(() => get(data, 'list') || data || [], [get(data, 'list'), data]);
    const count = useMemo(() => Math.ceil(total / size), [total, size]);
    const [currentPage, setCurrentPage] = useState(1);
    const myColumns = useMemo(() => [
        {
            accessorKey: 'index',
            cell: (info: any) => {
                return info.row.index + 1;
            },
            size: 50,
            props: {
                className: "text-center"
            }
        },
        , ...columns
    ], [columns])
    const table = useReactTable({
        data: myData,
        columns: myColumns,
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

    const handleChangePage = (page: any) => {
        setCurrentPage(page);
        dispatch(baseSlice.actions.changePage(page - 1));
    };


    return (
        <div className={"table-customer"}>
            <div>
                {children.length > 1 && <div className={"tool-bar"}>
                    {children[0] ? cloneElement(children[0], {className: "h-[50px] p-2", ...children[0].props}) :
                        <div></div>}
                </div>}
                <div className={"overflow-auto"} style={{height: height - 100}}>
                    {(children.length > 1 && !isFetching) ? cloneElement(children[1], {table}) : null}
                    {
                        ((!isFetching && myData.length === 0) && (
                            <div className={"img--empty"}>
                                <img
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
            <div className={"table-footer"}>
                {/*<PaginatedItems itemsPerPage={size} total={total}/>*/}
                <ResponsivePagination
                    total={count}
                    current={currentPage}
                    onPageChange={handleChangePage}
                    extraClassName="justify-content-start"
                    maxWidth={400}
                />
            </div>
        </div>
    );
};

export default ReactTable;