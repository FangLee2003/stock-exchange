import React from 'react';
import {Header, RowData, Table} from "@tanstack/table-core";
import {useVirtual} from "react-virtual";
import {Row} from "@tanstack/react-table";

interface ReactTable {
    table: Table<any>,
    header?: (item: Header<RowData, any>) => React.ReactNode,
    body?: (item: Row<any>) => React.ReactNode,
    virtual?: any,
    classNameTable: string,
}

const ReactTable: React.FC<React.PropsWithChildren<ReactTable>> = ({table, children, header, body, classNameTable, virtual = {}, ...props}) => {
    const {rows} = table.getRowModel();
    const tableContainerRef = React.useRef<HTMLDivElement>(null)

    const rowVirtualizer = useVirtual({
        parentRef: tableContainerRef,
        size: rows.length,
        overscan: 10,
        ...virtual
    })
    const {virtualItems: virtualRows, totalSize} = rowVirtualizer
    return (
        <div ref={tableContainerRef}>
            <table className={classNameTable}>
                {
                    header && <thead>
                    {table.getHeaderGroups().map(headerGroup => {
                        // eslint-disable-next-line react/jsx-key
                        return (
                            <tr key={headerGroup.id}>
                                {headerGroup.headers.map((item: any) => {
                                    return header ? header(item) : null;
                                })}
                            </tr>
                        )
                    })}
                    </thead>
                }
                <tbody>
                {body && virtualRows.map(virtualRow => {
                    const row = rows[virtualRow.index]
                    return body ? body(row) : null
                })}
                </tbody>
            </table>
        </div>
    );
};

export default ReactTable;