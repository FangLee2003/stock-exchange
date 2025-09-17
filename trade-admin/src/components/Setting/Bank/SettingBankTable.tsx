import React, {useState} from 'react';
import {ColumnDef} from "@tanstack/react-table";
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import useSettingBankApi from "@/hooks/useSettingBankApi";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import get from "lodash.get";
import Link from "@/UI/Link";
import styles from "@/components/Table.module.scss";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {Tooltip} from "react-tooltip";

const Action = withRow(({row}) => {
    const item = row.original;
    const {remove} = useSettingBankApi();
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
            <Link url={`/setting-bank/${item?.id}`}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square"
                       data-tooltip-id="edit-tooltip"
                       data-tooltip-content={translate.form("edit")}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </div>
            </Link>
            <li onClick={handleRemove} className={`text-xl text-accent`}>
                <i className="bi bi-x-octagon-fill" data-tooltip-id="remove-tooltip"
                   data-tooltip-content={translate.form("remove")}></i>
                <Tooltip id="remove-tooltip" className={`text-xs`}/>
            </li>
        </ul>
    )
});

export default function SettingBankTable({...props}: any) {
    const {get} = useSettingBankApi();
    const [type, setType] = useState('BANK');
    const handleChange = (e: any) => {
        setType(e.target.value)
    }

    const columns = React.useMemo<ColumnDef<any>[]>(
        () => [
            {
                accessorKey: type == 'BANK' ? 'bankAccount' : `digitalCurrency`,
                cell: info => info.getValue(),
                size: 200
            },
            {
                accessorKey: type == 'BANK' ? 'accountNumber' : `addressDigitalCurrency`,
                cell: info => info.getValue(),
                size: 200
            },
            {
                accessorKey: 'createdDate',
                cell: info => info.getValue(),
            },
            {
                accessorKey: 'updatedDate',
                cell: info => info.getValue(),
            },
            {
                accessorKey: 'actiones',
                cell: info => info.getValue(),
                header: () => <span></span>,
                size: 100
            },
        ],
        [type]
    );

    return (
        <ReactTable api={get} body={{type: type}} columns={columns}>
            <div className={`flex gap-2 justify-between`}>
                <div className={`flex gap-2`}>
                    <Link url={`/setting-bank/add-bank`}>
                        <div className={`${styles["button--add"]}`}>
                            Add Bank
                        </div>
                    </Link>
                    <Link url={`/setting-bank/add-usdt`}>
                        <div className={`${styles["button--update"]}`}>
                            Add USDT
                        </div>
                    </Link>
                </div>
                <select onChange={handleChange}
                        className="h-10 border border-gray-300 text-gray-900 text-sm rounded-lg p-2 focus-visible:outline-none">
                    <option value="BANK">BANK</option>
                    <option value="USDT">USDT</option>
                </select>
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
