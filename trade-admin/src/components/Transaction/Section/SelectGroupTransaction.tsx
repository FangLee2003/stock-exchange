import React, {HTMLProps} from 'react';
import {SelectField} from "@/Fields/SelectField";
import useGroupTransactionApi from "@/hooks/useGroupTransactionApi";
import {ReactFCWithChildren} from "@/utils/types";

const SelectGroupTransaction:ReactFCWithChildren<{name:string,label:any,field?:string} & HTMLProps<HTMLInputElement> > = ({name,label,field,...props}) => {
    const {get} = useGroupTransactionApi();
    const {data = []}: any = get.useQuery({});
    const groupList = data.map((item: any) => ({
        id: item.groupName,
        show: `${item.groupName} - ${item.type}`,
        value:  item[field ?field:name],
    }));
    return (
        <SelectField name={name} label={label}
                     defaultValue={groupList[0]?.value} {...props}>
            {groupList?.map((item: any) => {
                return (
                    <option value={item.value}
                            key={item.id}>{item.show}</option>
                )
            })}
        </SelectField>
    );
};

export default SelectGroupTransaction;
