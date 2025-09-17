import React, {useMemo} from 'react';
import Link from "@/UI/Link";
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import styles from "@/components/Table.module.scss";
import useAccountTransactionApi from "@/hooks/useAccountTransactionApi";
import useFormService from "@/hooks/useFormService";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {translate, callApi, router} = useService();

    const handleDeposit = async () => {
        router.push({
            pathname: `/account-transaction/add-deposit/${item?.id}`,
            query: {}
        })
    }
    const handleWithdraw = async () => {
        router.push({
            pathname: `/account-transaction/add-withdraw/${item?.id}`,
            query: {}
        })
    }
    const handleBonus = async () => {
        router.push({
            pathname: `/account-transaction/add-bonus/${item?.id}`,
            query: {}
        })
    }
    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/account-transaction/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square"
                       data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </div>
            </Link>
            {
                (item?.groupType !== "DEMO") && (
                    <>
                        <li onClick={handleDeposit} className={`text-xl text-secondary`}>
                            <i className="bi bi-box-arrow-in-down"
                               data-tooltip-id="deposit-tooltip"
                               data-tooltip-content={translate.form("deposit")}></i>
                            <Tooltip id="deposit-tooltip" className={`text-xs`}/>
                        </li>
                        <li onClick={handleWithdraw} className={`text-xl text-accent`}>
                            <i className="bi bi-box-arrow-up"
                               data-tooltip-id="withdraw-tooltip"
                               data-tooltip-content={translate.form("withdraw")}></i>
                            <Tooltip id="withdraw-tooltip" className={`text-xs`}/>
                        </li>
                        <li onClick={handleBonus} className={`text-xl text-yellow-500`}>
                            <i className="bi bi-coin"
                               data-tooltip-id="bonus-tooltip"
                               data-tooltip-content={translate.form("bonus")}></i>
                            <Tooltip id="bonus-tooltip" className={`text-xs`}/>
                        </li>
                    </>
                )
            }
        </ul>
    )
});

export default function AccountTransactionTable({...props}: any) {
    const {get} = useAccountTransactionApi();
    const {values} = useFormService();
    const {router, translate} = useService();
    const newData = useMemo(() => router.pathname === "/customer/[detail]" ? {
        currentData: values?.transactionAccounts || []
    } : {api: get}, [values]);
    return (
        <ReactTable {...newData} columns={columns().accountTransaction}>
            <div className={`flex gap-2`}>
                {router.pathname === "/verify-kyc/[detail]" ? null : (
                    <Link url={`/account-transaction/add`}>
                        <div className={`${styles["button--add"]}`}>
                            {translate.table("add")}
                        </div>
                    </Link>
                )}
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
