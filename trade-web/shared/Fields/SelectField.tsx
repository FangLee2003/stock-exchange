import * as React from "react";
import {HTMLProps, useState} from "react";
import {Controller, useController} from "react-hook-form";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {PublicBaseSelectProps} from "react-select/dist/declarations/src/Select";
import get from "lodash.get";
import SelectItem from "@/Fields/SelectItem";
//input field

// khai bao kieu cho cac props
export type InputFieldProps = HTMLProps<HTMLInputElement> & {
    containerClassName?: string | any;
    label?: string;
    type?: string;
    id?: string;
    callBack?: (e: any, field: ControllerRenderProps<any, any>) => void;
    name: string;
};

export function SelectField({
                                name,
                                label,
                                callBack,
                                containerClassName = "",
                                ...rest
                            }: InputFieldProps & Partial<PublicBaseSelectProps<any, any, any>>) {
    const {control, setValue, trigger} = useFormService();
    const {
        fieldState: {error},
    } = useController({name, control});
    const {values} = useFormService();
    const {translate} = useService();
    const onChange = async (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e);
        if (callBack) {
            callBack(e, field)
        }
        trigger(name);
    };

    return (
        <div>
            <div className={containerClassName}>
                {label &&
                    <label htmlFor={name} className="truncate block text-sm font-medium leading-6 text-gray-900">
                        {translate.form(label)}
                    </label>
                }
                <Controller
                    control={control}
                    name={name}
                    render={({field}) => (
                        <SelectItem
                            {...field}
                            id={name}
                            value={get(values, name) ?? ""}
                            placeholder={translate.form(name)}
                            onChange={(e: any) => onChange(e, field)}
                            {...rest}
                        >
                        </SelectItem>
                    )}
                />
            </div>
            <div>
                {error && <p role="alert" className={"mt-2 text-red-400"}>{error?.message}</p>}
            </div>
        </div>
    );
}
