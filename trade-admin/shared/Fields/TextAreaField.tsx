import * as React from "react";
import {HTMLProps} from "react";
import {Controller, useController} from "react-hook-form";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import storage from '@/services/firebase/storage'
import {generateRandomString} from "@/utils/help";
import {PureFuncArgAsync} from "src/utils/types";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
//input field

// khai bao kieu cho cac props
export type InputFieldProps = HTMLProps<HTMLInputElement> & {
    scrollContainerClassName?: string | any;
    label?: string;
    type?: string;
    id?: string;
    callBack?: PureFuncArgAsync<{
        url?: string,
        field?: any,
        event?: any
    }>;
    // name và control là bắt buộc dùng để khai báo ở dưới
    name: string;
};

export function TextAreaField({name, label, callBack, scrollContainerClassName = "", ...rest}: InputFieldProps) {
    const {control, setValue, trigger} = useFormService();
    const {
        fieldState: {error},
    } = useController({name, control});
    const {translate} = useService();

    const onChange = async (e: any, field: ControllerRenderProps<any, any>) => {
        let args: any = {
            field,
            event: e,
        }
        if (e.target.type === "file") {
            field.onChange('loading');
            if (typeof setValue === 'function') {
                setValue(`${name}Name`, e.target.files[0].name);
                let url = await storage.putFile(e.target.files[0], `profile/${generateRandomString(20)}`);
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
        <div>
            <div className={scrollContainerClassName}>
                {label &&
                    <label htmlFor={name} className="truncate block text-sm font-medium leading-6 text-gray-900">
                        {translate.form(label)}
                    </label>
                }
                <Controller
                    control={control}
                    name={name}
                    render={({field}) => (
                        <textarea
                            {...field}
                            id={name}
                            value={rest.type == "file" ? "" : field.value}
                            placeholder={translate.form(name)}
                            // @ts-ignore
                            onChange={(e) => onChange(e, field)}
                            {...rest}
                        />
                    )}
                />
            </div>
            <div>
                {error && <p role="alert" className={"mt-2 text-red-400"}>{error?.message}</p>}
            </div>
        </div>
    );
}
