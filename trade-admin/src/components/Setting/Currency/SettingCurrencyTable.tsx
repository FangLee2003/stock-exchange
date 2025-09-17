import React from 'react';
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import get from "lodash.get";
import Link from "@/UI/Link";
import useSettingCurrencyApi from "@/hooks/useSettingCurrencyApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {columns} from "@/config/column";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {remove} = useSettingCurrencyApi();
    const {translate, callApi, router} = useService();

    const onConfirm = async () => {
        let {notify, status} = await callApi(() => {
            return remove.initiate({id: get(item, 'id')});
        });
        notify();
    }

    const handleRemove = () => handleConfirm(onConfirm);

    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/setting-currency/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square" data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </div>
            </Link>
            {/*<li onClick={handleRemove} className={`text-xl text-accent`}><i className="bi bi-x-octagon-fill"></i></li>*/}
        </ul>
    )
});

export default function SettingCurrencyTable({...props}: any) {
    const {get} = useSettingCurrencyApi();

    return (
        <ReactTable api={get} columns={columns().currency}>
            <div className={`flex`}>
                {/*<Link url={`/setting-currency/add`}>*/}
                {/*    <div className={`${styles["button--add"]}`}>*/}
                {/*        Add Currency*/}
                {/*    </div>*/}
                {/*</Link>*/}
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
