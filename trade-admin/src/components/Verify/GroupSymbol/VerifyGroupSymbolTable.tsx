import React from 'react';
import styles from '../../Table.module.scss'
import Link from "@/UI/Link";
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import useGroupSymbolApi from "@/hooks/useGroupSymbolApi";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import get from "lodash.get";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {remove} = useGroupSymbolApi();
    const {translate, callApi, router} = useService();

    const withRemove = async () => {
        let {notify, status} = await callApi(() => {
            return remove.initiate({id: get(item, 'id')});
        });
        notify();
    }

    const handleRemove =  () => handleConfirm(withRemove);

    const handleGroup = async () => {
        router.push({pathname: `/group-symbol/${item?.id}`, query: {groupSymbol: item?.id}},
            `/group-symbol/${item?.id}`)

    }
    return (
        <ul className={"flex space-x-2 justify-center"}>
            {!item?.deletedDate && <>
                <li onClick={handleGroup} className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square" data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </li>
                <li onClick={handleRemove} className={`text-xl text-accent`}>
                    <i className="bi bi-x-octagon-fill" data-tooltip-id="close-tooltip"
                       data-tooltip-content={translate.form("close")}></i>
                    <Tooltip id="close-tooltip" className={`text-xs`}/>
                </li>
            </>}
        </ul>
    )
});

export default function VerifyGroupSymbolTable({...props}: any) {
    const {get} = useGroupSymbolApi();

    return (
        <ReactTable api={get} columns={columns().groupSymbol}>
            <div className={`flex gap-2`}>
                <Link url={`/group-symbol/add`}>
                    <div className={`${styles["button--add"]}`}>
                        Add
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
