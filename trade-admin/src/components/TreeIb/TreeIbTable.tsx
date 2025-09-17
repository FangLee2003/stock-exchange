import React, {useMemo, useState} from 'react';
import useService from "@/hooks/useService";
import Button from "@/UI/Button";
import {InputField} from "@/Fields/InputField";
import useFormService from "@/hooks/useFormService";
import useTreeIbApi from "@/hooks/useTreeIbApi";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import TableCustomize from "@/components/Table/TableCustomize";
// import useScreen from "@/hooks/useScreen";
import {generateRandomString, handleConfirmWithForm} from "@/utils/help";
import isEmpty from "lodash.isempty";
import Link from "@/UI/Link";
import withRow from "@/UI/EasyTable/core/withRow";
import get from "lodash.get";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {SelectField} from "@/components/Field/SelectField";
import {columns} from "@/config/column";
import debounce from "lodash.debounce";
import useCustomerApi from "@/hooks/useCustomerApi";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {Tooltip} from "react-tooltip";

const SelectEmail = () => {
    const {translate, callApi, router} = useService();
    const {values} = useFormService();
    const {getByEmail} = useCustomerApi();
    const [listUser, setListUser] = useState<any>([]);

    const fetchOptions = async (searchQuery: string) => {
        if (!isEmpty((searchQuery))) {
            let {notify, status, data} = await callApi(() => {
                return getByEmail.initiate({requestEmail: searchQuery});
            });
            if (status) {
                const convert = data.data.map((item: any) => ({
                    ...item,
                    label: item.email, value: item.id
                }));
                setListUser(convert);
            }
        }
    };

    const debouncedFetchOptions = debounce(fetchOptions, 150);

    const handleInputChange = (newValue: any) => {
        debouncedFetchOptions(newValue);
        return newValue;
    };

    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.id);
    }
    const val = useMemo(() => {
        return listUser.find((item: any) => {
            return item.id === values['parentId'];
        }) || "";
    }, [values]);

    return (
        <SelectField
            onInputChange={handleInputChange}
            name={"parentId"}
            label={"email"}
            id={"parentId"}
            isDisabled={false}
            placeholder={translate.form('email')}
            options={listUser}
            callBack={handleSelect}
            value={val}
            isSearchable={true}
        >
        </SelectField>
    )
}
const Action = withRow(({row}) => {
    const item = row.original;
    const {translate, callApi, router} = useService();
    const {values} = useFormService();

    const {getListIbForParent, moveCaseIb} = useTreeIbApi();

    const {data = []}: any = getListIbForParent.useQuery({id: item?.user_id, page: 0, size: 20});
    // const ibParentList = data?.parentObjectResponses?.map((item: any) => ({
    //     id: item?.email,
    //     value: item?.userId,
    // }));

    const onConfirm = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return moveCaseIb.initiate({parentId: payload.parentId, clientId: get(item, 'user_id')});
        });
        toast.dismiss();
        notify();
    }

    const handleMove = () =>  handleConfirmWithForm(onConfirm, <SelectEmail/>)

    return (
        <ul className={"flex space-x-2 justify-center"}>
            <Link url={`/tree-ib?requestEmail=${item?.email}`} item={{requestEmail: item?.email}}>
                <div className={`text-xl text-primary`}>
                    <i className="bi bi-arrows-angle-expand"
                       data-tooltip-id="expand-tooltip"
                       data-tooltip-content={translate.form("expand")}></i>
                    <Tooltip id="expand-tooltip" className={`text-xs`}/>
                </div>
            </Link>
            <li onClick={handleMove} className={`text-xl text-secondary`}>
                <i className="bi bi-arrows-move"
                   data-tooltip-id="move-tooltip"
                   data-tooltip-content={translate.form("move")}></i>
                <Tooltip id="move-tooltip" className={`text-xs`}/>
            </li>
        </ul>
    )
});
const TreeIbTable = () => {
    const {translate, router, callApi} = useService();
    const {getListIbForClient} = useTreeIbApi();
    const {handleSubmit, formState: {isLoading}} = useFormService();
    // const {isTable} = useScreen();
    // const user = useGetStore(selectUserBasic);

    const getData = async (payload: any) => {
        await router.push(`/tree-ib?requestEmail=${payload.requestEmail}`)
    };

    const backData = () => {
        router.back()
    };

    return (
        <form onSubmit={handleSubmit(getData)}
              className={"md:container mx-auto px-3 py-2 h-[500px] border rounded-md shadow-sm mb-4"}>
            <div className={"h-[50px] flex gap-2 items-center justify-between"}>
                {/*<span className={"text-base hidden sm:block"}>{translate.treeIb("subIbAndClient")}</span>*/}
                <div className={"flex space-x-2"}>
                    {router.query?.requestEmail && (
                        <Button type={"button"} onClick={backData} isLoading={isLoading}
                                className={"bg-secondary p-2 rounded-md text-white"}>
                            {/*{translate.form("back")}*/}
                            Back
                        </Button>
                    )}
                    <InputField
                        className={"focus-visible:outline-none shadow-sm border p-2 rounded-md max_sm:w-[120px]"}
                        name={"requestEmail"}
                        required={true}
                    />
                    <Button type={"submit"} isLoading={isLoading}
                            className={"bg-primary p-2 rounded-md text-white"}>
                        {translate.form("search")}
                    </Button>
                </div>
            </div>
            <div className={"h-[400px] rounded-md mt-2 overflow-auto"}>
                <TableCustomize className={""}
                                api={getListIbForClient}
                                body={{requestEmail: router.query?.requestEmail || ""}}
                                columns={columns().treeIb}
                                isFooter={false}
                    // options={{skip: router.query?.requestEmail ? !router.query?.requestEmail : ""}}
                >
                    {/*<div className={`flex gap-2 justify-between`}>*/}
                    {/*    <Link url={`/setting-bank/add-usdt`}>*/}
                    {/*        <Button type={"button"} onClick={backData} isLoading={isLoading}*/}
                    {/*                className={"bg-secondary p-2 rounded-md"}>*/}
                    {/*            /!*{translate.form("back")}*!/*/}
                    {/*            Back*/}
                    {/*        </Button>*/}
                    {/*    </Link>*/}
                    {/*</div>*/}
                    <EasyTable className={"table w-full overflow-auto"} table={{}}>
                        <TableHeader/>
                        <TableBody>
                            <Action/>
                        </TableBody>
                    </EasyTable>
                </TableCustomize>
            </div>
        </form>
    );
};

export default TreeIbTable;
