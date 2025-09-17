import React from 'react'
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import withRow from "@/UI/EasyTable/core/withRow";
import useKycApi from "@/hooks/useKycApi";
import useService from "@/hooks/useService";
import get from "lodash.get";
import Link from "@/UI/Link";
import {toast} from "react-toastify";
import {handleConfirm, handleConfirmWithForm} from "@/utils/help";
import {TextAreaField} from "@/Fields/TextAreaField";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const ActionKyc = withRow(({row}) => {
    const item = row.original;
    const {update, reject} = useKycApi();
    const {translate, callApi, router} = useService();
    const withAccept = async () => {
        let {notify, status} = await callApi(() => {
            return update.initiate({userProfileId: get(item, 'userProfiles.0.id')});
        });
        notify();
    }
    const handleAccept = () => handleConfirm(withAccept);

    const withReject = async (payload: any) => {
        if (payload.reason !== "") {
            let {notify, status} = await callApi(() => {
                return reject.initiate({userProfileId: get(item, 'userProfiles.0.id'), reason: payload.reason});
            });
            notify();
        }
        toast.warning(translate.notify("reasonMessage"));
    };

    const handleReject = () => handleConfirmWithForm(withReject,
        <TextAreaField
            rows={3}
            className={"focus:outline-none w-full border border-dark rounded-sm px-2 h-[100px]"}
            name="reason"
        />
    )
    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/verify-kyc/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-info-square-fill"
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

export default function VerifyKycTable({...props}: any) {
    const {getListUserEykc} = useKycApi();

    return (
        <ReactTable api={getListUserEykc} columns={columns().kyc}>
            <div>

            </div>
            <EasyTable className={"table w-full min-w-[900px]"} table={{}}>
                <TableHeader/>
                <TableBody>
                    <ActionKyc/>
                </TableBody>
            </EasyTable>
        </ReactTable>
    );
}
