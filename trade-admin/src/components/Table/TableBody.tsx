import withRow from "@/UI/EasyTable/core/withRow";
import React, {cloneElement} from "react";
import {flexRender} from "@tanstack/react-table";
import get from "lodash.get";

const TableBody = withRow(({row, children}) => {
    return (
        <React.Fragment>
            <tr style={{cursor: "pointer"}} onClick={row.getToggleExpandedHandler()} key={row.id}>
                {row.getVisibleCells().map(cell => {
                    return (
                        <td key={cell.id}  {...(get(cell,'column.columnDef.props') || {})}>
                            {(cell.id.includes("actiones", 0) && children) ? cloneElement(children, {row}) : flexRender(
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