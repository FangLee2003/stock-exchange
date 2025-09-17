import React from 'react';
import {statusTransactionList} from "@/config/constants";
import {SelectField} from "@/Fields/SelectField";
import useService from "@/hooks/useService";

const SelectRequestMaster = () => {
    const {translate} = useService();
    return (
        <SelectField name={"requestMaster"} label={"requestMaster"}
                     defaultValue={statusTransactionList[0].value}>
            {statusTransactionList.map((item: any) => {
                return (
                    <option value={item.value}
                            key={item.id}>{translate.form(item.id)}</option>
                )
            })}
        </SelectField>
    );
};

export default SelectRequestMaster;
