import withHeader from "@/UI/EasyTable/core/withHeader";
import {flexRender} from "@tanstack/react-table";
import React from "react";

const TableHeader = withHeader(({header, children}) => {
    return (
        <React.Fragment>
            <th
                key={header.id}
                style={{width: header.getSize()}}
            >
                {header.isPlaceholder ? null : (
                    <div
                        className={"cursor-pointer text-xs lg:text-base"}
                    >
                        {flexRender(
                            header.column.columnDef.header,
                            header.getContext()
                        )}
                    </div>
                )}
            </th>
            {children}
        </React.Fragment>
    )
});

export default TableHeader;
