import withHeader from "@/UI/EasyTable/core/withHeader";
import React from "react";
import useService from "@/hooks/useService";

const TableHeader = withHeader(({header, children}) => {
    const {translate} = useService();

    return (
        <React.Fragment>
            <th
                key={header.id}
                style={{width: header.getSize()}}
            >
                {header.isPlaceholder ? null : (
                    <div
                        className={"cursor-pointer"}
                        style={{width: header.getSize(), margin: "auto"}}
                    >
                        {translate.form(header.id)}
                    </div>
                )}
            </th>
            {children}
        </React.Fragment>
    )
});

export default TableHeader;