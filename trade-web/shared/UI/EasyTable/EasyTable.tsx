import React, {cloneElement, useCallback, useMemo, useRef} from 'react';
import {Table} from "@tanstack/table-core";
import {useVirtual} from "react-virtual";

interface ReactTable {
    children: JSX.Element | JSX.Element[] | any,
    table: Table<any> & any,
    length?: any,
    virtual?: any,
    className: string,
}

const EasyTable: React.FC<React.PropsWithChildren<ReactTable>> = ({
                                                                      table,
                                                                      children,
                                                                      className,
                                                                      length,
                                                                      virtual = {},
                                                                      ...props
                                                                  }) => {
    const rows = table.getRowModel().rows;
    const tableContainerRef = useRef<HTMLTableElement>(null)
    const rowVirtualizer = useVirtual({
        parentRef: tableContainerRef,
        size: rows.length,
        overscan: 10,
        estimateSize: useCallback(() => 10, [rows.length]),
        ...virtual
    });

    const {virtualItems: virtualRows, totalSize,} = rowVirtualizer;
    return (
        <div ref={tableContainerRef}>
            <table className={className} style={{height: virtualRows.length > 0 ? "auto" : 0}}>
                {
                    children[0] &&
                    <thead>
                    {table.getHeaderGroups().map((headerGroup: any) => {
                        return (
                            <tr key={headerGroup.id}>
                                {headerGroup.headers.map((item: any) => {
                                    return cloneElement(children[0], {header: item});
                                })}
                            </tr>
                        )
                    })}
                    </thead>
                }
                <tbody>
                {(children[1] && virtualRows.length > 0) && virtualRows.map(virtualRow => {
                    const row = rows[virtualRow.index];
                    return cloneElement(children[1], {row});
                })}
                </tbody>
            </table>
        </div>
    );
};

export default React.memo(EasyTable);
