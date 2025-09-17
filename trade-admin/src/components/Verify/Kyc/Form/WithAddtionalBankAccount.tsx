import React, {useMemo} from 'react';
import useFormService from "@/hooks/useFormService";
import {IListBankAccounts} from "@/utils/types/account";
import {typeBankAccount} from "@/utils/types/enums";
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import {ColumnDef} from "@tanstack/react-table";
import useService from "@/hooks/useService";
import ModalImage from "react-modal-image";


const UserFormWithAdditionalBankAccount = () => {
    const {translate} = useService();
    const {values, setValue, clearErrors} = useFormService();
    const bank = useMemo(() => !values?.bankAccounts ? [] : values?.bankAccounts.filter((item: IListBankAccounts) => item.typeBankAccount === typeBankAccount.bank), [values?.bankAccounts])
    const usdt = useMemo(() => !values?.bankAccounts ? [] : values?.bankAccounts.filter((item: IListBankAccounts) => item.typeBankAccount === typeBankAccount.usdt), [values?.bankAccounts])
    const bankColumns = React.useMemo<ColumnDef<any>[]>(
        () => [
            {
                accessorKey: 'bankName',
                cell: info => info.getValue(),
            },
            {
                accessorKey: 'accountName',
                cell: info => info.getValue(),
            },
            {
                accessorKey: 'accountNumber',
                cell: info => info.getValue(),
            },
            {
                accessorKey: 'createdDate',
                cell: info => info.getValue(),
            },
            {
                accessorKey: 'updatedDate',
                cell: info => info.getValue(),
            },
        ],
        []
    );
    const usdtColumns = React.useMemo<ColumnDef<any>[]>(
        () => [
            {
                accessorKey: 'addressDigitalCurrency',
                cell: info => info.getValue(),
                size:200,
            },
            {
                accessorKey: 'networkDigitalCurrency',
                cell: info => info.getValue(),
                size:200,
            },
            {
                accessorKey: 'qrCodeDigital',
                cell: info => {
                    return (
                        <ModalImage
                            small={`${info.getValue()}`}
                            large={`${info.getValue()}`}
                            className={"h-[70px]"}
                            alt=""
                        />
                    )
                },
                props:{
                    className:'flex justify-center'
                },
                size:200,
            },
            {
                accessorKey: 'createdDate',
                cell: info => info.getValue(),
            },
            {
                accessorKey: 'updatedDate',
                cell: info => info.getValue(),
            },
        ],
        []
    );
    // <img src={`${info.getValue()}`} className={"h-20"} alt=""/>
    return (
        <div className={"space-y-5"}>
            <h2>{translate.user("account.bank")}</h2>
            <ReactTable currentData={bank} columns={bankColumns} height={340} >
                <div ></div>
                <EasyTable className={"table w-full"} table={{}}>
                    <TableHeader/>
                    <TableBody>
                    </TableBody>
                </EasyTable>
            </ReactTable>
            <h2>{translate.user("account.usdt")}</h2>
            <ReactTable currentData={usdt} columns={usdtColumns} height={340}>
                <div></div>
                <EasyTable className={"table w-full"} table={{}}>
                    <TableHeader/>
                    <TableBody>
                    </TableBody>
                </EasyTable>
            </ReactTable>
        </div>
    );
};

export default UserFormWithAdditionalBankAccount;
