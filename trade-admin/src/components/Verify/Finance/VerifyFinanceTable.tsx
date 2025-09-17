import React from 'react';
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import useFinanceApi from "@/hooks/useFinanceApi";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import get from "lodash.get";
import Link from "@/UI/Link";
import {handleConfirm} from "@/utils/help";
import {useRouter} from "next/router";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {update} = useFinanceApi();
    const {callApi, router, translate} = useService();

    const withAccept = async () => {
        // Handle the confirmation action
        let {notify, status} = await callApi(() => {
            return update.initiate({transactionCode: get(item, 'transactionCode'), type: "approve"});
        });
        notify();
    };
    const withReject = async () => {
        let {notify, status} = await callApi(() => {
            return update.initiate({transactionCode: get(item, 'transactionCode'), type: "reject"});
        });
        notify();
    };
    const handleAccept = () => handleConfirm(withAccept);
    const handleReject = () => handleConfirm(withReject);

    return (
        <ul className={"flex space-x-4 justify-center"}>
            {item?.status === "REJECT" ?
                <>

                </> :
                <>
                    <Link url={`${router.pathname}/${item?.transactionCode}`} options={{shallow: true}}>
                        <div className={`text-xl text-primary`}>
                            <i className="bi bi-info-square-fill"
                               data-tooltip-id="edit-tooltip"
                               data-tooltip-content={translate.form("edit")}></i>
                            <Tooltip id="edit-tooltip" className={`text-xs`}/></div>
                    </Link>
                    <li onClick={handleAccept} className={`text-xl text-secondary`}><i
                        className="bi bi-check-circle-fill" data-tooltip-id="accept-tooltip"
                        data-tooltip-content={translate.form("accept")}></i>
                        <Tooltip id="accept-tooltip" className={`text-xs`}/>
                    </li>
                    <div onClick={handleReject} className={`text-xl text-accent`}><i
                        className="bi bi-x-octagon-fill" data-tooltip-id="close-tooltip"
                        data-tooltip-content={translate.form("close")}></i>
                        <Tooltip id="close-tooltip" className={`text-xs`}/></div>
                </>
            }
        </ul>
    )
});
export default function VerifyFinanceTable({...props}: any) {
    const {get} = useFinanceApi();
    const router = useRouter();
    const type = router.pathname.split("/").pop();

    return (
        <ReactTable api={get} body={{type: type?.toUpperCase(), size: 10}}
                    columns={columns().finance}>
            <div className={`flex`}>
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
