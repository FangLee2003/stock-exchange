import React from 'react';
import useService from "@/hooks/useService";
import Button from "@/UI/Button";
import {InputField} from "@/Fields/InputField";
import useFormService from "@/hooks/useFormService";
import useTreeIbApi from "@/hooks/useTreeIbApi";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/Table/TableHeader";
import TableBody from "@/Table/TableBody";
import TableCustomize from "@/Table/TableCustomize";
import {ColumnDef} from "@tanstack/react-table";
import useScreen from "@/hooks/useScreen";
import {cloneObject} from "@/utils/help";
import useGetStore from "@/hooks/useGetStore";
import {selectUserBasic} from "@/services/reducers/userReducer";
import isEmpty from "lodash.isempty";
import Link from "@/UI/Link";

const TreeIbTable = () => {
    const {translate, router, callApi} = useService();
    const {searchLinkIb} = useTreeIbApi();
    const {handleSubmit,formState:{isLoading}} = useFormService();
    const {isTable} = useScreen();
    const user = useGetStore(selectUserBasic);
    const getData = async (payload: any) => {
        router.push("/user/tree-ib?requestEmail="+cloneObject(payload)["requestEmail"])
    };

    const backData = () => {
        router.back()
    };
    const columns = React.useMemo<ColumnDef<any>[]>(
        () => !isTable ? [
            {
                accessorKey: 'next',
                header: () => <span>{router.query?.requestEmail !== undefined &&
                    <a onClick={backData}><i className="bi bi-skip-backward-fill"></i></a>}</span>,
                cell: info => <a onClick={() => getData({requestEmail: info.row.original.email})}><i
                    className="bi bi-arrows-angle-expand"></i></a>,
                size: 20
            },
            {
                accessorKey: 'name',
                header: () => <span>{translate.form("name")}</span>,
                cell: info => info.getValue()
            },
            {
                accessorKey: 'email',
                header: () => <span>{translate.form("email")}</span>,
                cell: info => info.getValue(),
                size: 90
            },
            {
                accessorKey: 'phone_number',
                header: () => <span>{translate.form("phoneNumber")}</span>,
                cell: info => info.getValue(),
            },
        ] : [
            {
                accessorKey: 'responsive',
                cell: info => {
                    const {name, email, phone_number} = info.row.original;
                    return (
                        <div className={`p-2 w-full`}>
                            <div className={"flex flex-col items-start w-full"}>
                                <div className={"flex justify-between w-full"}>
                                    <label className='font-medium truncate'>{name}</label>
                                    <label className={"text-normal"}>{phone_number}</label>
                                </div>
                                <div className={"flex justify-between w-full"}>
                                    <label className={"text-normal"}>{email}</label>
                                    <a onClick={() => getData({requestEmail: email})}><i
                                        className="bi bi-arrow-right"></i></a>
                                </div>
                            </div>
                        </div>
                    )
                },
            },
        ],
        [isTable,router.query?.requestEmail]
    );

    return (

        <form onSubmit={handleSubmit(getData)}
              className={"md:container mx-auto px-3 py-2 h-[500px] border rounded-md shadow-sm mb-4"}>
            <div className={"h-[50px] flex gap-2 items-center justify-between"}>
                <span className={"text-base hidden sm:block"}>{translate.treeIb("subIbAndClient")}</span>
                <div className={"flex space-x-2"}>
                    <InputField
                        className={"focus-visible:outline-none shadow-sm border p-2 rounded-md max_sm:w-[120px]"}
                        name={"requestEmail"}
                        required={true}
                    />
                    <Button type={"submit"} isLoading={isLoading}
                            className={"bg-primary p-2 rounded-md text-white"}>
                        {translate.form("search")}
                    </Button>
                    { router.query?.requestEmail && (
                        <Button type={"button"} onClick={backData} isLoading={isLoading}
                                className={"bg-accent p-2 rounded-md text-white max_sm:block hidden"}>
                            {translate.form("back")}
                        </Button>
                    )}
                </div>
            </div>
            <div className={"h-[400px] rounded-md mt-2"}>
                <TableCustomize className={"table-search-ib"} api={searchLinkIb}
                                body={{requestEmail: router.query?.requestEmail || user?.email}}
                                columns={columns}
                                isFooter={false}
                                options={{skip: router.query?.requestEmail ? !router.query?.requestEmail : !user?.email}}
                                height={350}>
                    <EasyTable className={"table w-full"} table={{}}>
                        <TableHeader/>
                        <TableBody/>
                    </EasyTable>
                </TableCustomize>
            </div>
        </form>
    );
};

export default TreeIbTable;
