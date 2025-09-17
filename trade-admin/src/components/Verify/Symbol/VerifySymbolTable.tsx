import React from 'react';
import ReactTable from "@/components/Table/ReactTable";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/components/Table/TableHeader";
import TableBody from "@/components/Table/TableBody";
import withRow from "@/UI/EasyTable/core/withRow";
import useService from "@/hooks/useService";
import lodashGet from "lodash.get";
import get from "lodash.get";
import {handleConfirmWithForm} from "@/utils/help";
import useSymbolApi from "@/hooks/useSymbolApi";
import {SelectField} from "@/Fields/SelectField";
import useGroupSymbolApi from "@/hooks/useGroupSymbolApi";
import {columns} from "@/config/column";
import validate from "@/config/validate";
import {Tooltip} from 'react-tooltip'
import useKycApi from "@/hooks/useKycApi";
import {toast} from "react-toastify";
import Button from "@/UI/Button";
import {InputField} from "@/Fields/InputField";
import styles from "@/components/Common.module.scss";
import Select from "react-select";
import {MultiSelectField} from "@/Fields/MultiSelectField";

const Action = withRow(({row}) => {
    const {translate} = useService();
    const item = row.original;
    const {callApi, router} = useService();
    const {updateSpread} = useSymbolApi();

    const onConfirmUpdate = async (payload: any) => {
        const spread = Number(payload.spread)
        if (Number.isInteger(spread) && spread > 0) {
            let {notify, status} = await callApi(() => {
                return updateSpread.initiate({idSymbol: item.id, spread: payload.spread});
            });
            toast.dismiss();
            notify();
        }
        toast.warning(translate.notify("reasonMessage"));
    }
    const handleUpdate = (payload: any) => handleConfirmWithForm(onConfirmUpdate,
        <InputField
            label={"spread"}
            name="spread"
            type="number"
            className={`focus:outline-none w-full border rounded-sm p-2`}
        />
        // validate(translate).updateSpread.schema
    )

    return (
        <ul className={"flex space-x-2 justify-center"}>
            {!item?.deletedDate && <>
                <li onClick={handleUpdate} className={`text-xl text-primary`}>
                    <i className="bi bi-pencil-square" data-tooltip-id="edit-tooltip"
                       data-tooltip-content={`${translate.form("edit")} spread`}></i>
                    <Tooltip id="edit-tooltip" className={`text-xs`}/>
                </li>
            </>
            }
        </ul>
    )
});

export default function VerifySymbolTable({...props}: any) {
    const {router, translate, callApi} = useService();
    const {add, get: getAll, getWithoutGroup, getByGroupId} = useSymbolApi();

    const {data} = getWithoutGroup.useQuery({});
    const symbolList = (data || []).map((item: any) => {
        return {
            label: item.symbol,
            value: item.id,
        }
    });
    const onConfirmAdd = async (payload: any) => {
        if (payload.symbol) {
            const selectedSymbols = payload.symbol.map((item: any) => item.value)

            let {notify, status} = await callApi(() => {
                return add.initiate({groupSymbol: router.query?.detail, symbol: selectedSymbols});
            });
            toast.dismiss();
            notify();
        } else {
            toast.warning(translate.notify("reasonMessage"));
        }
    }

    const handleAdd = (payload: any) => handleConfirmWithForm(onConfirmAdd,
        <MultiSelectField
            name="symbol"
            options={symbolList}
            defaultValue={symbolList[0]}
            className={`mb-2`}
        />
    )
    return (
        <ReactTable api={router.query?.detail ? getByGroupId : getAll}
                    options={{skip: router.query?.detail ? !router.query?.detail : false}}
                    body={{
                        ...(router.query?.detail ? {id: router.query?.detail} : {}),
                        update: "symbol"
                    }}
                    columns={columns().symbol}
        >
            <div className={`flex gap-2`}>
                {router.query?.detail &&
                    <div onClick={handleAdd}
                         className={`text-white bg-secondary rounded p-2 mb-2 m-2 cursor-pointer`}>
                        {translate.form("add")} symbol
                    </div>
                }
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
