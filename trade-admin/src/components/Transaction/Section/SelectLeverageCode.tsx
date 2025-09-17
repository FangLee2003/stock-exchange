import React, {HTMLProps} from 'react';
import {SelectField} from "@/Fields/SelectField";
import {ReactFCWithChildren} from "@/utils/types";
import useAccountTransactionApi from "@/hooks/useAccountTransactionApi";

const SelectGroupTransaction: ReactFCWithChildren<{ name: string, label: any } & HTMLProps<HTMLInputElement>> = ({
                                                                                                                     name,
                                                                                                                     label,
                                                                                                                     ...props
                                                                                                                 }) => {
    const {getLeverage} = useAccountTransactionApi();
    const {data: leverageCodeData = []}: any = getLeverage.useQuery({});
    const leverageCodeList = leverageCodeData.map((item: any) => ({
        id: item,
        value: item
    }));
    return (
        <SelectField name={name} label={label}
                     defaultValue={leverageCodeList[0]?.value} {...props}>
            {leverageCodeList?.map((item: any) => {
                return (
                    <option value={item.value}
                            key={item.id}>{item.id}</option>
                )
            })}
        </SelectField>
    );
};

export default SelectGroupTransaction;
