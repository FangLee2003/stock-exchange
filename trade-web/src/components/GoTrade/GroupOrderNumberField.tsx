import React, {HTMLProps, useEffect} from 'react';
import useFormService from "@/hooks/useFormService";
import {ReactFCWithChildren} from "@/types";
import {Controller, useController} from "react-hook-form";
import useService from "@/hooks/useService";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {takeDecimalNumber} from "@/utils/help";

// name is key of input amount is value increased or decreased
const GroupMatchNumberField: ReactFCWithChildren<{
    name: string,
    amount: number,
    minCheck: number,
    maxCheck: number,
    description?: string,
} & HTMLProps<HTMLInputElement>> = ({
                                        name,
                                        amount,
                                        minCheck = 0,
                                        maxCheck = 0,
                                        description = "",
                                        ...props
                                    }) => {
    const {control, trigger, values, setValue,formState:{errors}} = useFormService();
    const {
        fieldState: {error,},
        field
    } = useController({name, control});
    const {translate, router} = useService();
    const onChange = async (e: any, field: ControllerRenderProps<any, any>) => {
        const value = e.target.value;
        field.onChange(value);
    };

    const onIncreaseNumber = () => {
        if (parseFloat(values[name]) < maxCheck || maxCheck == -1) {
            setValue(name, takeDecimalNumber(parseFloat(values[name]) + amount, 2).toFixed(2));
        }
    }

    const onDecreaseNumber = () => {
        if (parseFloat(values[name]) - amount >0) {
            setValue(name, takeDecimalNumber(parseFloat(values[name]) - amount, 2).toFixed(2));
        }
    }
    // console.log(values)
    return (
        <div className={"mx-2 border border-trade-outline rounded-md w-2/5"}>
            <div className={"text-[10px] text-center text-gray-400"}>
                {description}
            </div>
            <Controller
                control={control}
                name={name}
                render={({field}) => (
                    <input
                        autoComplete={"off"}
                        {...field}
                        id={name}
                        onBlur={(e)=>{
                            if(e.target.value ==="" || parseFloat(e.target.value) ===0) {
                                field.onChange(amount);
                            }
                        }}
                        placeholder={translate.form(name)}
                        onChange={(e) => onChange(e, field)}
                        className={"focus:outline-none w-full text-base text-white text-center bg-transparent h-5"}
                        {...props}
                    />
                )}
            />
            <div className={"flex"}>
                <button className={"hover:bg-primary border border-trade-outline border-b-0 border-l-0 w-1/2"}
                        onClick={onDecreaseNumber}><i className="bi bi-dash"></i></button>
                <button className={"hover:bg-primary border border-trade-outline border-b-0 border-r-0 w-1/2"}
                        onClick={onIncreaseNumber}><i className="bi bi-plus"></i></button>
            </div>
        </div>

    );
};

export default GroupMatchNumberField;
