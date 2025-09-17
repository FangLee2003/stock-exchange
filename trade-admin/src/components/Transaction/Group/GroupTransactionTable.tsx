import React from 'react';
import Link from "@/UI/Link";
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import styles from "@/components/Table.module.scss";
import useGroupTransactionApi from "@/hooks/useGroupTransactionApi";
import get from "lodash.get";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {columns} from "@/config/column";
import {onCancel} from "@/utils/notify";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {callApi, router, translate} = useService();
    const {remove} = useGroupTransactionApi();
    const onConfirmRemove = async () => {
        let {notify, status} = await callApi(() => {
            return remove.initiate({id: get(item, 'id')});
        });
        notify();
    }
    const handleRemove = () => handleConfirm(() => onConfirmRemove);

    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/group-transaction/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square"
                       data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </div>
            </Link>
            <div onClick={handleRemove} className={`text-xl text-accent`}>
                <i className="bi bi-x-octagon-fill" data-tooltip-id="remove-tooltip"
                   data-tooltip-content={translate.form("remove")}></i>
                <Tooltip id="remove-tooltip" className={`text-xs`}/>
            </div>
        </ul>
    )
});

export default function GroupTransactionTable({...props}: any) {
    const {translate} = useService();
    const {get} = useGroupTransactionApi();
    return (
        <ReactTable api={get} columns={columns().groupTransaction}>
            <div className={`flex gap-2`}>
                <Link url={`/group-transaction/add`}>
                    <div className={`${styles["button--add"]}`}>
                        {translate.table("add")}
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
};
