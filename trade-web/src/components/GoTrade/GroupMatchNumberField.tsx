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
    label?: string,
    amount: number,
    minCheck: number,
    maxCheck: number
} & HTMLProps<HTMLInputElement>> = ({name, amount, minCheck = 0, maxCheck = 0, ...props}) => {
    const {control, trigger,clearErrors, values, setValue,setError,formState: {errors,},} = useFormService();
    const {
        fieldState: {error,},
    } = useController({name, control});
    const {translate, router} = useService();
    const onChange = async (e: any, field: ControllerRenderProps<any, any>) => {
        const value = e.target.value;
        field.onChange(value);
        await trigger(name);
    };

    const onIncreaseNumber =async () => {
        if (parseFloat(values[name]) < maxCheck || maxCheck === -1) {
            // if(name ==='value'){
            //     setValue(name, takeDecimalNumber(parseFloat(values[name]) + amount, 2).toFixed(2));
            //     setValue("price", takeDecimalNumber(parseFloat(values["openPrice"])+ parseFloat(values[name])/amount, 2).toFixed(2));
            // }else{
            // }
            setValue(name, takeDecimalNumber(parseFloat(values[name]) + amount, 2).toFixed(2));
        };
        trigger();
    }
    const onDecreaseNumber =async () => {
        if (parseFloat(values[name]) > minCheck || minCheck === -1) {
            // if(name ==='value'){
            //     setValue(name, takeDecimalNumber(parseFloat(values[name]) - amount, 2).toFixed(2));
            //     setValue("price", takeDecimalNumber(parseFloat(values["openPrice"])+ parseFloat(values[name])/amount, 2).toFixed(2));
            // }else{
            // }
            setValue(name, takeDecimalNumber(parseFloat(values[name]) - amount, 2).toFixed(2));
        };
        trigger();
    };

    useEffect(()=>{
        if(name==="takeProfit" || name=="stopLoss"){
            setValue(name,values["save"+name.slice(0,1).toUpperCase()+name.slice(1,name.length)] || values["defaultPrice"]);
        }
        trigger(name);
        return ()=>{
            // if(name==="takeProfit" || name=="stopLoss"){
            //     setValue(name,0);
            // }
        }
    },[])
    return (
        <>
            <div className={`flex mt-6 border rounded-sm ${props.className ? props.className : ""}`}>
                <button className={"hover:bg-primary w-[10%] rounded-l-sm"} onClick={onDecreaseNumber}><i
                    className="bi bi-dash"></i></button>
                <div className={"border-x w-4/5"}>
                    <div className={"text-center text-xs text-primary"}>{translate.form(props?.label || name)}</div>
                    <Controller
                        control={control}
                        name={name}
                        render={({field}) => (
                            <input
                                {...field}
                                onBlur={async (e) => {
                                    if (e.target.value ==="" || parseFloat(e.target.value) ===0) {
                                        field.onChange(name==="activationPrice"?0:amount);
                                        await trigger(name);
                                    }
                                }}
                                id={name}
                                placeholder={translate.form(props?.label || name)}
                                onChange={(e) => onChange(e, field)}
                                {...props}
                                className={`focus:outline-none text-white text-center bg-transparent !w-full`}
                            />
                        )}
                    />
                </div>
                <button className={"hover:bg-primary rounded-r-sm w-[10%]"} onClick={onIncreaseNumber}><i
                    className="bi bi-plus"></i></button>
            </div>
            <div>
                {error && <p role="alert" className={"mt-2 text-xs text-red-400"}>{error?.message}</p>}
            </div>
        </>
    );
};

export default GroupMatchNumberField;
