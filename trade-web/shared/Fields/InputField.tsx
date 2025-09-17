import * as React from "react";
import {HTMLProps} from "react";
import {Controller, useController} from "react-hook-form";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import storage from '@/services/firebase/storage'
import {generateRandomString} from "@/utils/help";
import {PureFuncArgAsync} from "src/types";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
//input field

// khai bao kieu cho cac props
export type InputFieldProps = HTMLProps<HTMLInputElement> & {
    parentClassName?: string|any;
    containerClassName?: string | any;
    label?: string;
    type?: string;
    id?: string;
    callBack?: PureFuncArgAsync<{
        url?: string,
        field?: any,
        event?: any
    }> & any;
    // name và control là bắt buộc dùng để khai báo ở dưới
    name: string;
    labelProps?:HTMLProps<HTMLLabelElement>;
};

export function InputField({name, label, callBack, parentClassName = "", containerClassName = "",labelProps ={},children, ...rest}: InputFieldProps) {
    const {control, setValue, trigger} = useFormService();
    const {
        fieldState: {error},
    } = useController({name, control});
    const {translate,router} = useService();

    const onChange = async (e: any, field: ControllerRenderProps<any, any>) => {
        let args: any = {
            field,
            event: e,
            value:e.target?.value,
        }
        if (e.target.type === "file") {
            field.onChange('loading');
            if (typeof setValue === 'function') {
                let folder = "";
                if(name.includes("replace_avatar")){
                    folder = "avatar";
                }else if(name.includes("Identity")){
                    folder = "EKYC";
                }else if(name.includes("imageTransfer")){
                    folder = "payment";
                }
                setValue(`${name}Name`, e.target.files[0].name);
                let url = await storage.putFile(e.target.files[0], `${folder}/${generateRandomString(20)}`);
                field.onChange(url);
                args.url = url;
            }
        } else {
            if (e.target.type === "checkbox") {
                field.onChange(Boolean(e.target.checked));
            } else {
                field.onChange(e.target.value);
            }
        }
        trigger(name);
        if (callBack) {
            await callBack(args);
        }
    };

    return (
        <div className={parentClassName}>
            <div className={containerClassName}>
                {label &&
                    <label {...labelProps}  htmlFor={name} className="truncate block text-sm font-medium leading-6 text-gray-900">
                        {translate.form(label)}
                    </label>
                }
                <Controller
                    control={control}
                    name={name}
                    render={({field}) => (
                        <input
                            {...field}
                            id={name}
                            value={rest.type == "file" ? "" : field.value}
                            placeholder={translate.form(name)}
                            onChange={(e) => onChange(e, field)}
                            {...rest}
                        />
                    )}
                />
                {children}
            </div>
            <div>
                {error && <p role="alert" className={"mt-2 text-red-400"}>{error?.message}</p>}
            </div>
        </div>
    );
}
