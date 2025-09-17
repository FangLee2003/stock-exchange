import React, {useMemo} from 'react';
import {css} from "@emotion/css";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {InputFieldProps, SelectField} from "@/components/Common/Field/SelectField";
import {OptionProps} from "react-select/dist/declarations/src/components/Option";
import useFormService from "@/hooks/useFormService";
import {ReactFCWithChildren} from "@/types";
import useService from "@/hooks/useService";

const Option = (props: Partial<OptionProps<any, any, any>>) => {
    const {getStyles, children, innerProps, innerRef, isFocused, isSelected, data} = props;
    const {label} = data;
    const {translate} = useService();
    return (
        <div
            ref={innerRef}
            // @ts-ignore
            className={`${css(getStyles('option', props))} ${isSelected ? "bg-blue-200" : ""}`}
            {...innerProps}
        >
            <div
                className={`col-span-2 text-xl rounded text-center p-1`}>
                {translate.trade(label)}
            </div>
        </div>
    )
};

const SelectFilterHistory: ReactFCWithChildren<Partial<InputFieldProps>> = (props, context) => {
    const name = "filterValue";
    const listFilter: any = [
        {
            id: 1,
            label: "24h",
            value: 1
        },
        {
            id: 2,
            label: "7d",
            value: 7
        },
        {
            id: 3,
            label: "30d",
            value: 30
        },
        {
            id: 3,
            label: "365d",
            value: 365
        }
    ]

    const {values, setValue} = useFormService();

    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.value);
    }

    const val = useMemo(() => {
        return listFilter.find((item: any) => {
            return item.value === values[name];
        }) || listFilter[0];
    }, [values]);

    return (
        <SelectField
            name={name}
            isDisabled={false}
            options={listFilter}
            callBack={handleSelect}
            components={{Option}}
            defaultValue={listFilter[0]}
            canTrigger={false}
            value={val}
            {...props}
        >
        </SelectField>
    );
};

export default SelectFilterHistory;
