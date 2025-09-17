import React, {useEffect, useMemo} from 'react';
import {css} from "@emotion/css";
import useGetStore from "@/hooks/useGetStore";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {InputFieldProps, SelectField} from "@/components/Common/Field/SelectField";
import {OptionProps} from "react-select/dist/declarations/src/components/Option";
import {ITransactionAccount} from "@/types/account";
import useFormService from "@/hooks/useFormService";
import {selectAccountTransactions} from "@/services/reducers/userReducer";
import useService from "@/hooks/useService";
import {changeAccountTransaction} from "@/services/reducers/tradeReducer";
import {ReactFCWithChildren} from "@/types";
import {
    components,
} from 'react-select';
import useAccountApi from "@/hooks/useAccountApi";
import {useRouter} from "next/router";
import cookies from "js-cookie";

const Control: ReactFCWithChildren<any> = ({children, ...props}) => {
    const {groupType} = props.selectProps.value;
    return (
        <components.Control {...props} className={"flex items-center pl-2"}>
            <div
                className={`col-span-2 w-[50px] text-[8px] rounded text-white text-center p-1 ${groupType === "DEMO" ? "bg-secondary" : "bg-accent"}`}>
                {groupType}
            </div>
            {children}
        </components.Control>
    )
};
const Option = (props: Partial<OptionProps<any, any, any>>) => {
    const {getStyles, children, innerProps, innerRef, isFocused, isSelected, data} = props;
    const {groupType, transactionAccount, groupName}: ITransactionAccount = data;
    return (
        <div
            ref={innerRef}
            // @ts-ignore
            className={`${css(getStyles('option', props))} ${isSelected ? "bg-blue-200" : ""}`}
            {...innerProps}
        >
            <div className={"grid grid-cols-7 gap-3 content-center"}>
                <div
                    className={`col-span-2 w-[50px] text-[8px] rounded text-white text-center p-1 ${groupType === "DEMO" ? "bg-secondary" : "bg-accent"}`}>
                    {groupType}
                </div>
                <div className={'col-span-5 flex items-center truncate text-base'}>
                    {transactionAccount} - {groupName}
                </div>
            </div>
        </div>
    )
};

const SelectMaster: ReactFCWithChildren<Partial<InputFieldProps>> = (props, context) => {
    const {getAccountTransactionById} = useAccountApi();
    const name = props?.name || "selectAccount";
    const accounts = useGetStore(selectAccountTransactions);
    const router = useRouter();
    const listAccountTransactions = useMemo(() => {
        return !accounts ? [] : accounts.filter((item: any) => item.groupType === "LIVE")
            .map((item: any) => ({
                ...item,
                label: `${item.transactionAccount} - ${item.groupName}`,
                value: item.id
            }))
    }, [accounts]);

    const {dispatch} = useService();
    const {values, setValue} = useFormService();

    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.id);
        if (name === "selectAccount") {
            cookies.set("transId", e.id);
            // dispatch(changeAccountTransaction(e));
            window.location.reload();
        }
    }

    const val = useMemo(() => {
        return listAccountTransactions.find((item: any) => {
            return item.id === values[name];
        }) || "";
    }, [values]);

    // @ts-ignore
    const {} = getAccountTransactionById.useQuery({
        id: `${values[name]}`,
        accountTransactionId: `${values[name]}`
    }, {skip: !values[name]});
    useEffect(() => {
        let id = router.query?.id ? router.query?.id : (cookies.get("transId") ? cookies.get("transId") : listAccountTransactions[0]?.id);
        const pickIndexAccount = listAccountTransactions.findIndex((item: any) => item?.id === id);
        id = pickIndexAccount > -1 ? id : listAccountTransactions[0]?.id;
        setValue(name, id);
        if (name === "selectAccount") {
            dispatch(changeAccountTransaction(listAccountTransactions[pickIndexAccount > -1 ? pickIndexAccount : 0]));
        }
    }, [listAccountTransactions]);

    return (
        <SelectField
            name={name}
            isDisabled={false}
            options={listAccountTransactions}
            callBack={handleSelect}
            components={{Option, Control}}
            defaultValue={listAccountTransactions[0]}
            canTrigger={false}
            value={val}
            {...props}
        >
        </SelectField>
    );
};

export default SelectMaster;
