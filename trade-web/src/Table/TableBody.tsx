import withRow from "@/UI/EasyTable/core/withRow";
import React, {cloneElement} from "react";
import {flexRender} from "@tanstack/react-table";

const TableBody = withRow(({row, children}) => {
    return (
        <React.Fragment>
            <tr style={{cursor: "pointer"}} onClick={row.getToggleExpandedHandler()} key={row.id}>
                {row.getVisibleCells().map(cell => {
                    return (
                        <td key={cell.id} className={`text-xs lg:text-base`}>
                            {(cell.id.includes("action") && children) ? cloneElement(children, {row}) : flexRender(
                                cell.column.columnDef.cell,
                                cell.getContext()
                            )}
                        </td>
                    )
                })}
            </tr>
        </React.Fragment>
    )
});

export default TableBody;
