import React from 'react';
import TableHeader from "@/components/Table/TableHeader";
import styles from '../Table.module.scss'
import withRow from "@/UI/EasyTable/core/withRow";
import Link from "@/UI/Link";
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableBody from "@/components/Table/TableBody";
import useCustomerApi from "@/hooks/useCustomerApi";
import {columns} from "@/config/column";
import useService from "@/hooks/useService";
import get from "lodash.get";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {translate, callApi, router} = useService();
    const {lock} = useCustomerApi();
    const withLock = async () => {
        let {notify, status} = await callApi(() => {
            return lock.initiate({email: get(item, 'email'), type: "LOCK"});
        });
        notify();
    }
    const withUnLock = async () => {
        let {notify, status} = await callApi(() => {
            return lock.initiate({email: get(item, 'email'), type: "OPEN"});
        });
        notify();
    }
    const handleLock = () => handleConfirm(withLock);
    const handleUnlock = () => handleConfirm(withUnLock);

    const handleChangePassword = async () => {
        router.push({
                pathname: `/customer/change-password/${item?.id}`,
                query: {}
            }
        )
    }
    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/customer/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square" data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </div>
            </Link>
            {item?.status === "OPEN" ?
                <li onClick={handleLock} className={`text-xl text-accent`}>
                    <i className="bi bi-lock-fill" data-tooltip-id="lock-tooltip"
                       data-tooltip-content={translate.form("lock")}></i>
                    <Tooltip id="lock-tooltip" className={`text-xs`}/>
                </li>
                :
                <li onClick={handleUnlock} className={`text-xl text-secondary`}>
                    <i className="bi bi-unlock-fill" data-tooltip-id="unlock-tooltip"
                       data-tooltip-content={translate.form("unlock")}></i>
                    <Tooltip id="unlock-tooltip" className={`text-xs`}/>
                </li>
            }
            <li onClick={handleChangePassword} className={`text-xl text-amber-500`}>
                <i className="bi bi-shield-lock" data-tooltip-id="changePassword-tooltip"
                   data-tooltip-content={translate.form("changePassword")}></i>
                <Tooltip id="changePassword-tooltip" className={`text-xs`}/>
            </li>
            {/*<li onClick={handleRemove}><i className="bi bi-x-octagon"></i></li>*/}
        </ul>
    )
});

export default function CustomerTable({...props}: any) {
    const {get} = useCustomerApi();

    return (
        <ReactTable api={get} columns={columns().customer}>
            <div className={`flex`}>
                <Link url={`/customer/add`}>
                    <div className={`${styles["button--add"]}`}>
                        Add Customer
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
