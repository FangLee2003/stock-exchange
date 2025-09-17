import {Dispatch} from "react";
import {Slice} from "@reduxjs/toolkit";
import {Header, RowData} from "@tanstack/table-core";
import {Row} from "@tanstack/react-table";

export type IStatus = {
    isUninitialized?: boolean,
    isLoading?: boolean,
    isSuccess?: boolean,
    isError?: boolean,
    isFetching?: boolean,
    endpointName?: string,
    fulfilledTimeStamp?: number,
    originalArgs?: {
        endpoint: string,
        body: any,
    };
    requestId?: string,
    startedTimeStamp?: number,
    status?: string,
}

export type ITableInitialState = {
    entities: Array<any>,
    status: IStatus,
    pagination: {
        page: number,
        size: number,
        total: number
    },
}

export type ITableContext<T> = {
    state: ITableInitialState,
    currentPage: Array<any>,
    trigger: Dispatch<{
        payload: any,
        type: string
    }>,
    api: T,
    slice: Slice
}

export type ITableRowProps = {
    row: Row<any>,
    data?: any,
    children?: JSX.Element
}


export type ITableHeaderProps = {
    header: Header<RowData, any>,
    children?: JSX.Element
}
