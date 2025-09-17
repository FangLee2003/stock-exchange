import React, {Children} from 'react';
import {ContextMenu, ContextMenuTrigger, MenuItem} from "react-contextmenu";

const TableAction = ({item, children, ...props}) => {
    return (
        <div>
            <ContextMenuTrigger id={item.id} holdToDisplay={0}>
                {children[0]}
            </ContextMenuTrigger>
            <ContextMenu id={item.id} className={"shadow-lg border rounded bg-white p-3 space-y-2 divide-y"}>
                <div {...props}>
                    {
                        Children.map(children[1].props.children, el => {
                            return (
                                <MenuItem data={item} {...el?.props} />
                            )
                        })
                    }
                </div>
            </ContextMenu>
        </div>
    );
};

export default TableAction;