import React from 'react';
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import useMasterApi from "@/hooks/useMasterApi";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import get from "lodash.get";
import Link from "@/UI/Link";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {update} = useMasterApi();
    const {translate, callApi, router} = useService();

    const withAccept = async () => {
        let {notify, status} = await callApi(() => {
            return update.initiate({id: get(item, 'id'), choice: "approve"});
        });
        notify();
    }

    const handleAccept = () => handleConfirm(withAccept);

    const withReject = async () => {
        let {notify, status} = await callApi(() => {
            return update.initiate({id: get(item, 'id'), choice: "cancel"});
        });
        notify();
    }

    const handleReject = () => handleConfirm(withReject)

    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/master/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square"
                       data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/></div>
            </Link>
            {item.status !== 'REJECT' && <>
                <li onClick={handleAccept} className={`text-xl text-secondary`}><i
                    className="bi bi-check-circle-fill" data-tooltip-id="accept-tooltip"
                    data-tooltip-content={translate.form("accept")}></i>
                    <Tooltip id="accept-tooltip" className={`text-xs`}/>
                </li>
                <div onClick={handleReject} className={`text-xl text-accent`}><i
                    className="bi bi-x-octagon-fill" data-tooltip-id="close-tooltip"
                    data-tooltip-content={translate.form("close")}></i>
                    <Tooltip id="close-tooltip" className={`text-xs`}/></div>
            </>}
        </ul>
    )
});
export default function VerifyMasterTable({...props}: any) {
    const {get} = useMasterApi();

    return (
        <ReactTable api={get} columns={columns().master}>
            <div>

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
