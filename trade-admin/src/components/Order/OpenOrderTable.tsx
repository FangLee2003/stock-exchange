import React from 'react';
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import get from "lodash.get";
import Link from "@/UI/Link";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import useOrderApi from "@/hooks/useOrderApi";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {close} = useOrderApi();
    const {callApi, router, translate} = useService();

    const accept = async () => {
        let {notify, status} = await callApi(() => {
            return close.initiate({id: get(item, 'id')})
        });
        notify();
    }

    const handleClose = () => handleConfirm(accept)
    return (
        <ul className={"flex space-x-4 justify-center"}>
            <>
                <Link url={`/order/${item?.id}`}>
                    <div className={`text-xl text-primary`}>
                        <i className="bi bi-info-square-fill" data-tooltip-id="edit-tooltip"
                           data-tooltip-content={translate.form("edit")}></i>
                        <Tooltip id="edit-tooltip" className={`text-xs`}/></div>
                </Link>
                <div onClick={handleClose} className={`text-xl text-accent`}><i
                    className="bi bi-x-octagon-fill" data-tooltip-id="close-tooltip"
                    data-tooltip-content={translate.form("close")}></i>
                    <Tooltip id="close-tooltip" className={`text-xs`}/>
                </div>
            </>
        </ul>
    )
});
export default function OpenOrderTable({...props}: any) {
    const {get} = useOrderApi();

    return (
        <ReactTable api={get}
                    body={{
                        type: "OPEN",
                        update: "order"
                    }}
                    columns={columns().openOrder}>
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
