import React from 'react';
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import Link from "@/UI/Link";
import useParamApi from "@/hooks/useParamApi";
import styles from "@/components/Table.module.scss";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {translate, callApi, router} = useService();
    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/param/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square"
                       data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </div>
            </Link>
        </ul>
    )
});
export default function ParamTable({...props}: any) {
    const {get} = useParamApi()
    const {translate} = useService();

    return (
        <ReactTable api={get} columns={columns().param}>
            <div className={`flex`}>
                <Link url={`/param/add`}>
                    <div className={`${styles["button--add"]}`}>
                        {translate.table('add')}
                    </div>
                </Link>
            </div>
            <EasyTable className={"table w-full min-w-[900px]"} table={{}}>
                <TableHeader/>
                <TableBody>
                    <Action/>
                </TableBody>
            </EasyTable>
        </ReactTable>
    );
}
