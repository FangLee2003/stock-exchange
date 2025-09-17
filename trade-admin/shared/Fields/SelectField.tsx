import * as React from "react";
import {HTMLProps, useEffect} from "react";
import {Controller, useController} from "react-hook-form";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";

// khai bao kieu cho cac props
export type  SelectFieldProps = HTMLProps<HTMLInputElement> & {
    scrollContainerClassName?: string | any;
    label?: string;
    isTranslate?: boolean;
    type?: string;
    id?: string;
    name: string;
};

export function SelectField({name, label, scrollContainerClassName = "", isTranslate = true,defaultValue, ...rest}: SelectFieldProps) {
    const {control, setValue, trigger} = useFormService();
    const {
        fieldState: {error},field
    } = useController({name, control});

    const {translate} = useService();
    useEffect(()=>{
        field.onChange(defaultValue);
    },[defaultValue])
    return (
        <div>
            <div className={scrollContainerClassName}>
                {label &&
                    <label htmlFor={name} className="truncate block text-sm font-medium leading-6 text-gray-900">
                        {isTranslate ? translate.form(label) : label}
                    </label>
                }
                <Controller
                    control={control}
                    name={name}
                    render={({field}: any) => (
                        <select
                            {...field}
                            id={name}
                            value={rest.type == "file" ? "" : field.value}
                            placeholder={isTranslate ? translate.form(name) : label}
                            className={`w-full`}
                            {...rest}
                        >
                            {rest.children}
                        </select>
                    )}
                />
            </div>
            <div>
                {error && <p role="alert" className={"mt-2 text-red-400"}>{error?.message}</p>}
            </div>
        </div>
    );
}
