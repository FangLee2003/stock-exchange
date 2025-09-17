import React, {useMemo} from 'react';
import {css} from "@emotion/css";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {SelectField} from "@/components/Common/Field/SelectField";
import {OptionProps} from "react-select/dist/declarations/src/components/Option";
import {ITransactionAccount} from "@/types/account";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {changeSymbol} from "@/services/reducers/tradeReducer";

const Option = (props: Partial<OptionProps<any, any, any>>) => {
    const {getStyles, children, innerProps, innerRef, isFocused, isSelected, data} = props;
    const {id}: ITransactionAccount = data;
    return (
        <div
            ref={innerRef}
            // @ts-ignore
            className={`${css(getStyles('option', props))} ${isSelected ? "bg-primary" : ""}`}
            {...innerProps}
        >
            <div className={"grid grid-cols-7 gap-3 content-center"}>
                {id}
            </div>
        </div>
    )
};

const SelectBar = () => {
    const {dispatch} = useService();
    const data: any = [
        {id: '1', label: '1 Minute', value: '1'},  // in_1_hour = "1 m"
        {id: '5', label: '5 Minute', value: '5'},  // in_1_hour = "5 m"
        {id: '15', label: '15 Minute', value: '15'},  // in_1_hour = "15 m"
        {id: '30', label: '30 Minute', value: '30'},  // in_1_hour = "30 m"
        {id: '1H', label: '1H', value: '1H'},  // in_1_hour = "1H"
        {id: '2H', label: '2H', value: '2H'},  // in_2_hour = "2H"
        {id: '3H', label: '3H', value: '3H'},  // in_3_hour = "3H"
        {id: '4H', label: '4H', value: '4H'}, // in_4_hour = "4H"
        {id: '1D', label: '1D', value: '1D'}, // in_daily = "1D"
        {id: '1W', label: '1W', value: '1W'},  // in_weekly = "1W"
        {id: '1M', label: '1M', value: '1M'}  // in_monthly = "1M"
    ];

    const {values} = useFormService();

    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.id);
        dispatch(changeSymbol({
            timeframe: e.id
        }))
    }

    const val = useMemo(() => {
        return data.find((item: any) => {
            return item.id === values['selectBar'];
        }) || data[4];
    }, [values]);

    return (
        <SelectField
            name={"selectBar"}
            isDisabled={false}
            options={data}
            callBack={handleSelect}
            components={{Option}}
            defaultValue={data[0]}
            canTrigger={false}
            value={val}
        >
        </SelectField>
    );
};

export default SelectBar;
